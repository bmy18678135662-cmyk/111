package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.CreditOrderMapper;
import com.shanzhu.book.model.CreditOrder;
import com.shanzhu.book.service.CreditOrderService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class CreditOrderServiceImpl implements CreditOrderService {

    @Resource
    private CreditOrderMapper creditOrderMapper;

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
    public int approveWriteoff(Long orderId, Long approverId) {
        CreditOrder order = creditOrderMapper.selectById(orderId);
        if (order == null) {
            return 0;
        }
        order.setOrderStatus("核销通过");
        order.setApproveUserId(approverId);
        order.setApproveTime(new Date());
        order.setUpdateTime(new Date());
        return creditOrderMapper.updateByIdSelective(order);
    }
}