package com.shanzhu.book.web;

import com.shanzhu.book.model.SysMenu;
import com.shanzhu.book.service.SysMenuService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/menu")
public class SysMenuController {

    @Resource
    private SysMenuService sysMenuService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysMenuService.selectAll());
        return result;
    }

    @GetMapping("/tree")
    public Map<String, Object> tree() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysMenuService.selectMenuTree());
        return result;
    }

    @GetMapping("/{menuId}")
    public Map<String, Object> getById(@PathVariable Long menuId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysMenuService.selectById(menuId));
        return result;
    }

    @GetMapping("/role/{roleId}")
    public Map<String, Object> getByRoleId(@PathVariable Long roleId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysMenuService.selectByRoleId(roleId));
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody SysMenu menu) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysMenuService.insert(menu);
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "添加成功");
            } else {
                result.put("code", 500);
                result.put("msg", "添加失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "添加失败：" + e.getMessage());
        }
        return result;
    }

    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody SysMenu menu) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysMenuService.updateById(menu);
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "更新成功");
            } else {
                result.put("code", 500);
                result.put("msg", "更新失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "更新失败：" + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{menuId}")
    public Map<String, Object> delete(@PathVariable Long menuId) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysMenuService.deleteById(menuId);
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "删除成功");
            } else {
                result.put("code", 500);
                result.put("msg", "删除失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败：" + e.getMessage());
        }
        return result;
    }
}
