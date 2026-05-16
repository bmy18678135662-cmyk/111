package com.shanzhu.book.mapper;

import com.shanzhu.book.model.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysRoleMapper {
    
    List<SysRole> selectAll();
    
    List<SysRole> selectByPage(Map<String, Object> params);
    
    int selectCount(Map<String, Object> params);
    
    SysRole selectById(Long roleId);
    
    List<SysRole> selectByUserId(Long userId);
    
    int insert(SysRole role);
    
    int updateById(SysRole role);
    
    int deleteById(Long roleId);
    
    int deleteByIds(List<Long> roleIds);
    
    int deleteRoleMenuByRoleId(Long roleId);
    
    int batchInsertRoleMenu(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
    
    List<Long> selectMenuIdsByRoleId(Long roleId);
}
