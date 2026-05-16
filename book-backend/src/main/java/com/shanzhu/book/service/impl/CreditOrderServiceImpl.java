package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.CreditOrderMapper;
import com.shanzhu.book.model.CreditOrder;
import com.shanzhu.book.service.CreditOrderService;
import com.shanzhu.book.service.RepaymentPlanService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class CreditOrderServiceImpl implements CreditOrderService {

    @Resource
    private CreditOrderMapper creditOrderMapper;
    
    @Resource
    private RepaymentPlanService repaymentPlanService;

    @Override
    public List<CreditOrder> queryByPage(Map<String, Object> params) {
        return creditOrderMapper.selectByPage(params);
    }

    @Override
    public int getCount(Map<String, Object> params) {
        return creditOrderMapper.selectCount(params);
    }

    @Override
    public CreditOrder getById(Long orderId) {
        return creditOrderMapper.selectById(orderId);
    }

    @Override
    public int save(CreditOrder order) {
        Date now = new Date();
        order.setCreateTime(now);
        order.setUpdateTime(now);
        order.setDeleted(0);
        order.setTotalRepaid(BigDecimal.ZERO);
        return creditOrderMapper.insertSelective(order);
    }

    @Override
    public int update(CreditOrder order) {
        order.setUpdateTime(new Date());
        return creditOrderMapper.updateByIdSelective(order);
    }

    @Override
    public int delete(Long orderId) {
        return creditOrderMapper.deleteById(orderId);
    }
    
    @Override
    public int logicDelete(Long orderId) {
        CreditOrder order = new CreditOrder();
        order.setOrderId(orderId);
        order.setDeleted(1);
        order.setUpdateTime(new Date());
        return creditOrderMapper.updateByIdSelective(order);
    }

    @Override
    public int approveWriteoff(Long orderId, Long approverId) {
        CreditOrder order = creditOrderMapper.selectById(orderId);
        if (order == null) {
            return 0;
        }
        order.setOrderStatus("已核销");
        order.setStage("贷后");
        order.setApproveUserId(approverId);
        order.setApproveTime(new Date());
        order.setUpdateTime(new Date());
        return creditOrderMapper.updateByIdSelective(order);
    }
    
    @Override
    public int disburseOrder(Long orderId, Long operatorId) {
        CreditOrder order = creditOrderMapper.selectById(orderId);
        if (order == null) {
            return 0;
        }
        Date now = new Date();
        order.setOrderStatus("还款中");
        order.setStage("贷中");
        order.setDisburseTime(now);
        order.setApproveUserId(operatorId);
        order.setApproveTime(now);
        order.setUpdateTime(now);
        int result = creditOrderMapper.updateByIdSelective(order);
        if (result > 0) {
            repaymentPlanService.generateRepaymentPlan(orderId);
        }
        return result;
    }
    
    @Override
    public int settleOrder(Long orderId) {
        CreditOrder order = creditOrderMapper.selectById(orderId);
        if (order == null) {
            return 0;
        }
        order.setOrderStatus("已结清");
        order.setStage("贷后");
        order.setSettleTime(new Date());
        order.setUpdateTime(new Date());
        return creditOrderMapper.updateByIdSelective(order);
    }
}
