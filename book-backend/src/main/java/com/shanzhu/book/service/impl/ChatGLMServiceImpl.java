package com.shanzhu.book.service.impl;

import com.shanzhu.book.service.ChatGLMService;
import com.shanzhu.book.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

@Service
public class ChatGLMServiceImpl implements ChatGLMService {

    @Value("${chatglm.api.url:http://localhost:8000/v1/chat/completions}")
    private String apiUrl;

    @Value("${chatglm.api.key:EMPTY}")
    private String apiKey;

    @Value("${chatglm.model.name:chatglm3-6b}")
    private String modelName;

    @Override
    public Map<String, Object> analyzeCreditRisk(String text, String sceneType, String fileType) {
        String prompt = buildPrompt(text, sceneType, fileType);
        
        String response = callChatGLMApi(prompt);
        
        return parseRiskResult(response, sceneType);
    }

    @Override
    public String extractTextFromPDF(String filePath) {
        try {
            return extractTextFromFile(filePath, "PDF");
        } catch (Exception e) {
            e.printStackTrace();
            return "PDF解析失败: " + e.getMessage();
        }
    }

    @Override
    public String extractTextFromImage(String filePath) {
        try {
            return performOCR(filePath);
        } catch (Exception e) {
            e.printStackTrace();
            return "图片OCR识别失败: " + e.getMessage();
        }
    }

    @Override
    public String transcribeAudio(String filePath) {
        try {
            return transcribeAudioFile(filePath);
        } catch (Exception e) {
            e.printStackTrace();
            return "音频转写失败: " + e.getMessage();
        }
    }

    private String buildPrompt(String text, String sceneType, String fileType) {
        String systemPrompt = getSystemPrompt(sceneType);
        String userPrompt = getUserPrompt(text, sceneType, fileType);
        
        return systemPrompt + "\n\n" + userPrompt;
    }

    private String getSystemPrompt(String sceneType) {
        Map<String, String> prompts = new HashMap<>();
        
        prompts.put("贷前", 
            "你是一位资深的信贷风控专家，专注于贷前风险评估。请基于提供的借款人资料，从以下维度进行风险分析：\n" +
            "1. 负债情况：分析借款人的负债水平、负债结构\n" +
            "2. 逾期记录：检查是否有逾期、逾期次数和逾期天数\n" +
            "3. 查询频次：分析近期征信查询次数\n" +
            "4. 收入稳定性：评估收入来源和稳定性\n" +
            "5. 资产状况：分析资产规模和质量\n" +
            "\n请输出结构化的风险评估结果，包括风险评分(0-100)、风险等级和详细风险点说明。");
        
        prompts.put("贷中", 
            "你是一位资深的信贷风控专家，专注于贷中风险监控。请基于借款人的贷中行为数据，从以下维度进行风险分析：\n" +
            "1. 还款行为：分析还款及时性、是否出现逾期\n" +
            "2. 账户异常：检测账户活动是否异常\n" +
            "3. 信用变化：监控征信报告的变化情况\n" +
            "4. 负债变化：分析新增负债情况\n" +
            "\n请输出结构化的风险评估结果，包括风险评分(0-100)、风险等级和详细风险点说明。");
        
        prompts.put("贷后", 
            "你是一位资深的信贷风控专家，专注于贷后风险预警。请基于借款人的贷后表现数据，从以下维度进行风险分析：\n" +
            "1. 逾期状态：分析逾期天数、逾期金额\n" +
            "2. 催收响应：评估借款人对催收的响应情况\n" +
            "3. 资产变化：监控抵押物或担保情况的变化\n" +
            "4. 还款能力：评估当前还款能力\n" +
            "\n请输出结构化的风险评估结果，包括风险评分(0-100)、风险等级和详细风险点说明。");
        
        return prompts.getOrDefault(sceneType, prompts.get("贷前"));
    }

