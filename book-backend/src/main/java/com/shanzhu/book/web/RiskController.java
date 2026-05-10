package com.shanzhu.book.web;

import com.shanzhu.book.model.AlertRecord;
import com.shanzhu.book.model.CreditOrder;
import com.shanzhu.book.model.RiskRecord;
import com.shanzhu.book.service.AlertRecordService;
import com.shanzhu.book.service.CreditOrderService;
import com.shanzhu.book.service.RiskRecordService;
import com.shanzhu.book.utils.PageUtils;
import com.shanzhu.book.utils.R;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/risk")
public class RiskController {

    @Resource
    private RiskRecordService riskRecordService;

    @Resource
    private AlertRecordService alertRecordService;

    @Resource
    private CreditOrderService creditOrderService;

    @GetMapping("/review/list")
    public Map<String, Object> getReviewList(@RequestParam Map<String, Object> params) {
        PageUtils.parsePageParams(params);
        int count = riskRecordService.getCount(params);
        List<RiskRecord> records = riskRecordService.queryByPage(params);
        return R.getListResultMap(0, "success", count, records);
    }

    @GetMapping("/review/{recordId}")
    public Map<String, Object> getReviewDetail(@PathVariable Long recordId) {
        RiskRecord record = riskRecordService.getById(recordId);
        if (record == null) {
            return R.getResultMap(404, "记录不存在");
        }
        return R.getResultMap(200, "success", record);
    }

    @PostMapping("/review/pass")
    public Map<String, Object> reviewPass(@RequestBody Map<String, Object> params) {
        Long recordId = params.get("recordId") != null ? Long.parseLong(params.get("recordId").toString()) : null;
        Long reviewerId = params.get("reviewerId") != null ? Long.parseLong(params.get("reviewerId").toString()) : null;
        String opinion = params.get("opinion") != null ? params.get("opinion").toString() : null;

        if (recordId == null || reviewerId == null) {
            return R.getResultMap(400, "参数错误");
        }

        int result = riskRecordService.review(recordId, "通过", reviewerId, opinion);
        if (result > 0) {
            RiskRecord record = riskRecordService.getById(recordId);
            if (record != null && record.getOrderId() != null) {
                CreditOrder order = new CreditOrder();
                order.setOrderId(record.getOrderId());
                order.setOrderStatus("已放款");
                creditOrderService.update(order);
            }
            return R.getResultMap(200, "审核通过");
        } else {
            return R.getResultMap(500, "审核失败");
        }
    }

    @PostMapping("/review/reject")
    public Map<String, Object> reviewReject(@RequestBody Map<String, Object> params) {
        Long recordId = params.get("recordId") != null ? Long.parseLong(params.get("recordId").toString()) : null;
        Long reviewerId = params.get("reviewerId") != null ? Long.parseLong(params.get("reviewerId").toString()) : null;
        String opinion = params.get("opinion") != null ? params.get("opinion").toString() : null;

        if (recordId == null || reviewerId == null) {
            return R.getResultMap(400, "参数错误");
        }

        int result = riskRecordService.review(recordId, "驳回", reviewerId, opinion);
        if (result > 0) {
            RiskRecord record = riskRecordService.getById(recordId);
            if (record != null && record.getOrderId() != null) {
                CreditOrder order = new CreditOrder();
                order.setOrderId(record.getOrderId());
                order.setOrderStatus("已驳回");
                creditOrderService.update(order);
            }
            return R.getResultMap(200, "审核驳回");
        } else {
            return R.getResultMap(500, "审核失败");
        }
    }

    @GetMapping("/ledger/list")
    public Map<String, Object> getLedgerList(@RequestParam Map<String, Object> params) {
        PageUtils.parsePageParams(params);
        int count = riskRecordService.getCount(params);
        List<RiskRecord> records = riskRecordService.queryByPage(params);
        return R.getListResultMap(0, "success", count, records);
    }

    @GetMapping("/alert/list")
    public Map<String, Object> getAlertList(@RequestParam Map<String, Object> params) {
        PageUtils.parsePageParams(params);
        int count = alertRecordService.getCount(params);
        List<AlertRecord> records = alertRecordService.queryByPage(params);
        return R.getListResultMap(0, "success", count, records);
    }

    @GetMapping("/alert/{alertId}")
    public Map<String, Object> getAlertDetail(@PathVariable Long alertId) {
        AlertRecord record = alertRecordService.getById(alertId);
        if (record == null) {
            return R.getResultMap(404, "预警不存在");
        }
        return R.getResultMap(200, "success", record);
    }

