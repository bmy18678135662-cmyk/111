package com.shanzhu.book.mapper;

import com.shanzhu.book.model.SysMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysMenuMapper {
    
    List<SysMenu> selectAll();
    
    SysMenu selectById(Long menuId);
    
    List<SysMenu> selectByRoleId(Long roleId);
    
    int insert(SysMenu menu);
    
    int updateById(SysMenu menu);
    
    int deleteById(Long menuId);
}