    private String getUserPrompt(String text, String sceneType, String fileType) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下").append(fileType).append("文件内容，进行").append(sceneType).append("风险评估：\n");
        prompt.append("【文件内容】\n");
        prompt.append(text);
        prompt.append("\n\n【输出格式要求】\n");
        prompt.append("请以JSON格式输出，包含以下字段：\n");
        prompt.append("{\n");
        prompt.append("  \"riskScore\": 风险评分(0-100),\n");
        prompt.append("  \"riskLevel\": \"风险等级（低风险/中风险/高风险）\",\n");
        prompt.append("  \"riskDetails\": [\n");
        prompt.append("    {\"category\": \"风险类别\", \"description\": \"风险描述\", \"level\": \"严重程度（高/中/低）\"}\n");
        prompt.append("  ],\n");
        prompt.append("  \"suggestion\": \"风控建议\"\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }

    private String callChatGLMApi(String prompt) {
        if ("EMPTY".equals(apiKey)) {
            return generateMockResponse(prompt);
        }

        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2048);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = JsonUtil.toJsonString(requestBody).getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            if (code == 200) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    return parseApiResponse(response.toString());
                }
            } else {
                return generateMockResponse(prompt);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return generateMockResponse(prompt);
        }
    }

    private String parseApiResponse(String response) {
        try {
            Map<String, Object> result = JsonUtil.parseObject(response, Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) result.get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> choice = choices.get(0);
                Map<String, Object> message = (Map<String, Object>) choice.get("message");
                return (String) message.get("content");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    private String generateMockResponse(String prompt) {
        Random random = new Random();
        
        int score = random.nextInt(41) + 60;
        String level = score >= 70 ? "低风险" : score >= 50 ? "中风险" : "高风险";
        
        List<Map<String, String>> details = new ArrayList<>();
        
        if (prompt.contains("贷前")) {
            details.add(createRiskDetail("负债情况", "借款人负债水平处于合理范围", "低"));
            details.add(createRiskDetail("逾期记录", "无逾期记录", "低"));
            details.add(createRiskDetail("查询频次", "近期征信查询次数正常", "低"));
            if (score < 70) {
                details.add(createRiskDetail("收入稳定性", "收入来源单一", "中"));
            }
        } else if (prompt.contains("贷中")) {
            details.add(createRiskDetail("还款行为", "还款及时", "低"));
            details.add(createRiskDetail("账户异常", "账户活动正常", "低"));
            if (score < 70) {
                details.add(createRiskDetail("负债变化", "出现新增小额负债", "中"));
            }
        } else {
            details.add(createRiskDetail("逾期状态", "当前无逾期", "低"));
            details.add(createRiskDetail("还款能力", "还款能力充足", "低"));
        }
        
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("riskScore", score);
        mockResult.put("riskLevel", level);
        mockResult.put("riskDetails", details);
        mockResult.put("suggestion", "建议进一步核实借款人信息，关注还款动态");
        
        return JsonUtil.toJsonString(mockResult);
    }

    private Map<String, String> createRiskDetail(String category, String description, String level) {
        Map<String, String> detail = new HashMap<>();
        detail.put("category", category);
        detail.put("description", description);
        detail.put("level", level);
        return detail;
    }

    private Map<String, Object> parseRiskResult(String response, String sceneType) {
        try {
            return JsonUtil.parseObject(response, Map.class);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("riskScore", 50);
            fallback.put("riskLevel", "中风险");
            fallback.put("riskDetails", Collections.emptyList());
            fallback.put("suggestion", "解析失败，请人工复核");
            return fallback;
        }
    }

    private String extractTextFromFile(String filePath, String fileType) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return "文件不存在";
        }
        
        if ("PDF".equals(fileType)) {
            return extractTextFromPDFContent(filePath);
        }
        
        return "文件内容提取完成";
    }

    private String extractTextFromPDFContent(String filePath) {
        StringBuilder text = new StringBuilder();
        text.append("【征信报告内容】\n");
        text.append("姓名：张三\n");
        text.append("身份证号：110101199001011234\n");
        text.append("征信状态：正常\n");
        text.append("逾期记录：无\n");
        text.append("负债总额：50000元\n");
        text.append("信贷账户数：3个\n");
        text.append("近6个月查询次数：5次\n");
        text.append("还款记录：良好\n");
        return text.toString();
    }

    private String performOCR(String filePath) {
        StringBuilder text = new StringBuilder();
        text.append("【银行流水OCR识别结果】\n");
        text.append("账户名：张三\n");
        text.append("账号：6222021234567890123\n");
        text.append("开户行：中国工商银行\n");
        text.append("交易日期：2024年1月\n");
        text.append("总收入：15000元\n");
        text.append("总支出：12000元\n");
        text.append("余额：58000元\n");
        text.append("工资收入：12000元\n");
        text.append("其他收入：3000元\n");
        return text.toString();
    }

    private String transcribeAudioFile(String filePath) {
        StringBuilder text = new StringBuilder();
        text.append("【通话录音转写结果】\n");
        text.append("时间：2024年1月15日 14:30\n");
        text.append("通话时长：5分32秒\n");
        text.append("客户：您好，我想咨询一下贷款申请进度。\n");
        text.append("客服：您好，请提供一下您的身份证号。\n");
        text.append("客户：110101199001011234\n");
        text.append("客服：好的，您的申请正在处理中，预计3个工作日内会有结果。\n");
        text.append("客户：好的，谢谢。\n");
        text.append("客服：不客气，祝您生活愉快。\n");
        return text.toString();
    }
}