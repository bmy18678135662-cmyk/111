package com.shanzhu.book.mapper;

import com.shanzhu.book.model.AlertRecord;

import java.util.List;
import java.util.Map;

public interface AlertRecordMapper {
    List<AlertRecord> selectByPage(Map<String, Object> params);
    int selectCount(Map<String, Object> params);
    AlertRecord selectById(Long alertId);
    List<AlertRecord> selectByOrderId(Long orderId);
    int insert(AlertRecord record);
    int insertSelective(AlertRecord record);
    int updateById(AlertRecord record);
    int updateByIdSelective(AlertRecord record);
    int deleteById(Long alertId);
}