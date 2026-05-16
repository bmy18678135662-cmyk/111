package com.shanzhu.book.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ReportMapper {
    Integer getTotalOrders(Map<String, Object> params);
    BigDecimal getTotalLoanAmount(Map<String, Object> params);
    BigDecimal getTotalRepayAmount(Map<String, Object> params);
    Double getOverdueRate(Map<String, Object> params);
    Double getAvgLoanCycle(Map<String, Object> params);
    
    List<Map<String, Object>> getOrderTrend(Map<String, Object> params);
    List<Map<String, Object>> getAmountTrend(Map<String, Object> params);
    List<Map<String, Object>> getStatusDistribution(Map<String, Object> params);
    List<Map<String, Object>> getOverdueRateTrend(Map<String, Object> params);
    
    Integer getTotalRiskRecords(Map<String, Object> params);
    Double getAvgRiskScore(Map<String, Object> params);
    Double getHighRiskRate(Map<String, Object> params);
    Integer getAlertCount(Map<String, Object> params);
    Double getAvgDisposalTime(Map<String, Object> params);
    
    List<Map<String, Object>> getRiskLevelDistribution(Map<String, Object> params);
    List<Map<String, Object>> getScoreTrend(Map<String, Object> params);
    List<Map<String, Object>> getAlertStatistics(Map<String, Object> params);
    List<Map<String, Object>> getDisposalEfficiency(Map<String, Object> params);
}