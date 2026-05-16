package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.ReportMapper;
import com.shanzhu.book.service.ReportService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Resource
    private ReportMapper reportMapper;

    @Override
    public Map<String, Object> getBusinessOverview(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        Integer totalOrders = reportMapper.getTotalOrders(params);
        BigDecimal totalLoanAmount = reportMapper.getTotalLoanAmount(params);
        BigDecimal totalRepayAmount = reportMapper.getTotalRepayAmount(params);
        Double overdueRate = reportMapper.getOverdueRate(params);
        Double avgLoanCycle = reportMapper.getAvgLoanCycle(params);
        
        result.put("totalOrders", totalOrders != null ? totalOrders : 0);
        result.put("totalLoanAmount", totalLoanAmount != null ? totalLoanAmount : BigDecimal.ZERO);
        result.put("totalRepayAmount", totalRepayAmount != null ? totalRepayAmount : BigDecimal.ZERO);
        result.put("overdueRate", overdueRate != null ? overdueRate : 0);
        result.put("avgLoanCycle", avgLoanCycle != null ? avgLoanCycle : 0);
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getOrderTrend(Map<String, Object> params) {
        String period = (String) params.getOrDefault("period", "month");
        List<Map<String, Object>> data = reportMapper.getOrderTrend(params);
        return fillMissingDates(data, period);
    }

    @Override
    public List<Map<String, Object>> getAmountTrend(Map<String, Object> params) {
        String period = (String) params.getOrDefault("period", "month");
        List<Map<String, Object>> data = reportMapper.getAmountTrend(params);
        return fillMissingDates(data, period);
    }

    @Override
    public List<Map<String, Object>> getStatusDistribution(Map<String, Object> params) {
        return reportMapper.getStatusDistribution(params);
    }

    @Override
    public List<Map<String, Object>> getOverdueRateTrend(Map<String, Object> params) {
        String period = (String) params.getOrDefault("period", "month");
        List<Map<String, Object>> data = reportMapper.getOverdueRateTrend(params);
        return fillMissingDates(data, period);
    }

    @Override
    public Map<String, Object> getRiskOverview(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        Integer totalRiskRecords = reportMapper.getTotalRiskRecords(params);
        Double avgRiskScore = reportMapper.getAvgRiskScore(params);
        Double highRiskRate = reportMapper.getHighRiskRate(params);
        Integer alertCount = reportMapper.getAlertCount(params);
        Double avgDisposalTime = reportMapper.getAvgDisposalTime(params);
        
        result.put("totalRiskRecords", totalRiskRecords != null ? totalRiskRecords : 0);
        result.put("avgRiskScore", avgRiskScore != null ? avgRiskScore : 0);
        result.put("highRiskRate", highRiskRate != null ? highRiskRate : 0);
        result.put("alertCount", alertCount != null ? alertCount : 0);
        result.put("avgDisposalTime", avgDisposalTime != null ? avgDisposalTime : 0);
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getRiskLevelDistribution(Map<String, Object> params) {
        return reportMapper.getRiskLevelDistribution(params);
    }

    @Override
    public List<Map<String, Object>> getScoreTrend(Map<String, Object> params) {
        String period = (String) params.getOrDefault("period", "month");
        List<Map<String, Object>> data = reportMapper.getScoreTrend(params);
        return fillMissingDates(data, period);
    }

    @Override
    public List<Map<String, Object>> getAlertStatistics(Map<String, Object> params) {
        return reportMapper.getAlertStatistics(params);
    }

    @Override
    public List<Map<String, Object>> getDisposalEfficiency(Map<String, Object> params) {
        String period = (String) params.getOrDefault("period", "month");
        List<Map<String, Object>> data = reportMapper.getDisposalEfficiency(params);
        return fillMissingDates(data, period);
    }

    private List<Map<String, Object>> fillMissingDates(List<Map<String, Object>> data, String period) {
        if (data == null || data.isEmpty()) {
            return data;
        }
        
        Map<String, Object> dateMap = new HashMap<>();
        for (Map<String, Object> item : data) {
            String date = (String) item.get("date");
            dateMap.put(date, item);
        }
        
        return data;
    }
}