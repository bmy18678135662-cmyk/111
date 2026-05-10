package com.shanzhu.book.web;

import com.shanzhu.book.model.SysOperLog;
import com.shanzhu.book.service.SysOperLogService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system/log")
public class SysOperLogController {

    @Resource
    private SysOperLogService sysOperLogService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int limit,
                                    @RequestParam(required = false) String operModule,
                                    @RequestParam(required = false) String operType,
                                    @RequestParam(required = false) String startTime,
                                    @RequestParam(required = false) String endTime) {
        Map<String, Object> params = new HashMap<>();
        params.put("page", page * limit);
        params.put("limit", limit);
        params.put("operModule", operModule);
        params.put("operType", operType);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return sysOperLogService.selectByPage(params);
    }

    @GetMapping("/{logId}")
    public Map<String, Object> getById(@PathVariable Long logId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysOperLogService.selectById(logId));
        return result;
    }
}
