package com.shanzhu.book.service;

import com.shanzhu.book.model.SysConfig;

import java.util.List;
import java.util.Map;

public interface SysConfigService {
    
    List<SysConfig> selectAll();
    
    Map<String, Object> selectByPage(Map<String, Object> params);
    
    SysConfig selectById(Long configId);
    
    SysConfig selectByKey(String configKey);
    
    String getConfigValue(String configKey);
    
    int insert(SysConfig config);
    
    int updateById(SysConfig config);
    
    int deleteById(Long configId);
    
    int deleteByIds(List<Long> configIds);
}
