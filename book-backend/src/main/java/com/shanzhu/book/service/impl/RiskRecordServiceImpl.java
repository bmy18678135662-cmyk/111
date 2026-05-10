package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.RiskRecordMapper;
import com.shanzhu.book.model.RiskRecord;
import com.shanzhu.book.service.RiskRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class RiskRecordServiceImpl implements RiskRecordService {

    @Resource
    private RiskRecordMapper riskRecordMapper;

    @Override
    public List<RiskRecord> queryByPage(Map<String, Object> params) {
        return riskRecordMapper.selectByPage(params);
    }

    @Override
    public int getCount(Map<String, Object> params) {
        return riskRecordMapper.selectCount(params);
    }

    @Override
    public RiskRecord getById(Long recordId) {
        return riskRecordMapper.selectById(recordId);
    }

    @Override
    public List<RiskRecord> getByOrderId(Long orderId) {
        return riskRecordMapper.selectByOrderId(orderId);
    }

    @Override
    public int save(RiskRecord record) {
        Date now = new Date();
        record.setCreateTime(now);
        record.setUpdateTime(now);
        return riskRecordMapper.insertSelective(record);
    }

    @Override
    public int update(RiskRecord record) {
        record.setUpdateTime(new Date());
        return riskRecordMapper.updateByIdSelective(record);
    }

    @Override
    public int delete(Long recordId) {
        return riskRecordMapper.deleteById(recordId);
    }

    @Override
    public int review(Long recordId, String status, Long reviewerId, String opinion) {
        RiskRecord record = riskRecordMapper.selectById(recordId);
        if (record == null) {
            return 0;
        }
        record.setReviewStatus(status);
        record.setReviewerId(reviewerId);
        record.setReviewOpinion(opinion);
        record.setUpdateTime(new Date());
        return riskRecordMapper.updateByIdSelective(record);
    }
}