    @PostMapping("/alert/handle")
    public Map<String, Object> handleAlert(@RequestBody Map<String, Object> params) {
        Long alertId = params.get("alertId") != null ? Long.parseLong(params.get("alertId").toString()) : null;
        String status = params.get("status") != null ? params.get("status").toString() : null;
        Long handlerId = params.get("handlerId") != null ? Long.parseLong(params.get("handlerId").toString()) : null;
        String opinion = params.get("opinion") != null ? params.get("opinion").toString() : null;

        if (alertId == null || status == null || handlerId == null) {
            return R.getResultMap(400, "参数错误");
        }

        int result = alertRecordService.handle(alertId, status, handlerId, opinion);
        if (result > 0) {
            return R.getResultMap(200, "处置成功");
        } else {
            return R.getResultMap(500, "处置失败");
        }
    }

    @GetMapping("/writeoff/list")
    public Map<String, Object> getWriteoffList(@RequestParam Map<String, Object> params) {
        // 如果没有传 status 参数，默认查核销待审
        if (params.get("status") == null || params.get("status").toString().isEmpty()) {
            params.put("status", "核销待审");
        }
        PageUtils.parsePageParams(params);
        int count = creditOrderService.getCount(params);
        List<CreditOrder> orders = creditOrderService.queryByPage(params);
        return R.getListResultMap(0, "success", count, orders);
    }

    @PostMapping("/writeoff/approve")
    public Map<String, Object> approveWriteoff(@RequestBody Map<String, Object> params) {
        Long orderId = params.get("orderId") != null ? Long.parseLong(params.get("orderId").toString()) : null;
        Long approverId = params.get("approverId") != null ? Long.parseLong(params.get("approverId").toString()) : null;

        if (orderId == null || approverId == null) {
            return R.getResultMap(400, "参数错误");
        }

        int result = creditOrderService.approveWriteoff(orderId, approverId);
        if (result > 0) {
            return R.getResultMap(200, "核销审批通过");
        } else {
            return R.getResultMap(500, "核销审批失败");
        }
    }

    @PostMapping("/writeoff/reject")
    public Map<String, Object> rejectWriteoff(@RequestBody Map<String, Object> params) {
        Long orderId = params.get("orderId") != null ? Long.parseLong(params.get("orderId").toString()) : null;

        if (orderId == null) {
            return R.getResultMap(400, "参数错误");
        }

        CreditOrder order = new CreditOrder();
        order.setOrderId(orderId);
        order.setOrderStatus("核销驳回");
        int result = creditOrderService.update(order);
        if (result > 0) {
            return R.getResultMap(200, "核销驳回成功");
        } else {
            return R.getResultMap(500, "核销驳回失败");
        }
    }

    @PostMapping("/reassess")
    public Map<String, Object> reassess(@RequestBody Map<String, Object> params) {
        Long orderId = params.get("orderId") != null ? Long.parseLong(params.get("orderId").toString()) : null;
        String sceneType = params.get("sceneType") != null ? params.get("sceneType").toString() : "贷中";

        if (orderId == null) {
            return R.getResultMap(400, "参数错误");
        }

        RiskRecord record = new RiskRecord();
        record.setOrderId(orderId);
        record.setSceneType(sceneType);
        record.setRiskScore(0);
        record.setRiskLevel("未知");
        record.setRiskDetail("{\"message\":\"二次评估待处理\"}");
        record.setReviewStatus("待审");

        int result = riskRecordService.save(record);
        if (result > 0) {
            return R.getResultMap(200, "二次评估已发起", new HashMap<String, Object>() {{
                put("recordId", result);
            }});
        } else {
            return R.getResultMap(500, "发起失败");
        }
    }

    @GetMapping("/order/{orderId}")
    public Map<String, Object> getOrderDetail(@PathVariable Long orderId) {
        CreditOrder order = creditOrderService.getById(orderId);
        if (order == null) {
            return R.getResultMap(404, "订单不存在");
        }
        List<RiskRecord> records = riskRecordService.getByOrderId(orderId);
        List<AlertRecord> alerts = alertRecordService.getByOrderId(orderId);

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("riskRecords", records);
        result.put("alerts", alerts);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/risk-history/{orderId}")
    public Map<String, Object> getRiskHistory(@PathVariable Long orderId) {
        List<RiskRecord> records = riskRecordService.getByOrderId(orderId);
        return R.getResultMap(200, "success", records);
    }

    @GetMapping("/risk-history/list")
    public Map<String, Object> getAllRiskHistory(@RequestParam Map<String, Object> params) {
        PageUtils.parsePageParams(params);
        int count = riskRecordService.getCount(params);
        List<RiskRecord> records = riskRecordService.queryByPage(params);
        return R.getListResultMap(0, "success", count, records);
    }
}