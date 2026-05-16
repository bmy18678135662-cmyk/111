package com.shanzhu.book.service;

import com.shanzhu.book.model.SysMenu;

import java.util.List;

public interface SysMenuService {
    
    List<SysMenu> selectAll();
    
    List<SysMenu> selectMenuTree();
    
    SysMenu selectById(Long menuId);
    
    List<SysMenu> selectByRoleId(Long roleId);
    
    int insert(SysMenu menu);
    
    int updateById(SysMenu menu);
    
    int deleteById(Long menuId);
}
