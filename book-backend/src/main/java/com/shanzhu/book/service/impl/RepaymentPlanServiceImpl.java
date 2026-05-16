package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.RepaymentPlanMapper;
import com.shanzhu.book.model.CreditOrder;
import com.shanzhu.book.model.RepaymentPlan;
import com.shanzhu.book.service.CreditOrderService;
import com.shanzhu.book.service.RepaymentPlanService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class RepaymentPlanServiceImpl implements RepaymentPlanService {

    @Resource
    private RepaymentPlanMapper repaymentPlanMapper;
    
    @Resource
    private CreditOrderService creditOrderService;

    @Override
    public int save(RepaymentPlan plan) {
        Date now = new Date();
        plan.setCreateTime(now);
        plan.setUpdateTime(now);
        return repaymentPlanMapper.insert(plan);
    }

    @Override
    public int generateRepaymentPlan(Long orderId) {
        CreditOrder order = creditOrderService.getById(orderId);
        if (order == null) {
            return 0;
        }
        
        List<RepaymentPlan> plans = new ArrayList<>();
        BigDecimal loanAmount = order.getLoanAmount();
        Integer loanTerm = order.getLoanTerm();
        BigDecimal interestRate = order.getInterestRate();
        
        BigDecimal monthlyRate = interestRate.divide(new BigDecimal(100), 10, RoundingMode.HALF_UP)
                                             .divide(new BigDecimal(12), 10, RoundingMode.HALF_UP);
        
        BigDecimal monthlyPrincipal = loanAmount.divide(new BigDecimal(loanTerm), 10, RoundingMode.HALF_UP);
        
        Calendar calendar = Calendar.getInstance();
        Date startDate = order.getDisburseTime() != null ? order.getDisburseTime() : new Date();
        calendar.setTime(startDate);
        
        for (int i = 1; i <= loanTerm; i++) {
            RepaymentPlan plan = new RepaymentPlan();
            plan.setOrderId(orderId);
            plan.setPeriod(i);
            
            calendar.add(Calendar.MONTH, 1);
            plan.setDueDate(calendar.getTime());
            
            plan.setPrincipal(monthlyPrincipal.setScale(2, RoundingMode.HALF_UP));
            
            BigDecimal remainingPrincipal = loanAmount.subtract(monthlyPrincipal.multiply(new BigDecimal(i - 1)));
            BigDecimal monthlyInterest = remainingPrincipal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            plan.setInterest(monthlyInterest);
            
            plan.setTotalAmount(monthlyPrincipal.add(monthlyInterest).setScale(2, RoundingMode.HALF_UP));
            plan.setStatus("待还款");
            
            Date now = new Date();
            plan.setCreateTime(now);
            plan.setUpdateTime(now);
            
            plans.add(plan);
        }
        
        return repaymentPlanMapper.insertBatch(plans);
    }

    @Override
    public int update(RepaymentPlan plan) {
        plan.setUpdateTime(new Date());
        return repaymentPlanMapper.updateByIdSelective(plan);
    }

    @Override
    public RepaymentPlan getById(Long planId) {
        return repaymentPlanMapper.selectById(planId);
    }

    @Override
    public List<RepaymentPlan> getByOrderId(Long orderId) {
        return repaymentPlanMapper.selectByOrderId(orderId);
    }

    @Override
    public int deleteByOrderId(Long orderId) {
        return repaymentPlanMapper.deleteByOrderId(orderId);
    }
}
