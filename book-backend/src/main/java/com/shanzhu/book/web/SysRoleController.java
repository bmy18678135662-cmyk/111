package com.shanzhu.book.web;

import com.shanzhu.book.model.SysRole;
import com.shanzhu.book.service.SysRoleService;
import com.shanzhu.book.utils.R;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Resource
    private SysRoleService sysRoleService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int limit,
                                     @RequestParam(required = false) String roleName) {
        Map<String, Object> params = new HashMap<>();
        params.put("page", page * limit);
        params.put("limit", limit);
        params.put("roleName", roleName);
        return sysRoleService.selectByPage(params);
    }

    @GetMapping("/all")
    public Map<String, Object> all() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysRoleService.selectAll());
        return result;
    }

    @GetMapping("/{roleId}")
    public Map<String, Object> getById(@PathVariable Long roleId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysRoleService.selectById(roleId));
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getByUserId(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysRoleService.selectByUserId(userId));
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody SysRole role) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysRoleService.insert(role);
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
    public Map<String, Object> update(@RequestBody SysRole role) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysRoleService.updateById(role);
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

    @DeleteMapping("/{roleId}")
    public Map<String, Object> delete(@PathVariable Long roleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysRoleService.deleteById(roleId);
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

    @DeleteMapping("/batch")
    public Map<String, Object> batchDelete(@RequestBody List<Long> roleIds) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysRoleService.deleteByIds(roleIds);
            result.put("code", 200);
            result.put("msg", "批量删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "批量删除失败：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/menu/{roleId}")
    public Map<String, Object> getMenuIds(@PathVariable Long roleId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysRoleService.selectMenuIdsByRoleId(roleId));
        return result;
    }

    @PostMapping("/assign")
    public Map<String, Object> assignMenu(@RequestParam Long roleId, @RequestBody List<Long> menuIds) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = sysRoleService.assignMenu(roleId, menuIds);
            result.put("code", 200);
            result.put("msg", "分配权限成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "分配权限失败：" + e.getMessage());
        }
        return result;
    }
}
