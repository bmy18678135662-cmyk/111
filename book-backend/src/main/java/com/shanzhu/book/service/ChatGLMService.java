package com.shanzhu.book.service;

import java.util.Map;

public interface ChatGLMService {
    Map<String, Object> analyzeCreditRisk(String text, String sceneType, String fileType);
    String extractTextFromPDF(String filePath);
    String extractTextFromImage(String filePath);
    String transcribeAudio(String filePath);
}