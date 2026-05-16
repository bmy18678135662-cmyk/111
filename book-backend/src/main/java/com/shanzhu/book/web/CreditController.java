package com.shanzhu.book.web;

import com.shanzhu.book.model.BorrowerInfo;
import com.shanzhu.book.model.CreditOrder;
import com.shanzhu.book.model.RiskMaterial;
import com.shanzhu.book.model.RiskRecord;
import com.shanzhu.book.service.BorrowerInfoService;
import com.shanzhu.book.service.ChatGLMService;
import com.shanzhu.book.service.CreditOrderService;
import com.shanzhu.book.service.RiskMaterialService;
import com.shanzhu.book.service.RiskRecordService;
import com.shanzhu.book.utils.PageUtils;
import com.shanzhu.book.utils.R;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/credit")
public class CreditController {

    @Resource
    private BorrowerInfoService borrowerInfoService;

    @Resource
    private CreditOrderService creditOrderService;

    @Resource
    private RiskMaterialService riskMaterialService;

    @Resource
    private RiskRecordService riskRecordService;

    @Resource
    private ChatGLMService chatGLMService;

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;

    @PostMapping("/order/create")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> params) {
        String name = params.get("name") != null ? params.get("name").toString() : null;
        String idCard = params.get("idCard") != null ? params.get("idCard").toString() : null;
        String phone = params.get("phone") != null ? params.get("phone").toString() : null;
        BigDecimal annualIncome = params.get("annualIncome") != null ? new BigDecimal(params.get("annualIncome").toString()) : null;
        BigDecimal totalDebt = params.get("totalDebt") != null ? new BigDecimal(params.get("totalDebt").toString()) : null;
        String occupation = params.get("occupation") != null ? params.get("occupation").toString() : null;
        BigDecimal loanAmount = params.get("loanAmount") != null ? new BigDecimal(params.get("loanAmount").toString()) : null;
        Integer loanTerm = params.get("loanTerm") != null ? Integer.parseInt(params.get("loanTerm").toString()) : null;
        BigDecimal interestRate = params.get("interestRate") != null ? new BigDecimal(params.get("interestRate").toString()) : null;
        String guaranteeType = params.get("guaranteeType") != null ? params.get("guaranteeType").toString() : null;

        if (name == null || loanAmount == null || loanTerm == null) {
            return R.getResultMap(400, "参数错误");
        }

        BorrowerInfo borrowerInfo = new BorrowerInfo();
        borrowerInfo.setName(name);
        borrowerInfo.setIdCard(idCard);
        borrowerInfo.setPhone(phone);
        borrowerInfo.setAnnualIncome(annualIncome);
        borrowerInfo.setTotalDebt(totalDebt);
        borrowerInfo.setOccupation(occupation);

        Long borrowerId = borrowerInfoService.saveOrUpdate(borrowerInfo);

        CreditOrder order = new CreditOrder();
        order.setOrderNo(generateOrderNo());
        order.setBorrowerId(borrowerId);
        order.setLoanAmount(loanAmount);
        order.setLoanTerm(loanTerm);
        order.setInterestRate(interestRate);
        order.setOrderStatus("待风控");
        order.setStage("贷前");
        order.setApplyTime(new Date());

        int result = creditOrderService.save(order);
        if (result > 0) {
            triggerRiskCheck(order.getOrderId());
            return R.getResultMap(200, "订单创建成功", new HashMap<String, Object>() {{
                put("orderId", order.getOrderId());
                put("orderNo", order.getOrderNo());
            }});
        } else {
            return R.getResultMap(500, "订单创建失败");
        }
    }

    @PostMapping("/material/upload")
    public Map<String, Object> uploadMaterial(@RequestParam("file") MultipartFile file,
                                              @RequestParam("orderId") Long orderId) {
        if (file.isEmpty() || orderId == null) {
            return R.getResultMap(400, "参数错误");
        }

        String fileName = file.getOriginalFilename();
        String fileType = getFileType(fileName);

        if (fileType == null) {
            return R.getResultMap(400, "不支持的文件格式");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return R.getResultMap(400, "文件大小不能超过50MB");
        }

        String filePath = saveFile(file);
        if (filePath == null) {
            return R.getResultMap(500, "文件保存失败");
        }

        RiskMaterial material = new RiskMaterial();
        material.setOrderId(orderId);
        material.setFileType(fileType);
        material.setFilePath(filePath);
        material.setFileName(fileName);
        material.setFileSize(file.getSize());
        material.setParseStatus("待解析");

        int result = riskMaterialService.save(material);
        if (result > 0) {
            return R.getResultMap(200, "文件上传成功", new HashMap<String, Object>() {{
                put("fileId", material.getFileId());
            }});
        } else {
            return R.getResultMap(500, "文件上传失败");
        }
    }

    @PostMapping("/material/parse/{fileId}")
    public Map<String, Object> parseMaterial(@PathVariable Long fileId) {
        if (fileId == null) {
            return R.getResultMap(400, "参数错误");
        }

        RiskMaterial material = riskMaterialService.getById(fileId);
        if (material == null) {
            return R.getResultMap(404, "文件不存在");
        }

        String extractedText = extractTextFromFile(material);
        
        material.setParseStatus("已解析");
        material.setParseResult(extractedText);
        material.setUpdateTime(new Date());
        
        int result = riskMaterialService.update(material);
        if (result > 0) {
            triggerRiskAnalysis(material.getOrderId());
            return R.getResultMap(200, "文件解析成功");
        } else {
            return R.getResultMap(500, "文件解析失败");
        }
    }

    private String extractTextFromFile(RiskMaterial material) {
        String filePath = material.getFilePath();
        String fileType = material.getFileType();
        
        switch (fileType) {
            case "PDF":
                return chatGLMService.extractTextFromPDF(filePath);
            case "图片":
                return chatGLMService.extractTextFromImage(filePath);
            case "音频":
                return chatGLMService.transcribeAudio(filePath);
            default:
                return "未知文件类型";
        }
    }

    @PostMapping("/order/update")
    public Map<String, Object> updateOrder(@RequestBody Map<String, Object> params) {
        Long orderId = params.get("orderId") != null ? Long.parseLong(params.get("orderId").toString()) : null;
        
        if (orderId == null) {
            return R.getResultMap(400, "参数错误");
        }

        CreditOrder existingOrder = creditOrderService.getById(orderId);
        if (existingOrder == null) {
            return R.getResultMap(404, "订单不存在");
        }

        CreditOrder order = new CreditOrder();
        order.setOrderId(orderId);

        if (params.get("loanAmount") != null) {
            order.setLoanAmount(new BigDecimal(params.get("loanAmount").toString()));
        }
        if (params.get("loanTerm") != null) {
            order.setLoanTerm(Integer.parseInt(params.get("loanTerm").toString()));
        }
        if (params.get("interestRate") != null) {
            order.setInterestRate(new BigDecimal(params.get("interestRate").toString()));
        }
        if (params.get("remark") != null) {
            order.setRemark(params.get("remark").toString());
        }

        order.setOrderStatus("风控中");

        int result = creditOrderService.update(order);
        if (result > 0) {
            triggerRiskCheck(orderId);
            return R.getResultMap(200, "订单修改成功");
        } else {
            return R.getResultMap(500, "订单修改失败");
        }
    }

    @GetMapping("/order/list")
    public Map<String, Object> getOrderList(@RequestParam Map<String, Object> params) {
        PageUtils.parsePageParams(params);
        int count = creditOrderService.getCount(params);
        List<CreditOrder> orders = creditOrderService.queryByPage(params);
        return R.getListResultMap(0, "success", count, orders);
    }

    @GetMapping("/order/{orderId}")
    public Map<String, Object> getOrderDetail(@PathVariable Long orderId) {
        CreditOrder order = creditOrderService.getById(orderId);
        if (order == null) {
            return R.getResultMap(404, "订单不存在");
        }

        BorrowerInfo borrower = null;
        if (order.getBorrowerId() != null) {
            borrower = borrowerInfoService.getById(order.getBorrowerId());
        }

        List<RiskMaterial> materials = riskMaterialService.getByOrderId(orderId);
        List<RiskRecord> records = riskRecordService.getByOrderId(orderId);

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("borrower", borrower);
        result.put("materials", materials);
        result.put("riskRecords", records);

        return R.getResultMap(200, "success", result);
    }

    @PostMapping("/order/writeoff/apply")
    public Map<String, Object> applyWriteoff(@RequestBody Map<String, Object> params) {
        Long orderId = params.get("orderId") != null ? Long.parseLong(params.get("orderId").toString()) : null;
        String reason = params.get("reason") != null ? params.get("reason").toString() : null;

        if (orderId == null) {
            return R.getResultMap(400, "参数错误");
        }

        CreditOrder order = creditOrderService.getById(orderId);
        if (order == null) {
            return R.getResultMap(404, "订单不存在");
        }

        CreditOrder updateOrder = new CreditOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setOrderStatus("核销待审");
        updateOrder.setRemark(reason);

        int result = creditOrderService.update(updateOrder);
        if (result > 0) {
            return R.getResultMap(200, "核销申请提交成功");
        } else {
            return R.getResultMap(500, "核销申请提交失败");
        }
    }

    @GetMapping("/material/list")
    public Map<String, Object> getMaterialList(@RequestParam Long orderId) {
        if (orderId == null) {
            return R.getResultMap(400, "参数错误");
        }
        List<RiskMaterial> materials = riskMaterialService.getByOrderId(orderId);
        return R.getResultMap(200, "success", materials);
    }

    @DeleteMapping("/material/{fileId}")
    public Map<String, Object> deleteMaterial(@PathVariable Long fileId) {
        if (fileId == null) {
            return R.getResultMap(400, "参数错误");
        }
        RiskMaterial material = riskMaterialService.getById(fileId);
        if (material == null) {
            return R.getResultMap(404, "文件不存在");
        }
        
        File file = new File(material.getFilePath());
        if (file.exists()) {
            file.delete();
        }
        
        int result = riskMaterialService.delete(fileId);
        if (result > 0) {
            return R.getResultMap(200, "删除成功");
        } else {
            return R.getResultMap(500, "删除失败");
        }
    }

    private String generateOrderNo() {
        return "CR" + System.currentTimeMillis();
    }

    private String getFileType(String fileName) {
        if (fileName == null) return null;
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".pdf")) return "PDF";
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") || lowerName.endsWith(".gif")) {
            return "图片";
        }
        if (lowerName.endsWith(".mp3") || lowerName.endsWith(".wav") || lowerName.endsWith(".m4a")) {
            return "音频";
        }
        return null;
    }

    private String saveFile(MultipartFile file) {
        try {
            String uploadDir = "src/main/resources/static/files/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String filePath = uploadDir + fileName;
            file.transferTo(new File(filePath));
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void triggerRiskCheck(Long orderId) {
        RiskRecord record = new RiskRecord();
        record.setOrderId(orderId);
        record.setSceneType("贷前");
        record.setRiskScore(0);
        record.setRiskLevel("未知");
        record.setRiskDetail("{\"message\":\"风控校验待处理\"}");
        record.setReviewStatus("待审");
        riskRecordService.save(record);
    }

    private void triggerRiskAnalysis(Long orderId) {
        List<RiskMaterial> materials = riskMaterialService.getByOrderId(orderId);
        
        if (materials == null || materials.isEmpty()) {
            return;
        }

        CreditOrder order = creditOrderService.getById(orderId);
        if (order == null) {
            return;
        }

        String sceneType = order.getStage();
        
        StringBuilder allText = new StringBuilder();
        String mainFileType = "其他";
        
        for (RiskMaterial material : materials) {
            if ("已解析".equals(material.getParseStatus()) && material.getParseResult() != null) {
                allText.append(material.getParseResult()).append("\n\n");
                mainFileType = material.getFileType();
            }
        }

        if (allText.length() == 0) {
            return;
        }

        Map<String, Object> riskResult = chatGLMService.analyzeCreditRisk(allText.toString(), sceneType, mainFileType);

        Integer riskScore = (Integer) riskResult.get("riskScore");
        String riskLevel = (String) riskResult.get("riskLevel");
        String riskDetail = riskResult.get("riskDetails") != null ? 
            com.shanzhu.book.utils.JsonUtil.toJsonString(riskResult.get("riskDetails")) : "{}";

        RiskRecord record = new RiskRecord();
        record.setOrderId(orderId);
        record.setSceneType(sceneType);
        record.setRiskScore(riskScore);
        record.setRiskLevel(convertRiskLevel(riskLevel));
        record.setRiskDetail(riskDetail);
        record.setReviewStatus("待审");

        riskRecordService.save(record);

        order.setOrderStatus("风控完成");
        order.setRiskScore(riskScore);
        order.setRiskLevel(record.getRiskLevel());
        creditOrderService.update(order);
    }

    private String convertRiskLevel(String level) {
        if (level == null) return "未知";
        switch (level) {
            case "低风险":
                return "low";
            case "中风险":
                return "medium";
            case "高风险":
                return "high";
            default:
                return level;
        }
    }
}