package com.shanzhu.book.service;

import com.shanzhu.book.model.SysOperLog;

import java.util.List;
import java.util.Map;

public interface SysOperLogService {
    
    Map<String, Object> selectByPage(Map<String, Object> params);
    
    SysOperLog selectById(Long logId);
    
    int insert(SysOperLog log);
    
    List<SysOperLog> selectByParams(Map<String, Object> params);
}
