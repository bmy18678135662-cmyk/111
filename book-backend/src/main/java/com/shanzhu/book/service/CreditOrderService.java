package com.shanzhu.book.service;

import com.shanzhu.book.model.CreditOrder;

import java.util.List;
import java.util.Map;

public interface CreditOrderService {
    List<CreditOrder> queryByPage(Map<String, Object> params);
    int getCount(Map<String, Object> params);
    CreditOrder getById(Long orderId);
    int save(CreditOrder order);
    int update(CreditOrder order);
    int delete(Long orderId);
    int logicDelete(Long orderId);
    int approveWriteoff(Long orderId, Long approverId);
    int disburseOrder(Long orderId, Long operatorId);
    int settleOrder(Long orderId);
}