package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.SysOperLogMapper;
import com.shanzhu.book.model.SysOperLog;
import com.shanzhu.book.service.SysOperLogService;
import com.shanzhu.book.utils.R;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SysOperLogServiceImpl implements SysOperLogService {

    @Resource
    private SysOperLogMapper sysOperLogMapper;

    @Override
    public Map<String, Object> selectByPage(Map<String, Object> params) {
        int count = sysOperLogMapper.selectCount(params);
        List<SysOperLog> list = sysOperLogMapper.selectByPage(params);
        return R.getListResultMap(200, "success", count, list);
    }

    @Override
    public SysOperLog selectById(Long logId) {
        return sysOperLogMapper.selectById(logId);
    }

    @Override
    public int insert(SysOperLog log) {
        return sysOperLogMapper.insert(log);
    }

    @Override
    public List<SysOperLog> selectByParams(Map<String, Object> params) {
        return sysOperLogMapper.selectByParams(params);
    }
}
