package com.shanzhu.book.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper {
    
    List<Long> selectRoleIdsByUserId(Long userId);
    
    int deleteByUserId(Long userId);
    
    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);
}
