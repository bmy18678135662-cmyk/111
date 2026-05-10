package com.shanzhu.book.service;

import com.shanzhu.book.model.RiskRecord;

import java.util.List;
import java.util.Map;

public interface RiskRecordService {
    List<RiskRecord> queryByPage(Map<String, Object> params);
    int getCount(Map<String, Object> params);
    RiskRecord getById(Long recordId);
    List<RiskRecord> getByOrderId(Long orderId);
    int save(RiskRecord record);
    int update(RiskRecord record);
    int delete(Long recordId);
    int review(Long recordId, String status, Long reviewerId, String opinion);
}