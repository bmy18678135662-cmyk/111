package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.SysMenuMapper;
import com.shanzhu.book.model.SysMenu;
import com.shanzhu.book.service.SysMenuService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Resource
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<SysMenu> selectAll() {
        return sysMenuMapper.selectAll();
    }

    @Override
    public List<SysMenu> selectMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildMenuTree(allMenus, 0L);
    }

    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId().equals(parentId)) {
                menu.setChildren(buildMenuTree(menus, menu.getMenuId()));
                tree.add(menu);
            }
        }
        return tree;
    }

    @Override
    public SysMenu selectById(Long menuId) {
        return sysMenuMapper.selectById(menuId);
    }

    @Override
    public List<SysMenu> selectByRoleId(Long roleId) {
        return sysMenuMapper.selectByRoleId(roleId);
    }

    @Override
    public int insert(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getOrderNum() == null) {
            menu.setOrderNum(0);
        }
        if (menu.getIsFrame() == null) {
            menu.setIsFrame(1);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        return sysMenuMapper.insert(menu);
    }

    @Override
    public int updateById(SysMenu menu) {
        return sysMenuMapper.updateById(menu);
    }

    @Override
    public int deleteById(Long menuId) {
        return sysMenuMapper.deleteById(menuId);
    }
}
