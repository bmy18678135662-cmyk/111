package com.shanzhu.book.mapper;

import com.shanzhu.book.model.SysConfig;

import java.util.List;
import java.util.Map;

public interface SysConfigMapper {
    
    List<SysConfig> selectAll();
    
    List<SysConfig> selectByPage(Map<String, Object> params);
    
    int selectCount(Map<String, Object> params);
    
    SysConfig selectById(Long configId);
    
    SysConfig selectByKey(String configKey);
    
    int insert(SysConfig config);
    
    int updateById(SysConfig config);
    
    int deleteById(Long configId);
    
    int deleteByIds(List<Long> configIds);
}
