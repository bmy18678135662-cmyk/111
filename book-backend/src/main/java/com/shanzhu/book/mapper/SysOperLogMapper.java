package com.shanzhu.book.mapper;

import com.shanzhu.book.model.SysOperLog;

import java.util.List;
import java.util.Map;

public interface SysOperLogMapper {
    
    List<SysOperLog> selectByPage(Map<String, Object> params);
    
    int selectCount(Map<String, Object> params);
    
    SysOperLog selectById(Long logId);
    
    int insert(SysOperLog log);
    
    int deleteById(Long logId);
    
    int deleteByIds(List<Long> logIds);
    
    List<SysOperLog> selectByParams(Map<String, Object> params);
}
