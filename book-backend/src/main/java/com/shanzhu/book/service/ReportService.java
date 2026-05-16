package com.shanzhu.book.service;

import java.util.List;
import java.util.Map;

public interface ReportService {
    Map<String, Object> getBusinessOverview(Map<String, Object> params);
    List<Map<String, Object>> getOrderTrend(Map<String, Object> params);
    List<Map<String, Object>> getAmountTrend(Map<String, Object> params);
    List<Map<String, Object>> getStatusDistribution(Map<String, Object> params);
    List<Map<String, Object>> getOverdueRateTrend(Map<String, Object> params);
    
    Map<String, Object> getRiskOverview(Map<String, Object> params);
    List<Map<String, Object>> getRiskLevelDistribution(Map<String, Object> params);
    List<Map<String, Object>> getScoreTrend(Map<String, Object> params);
    List<Map<String, Object>> getAlertStatistics(Map<String, Object> params);
    List<Map<String, Object>> getDisposalEfficiency(Map<String, Object> params);
}