package com.shanzhu.book.service;

import com.shanzhu.book.model.AlertRecord;

import java.util.List;
import java.util.Map;

public interface AlertRecordService {
    List<AlertRecord> queryByPage(Map<String, Object> params);
    int getCount(Map<String, Object> params);
    AlertRecord getById(Long alertId);
    List<AlertRecord> getByOrderId(Long orderId);
    int save(AlertRecord record);
    int update(AlertRecord record);
    int delete(Long alertId);
    int handle(Long alertId, String status, Long handlerId, String opinion);
}