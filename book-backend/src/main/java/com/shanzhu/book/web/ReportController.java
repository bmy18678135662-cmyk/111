package com.shanzhu.book.web;

import com.shanzhu.book.service.ReportService;
import com.shanzhu.book.utils.R;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/report")
public class ReportController {

    @Resource
    private ReportService reportService;

    @GetMapping("/business/overview")
    public Map<String, Object> getBusinessOverview(@RequestParam Map<String, Object> params) {
        Map<String, Object> result = reportService.getBusinessOverview(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/business/order-trend")
    public Map<String, Object> getOrderTrend(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getOrderTrend(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/business/amount-trend")
    public Map<String, Object> getAmountTrend(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getAmountTrend(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/business/status-distribution")
    public Map<String, Object> getStatusDistribution(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getStatusDistribution(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/business/overdue-rate")
    public Map<String, Object> getOverdueRate(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getOverdueRateTrend(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/risk/overview")
    public Map<String, Object> getRiskOverview(@RequestParam Map<String, Object> params) {
        Map<String, Object> result = reportService.getRiskOverview(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/risk/level-distribution")
    public Map<String, Object> getRiskLevelDistribution(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getRiskLevelDistribution(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/risk/score-trend")
    public Map<String, Object> getScoreTrend(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getScoreTrend(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/risk/alert-statistics")
    public Map<String, Object> getAlertStatistics(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getAlertStatistics(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/risk/disposal-efficiency")
    public Map<String, Object> getDisposalEfficiency(@RequestParam Map<String, Object> params) {
        List<Map<String, Object>> result = reportService.getDisposalEfficiency(params);
        return R.getResultMap(200, "success", result);
    }

    @GetMapping("/dashboard/data")
    public Map<String, Object> getDashboardData(@RequestParam Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("business", reportService.getBusinessOverview(params));
        result.put("risk", reportService.getRiskOverview(params));
        result.put("orderTrend", reportService.getOrderTrend(params));
        result.put("amountTrend", reportService.getAmountTrend(params));
        result.put("riskLevelDistribution", reportService.getRiskLevelDistribution(params));
        result.put("statusDistribution", reportService.getStatusDistribution(params));
        return R.getResultMap(200, "success", result);
    }
}