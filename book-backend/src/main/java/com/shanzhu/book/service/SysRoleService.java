package com.shanzhu.book.service;

import com.shanzhu.book.model.SysRole;

import java.util.List;
import java.util.Map;

public interface SysRoleService {
    
    List<SysRole> selectAll();
    
    Map<String, Object> selectByPage(Map<String, Object> params);
    
    SysRole selectById(Long roleId);
    
    List<SysRole> selectByUserId(Long userId);
    
    int insert(SysRole role);
    
    int updateById(SysRole role);
    
    int deleteById(Long roleId);
    
    int deleteByIds(List<Long> roleIds);
    
    int assignMenu(Long roleId, List<Long> menuIds);
    
    List<Long> selectMenuIdsByRoleId(Long roleId);
}
