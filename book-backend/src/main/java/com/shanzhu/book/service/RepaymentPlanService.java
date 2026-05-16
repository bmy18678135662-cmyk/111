package com.shanzhu.book.service;

import com.shanzhu.book.model.RepaymentPlan;

import java.util.List;

public interface RepaymentPlanService {
    
    int save(RepaymentPlan plan);
    
    int generateRepaymentPlan(Long orderId);
    
    int update(RepaymentPlan plan);
    
    RepaymentPlan getById(Long planId);
    
    List<RepaymentPlan> getByOrderId(Long orderId);
    
    int deleteByOrderId(Long orderId);
}
