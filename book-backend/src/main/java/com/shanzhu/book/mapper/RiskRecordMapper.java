package com.shanzhu.book.mapper;

import com.shanzhu.book.model.RiskRecord;

import java.util.List;
import java.util.Map;

public interface RiskRecordMapper {
    List<RiskRecord> selectByPage(Map<String, Object> params);
    int selectCount(Map<String, Object> params);
    RiskRecord selectById(Long recordId);
    List<RiskRecord> selectByOrderId(Long orderId);
    int insert(RiskRecord record);
    int insertSelective(RiskRecord record);
    int updateById(RiskRecord record);
    int updateByIdSelective(RiskRecord record);
    int deleteById(Long recordId);
}