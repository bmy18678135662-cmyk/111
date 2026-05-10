package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.AlertRecordMapper;
import com.shanzhu.book.model.AlertRecord;
import com.shanzhu.book.service.AlertRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class AlertRecordServiceImpl implements AlertRecordService {

    @Resource
    private AlertRecordMapper alertRecordMapper;

    @Override
    public List<AlertRecord> queryByPage(Map<String, Object> params) {
        return alertRecordMapper.selectByPage(params);
    }

    @Override
    public int getCount(Map<String, Object> params) {
        return alertRecordMapper.selectCount(params);
    }

    @Override
    public AlertRecord getById(Long alertId) {
        return alertRecordMapper.selectById(alertId);
    }

    @Override
    public List<AlertRecord> getByOrderId(Long orderId) {
        return alertRecordMapper.selectByOrderId(orderId);
    }

    @Override
    public int save(AlertRecord record) {
        Date now = new Date();
        record.setCreateTime(now);
        record.setUpdateTime(now);
        if (record.getTriggerTime() == null) {
            record.setTriggerTime(now);
        }
        return alertRecordMapper.insertSelective(record);
    }

    @Override
    public int update(AlertRecord record) {
        record.setUpdateTime(new Date());
        return alertRecordMapper.updateByIdSelective(record);
    }

    @Override
    public int delete(Long alertId) {
        return alertRecordMapper.deleteById(alertId);
    }

    @Override
    public int handle(Long alertId, String status, Long handlerId, String opinion) {
        AlertRecord record = alertRecordMapper.selectById(alertId);
        if (record == null) {
            return 0;
        }
        record.setAlertStatus(status);
        record.setHandlerId(handlerId);
        record.setHandleOpinion(opinion);
        record.setHandleTime(new Date());
        record.setUpdateTime(new Date());
        return alertRecordMapper.updateByIdSelective(record);
    }
}