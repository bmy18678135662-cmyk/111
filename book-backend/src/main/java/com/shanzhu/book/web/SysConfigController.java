package com.shanzhu.book.web;

import com.shanzhu.book.model.SysConfig;
import com.shanzhu.book.service.SysConfigService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/config")
public class SysConfigController {

    @Resource
    private SysConfigService sysConfigService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int limit,
                                    @RequestParam(required = false) String configName) {
        Map<String, Object> params = new HashMap<>();
        params.put("page", page * limit);
        params.put("limit", limit);
        params.put("configName", configName);
        return sysConfigService.selectByPage(params);
    }

    @GetMapping("/all")
    public Map<String, Object> all() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysConfigService.selectAll());
        return result;
    }

    @GetMapping("/{configId}")
    public Map<String, Object> getById(@PathVariable Long configId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysConfigService.selectById(configId));
        return result;
    }

    @GetMapping("/key/{configKey}")
    public Map<String, Object> getByKey(@PathVariable String configKey) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysConfigService.getConfigValue(configKey));
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody SysConfig config) {
        Map<String, Object> result = new HashMap<>();
        try {
            sysConfigService.insert(config);
            result.put("code", 200);
            result.put("msg", "添加成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "添加失败：" + e.getMessage());
        }
        return result;
    }

    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody SysConfig config) {
        Map<String, Object> result = new HashMap<>();
        try {
            sysConfigService.updateById(config);
            result.put("code", 200);
            result.put("msg", "更新成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "更新失败：" + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{configId}")
    public Map<String, Object> delete(@PathVariable Long configId) {
        Map<String, Object> result = new HashMap<>();
        try {
            sysConfigService.deleteById(configId);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败：" + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/batch")
    public Map<String, Object> batchDelete(@RequestBody List<Long> configIds) {
        Map<String, Object> result = new HashMap<>();
        try {
            sysConfigService.deleteByIds(configIds);
            result.put("code", 200);
            result.put("msg", "批量删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "批量删除失败：" + e.getMessage());
        }
        return result;
    }
}
