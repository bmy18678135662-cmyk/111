package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.SysRoleMapper;
import com.shanzhu.book.model.SysRole;
import com.shanzhu.book.service.SysRoleService;
import com.shanzhu.book.utils.R;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Override
    public List<SysRole> selectAll() {
        return sysRoleMapper.selectAll();
    }

    @Override
    public Map<String, Object> selectByPage(Map<String, Object> params) {
        int count = sysRoleMapper.selectCount(params);
        List<SysRole> list = sysRoleMapper.selectByPage(params);
        return R.getListResultMap(200, "success", count, list);
    }

    @Override
    public SysRole selectById(Long roleId) {
        return sysRoleMapper.selectById(roleId);
    }

    @Override
    public List<SysRole> selectByUserId(Long userId) {
        return sysRoleMapper.selectByUserId(userId);
    }

    @Override
    public int insert(SysRole role) {
        if (role.getRoleSort() == null) {
            role.setRoleSort(0);
        }
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        return sysRoleMapper.insert(role);
    }

    @Override
    public int updateById(SysRole role) {
        return sysRoleMapper.updateById(role);
    }

    @Override
    public int deleteById(Long roleId) {
        return sysRoleMapper.deleteById(roleId);
    }

    @Override
    public int deleteByIds(List<Long> roleIds) {
        return sysRoleMapper.deleteByIds(roleIds);
    }

    @Override
    @Transactional
    public int assignMenu(Long roleId, List<Long> menuIds) {
        sysRoleMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            return sysRoleMapper.batchInsertRoleMenu(roleId, menuIds);
        }
        return 1;
    }

    @Override
    public List<Long> selectMenuIdsByRoleId(Long roleId) {
        return sysRoleMapper.selectMenuIdsByRoleId(roleId);
    }
}
