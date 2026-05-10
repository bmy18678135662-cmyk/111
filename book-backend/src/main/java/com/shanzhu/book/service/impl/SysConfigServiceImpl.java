package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.SysConfigMapper;
import com.shanzhu.book.model.SysConfig;
import com.shanzhu.book.service.SysConfigService;
import com.shanzhu.book.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Resource
    private SysConfigMapper sysConfigMapper;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    private static final String REDIS_KEY_PREFIX = "sys:config:";

    @Override
    public List<SysConfig> selectAll() {
        return sysConfigMapper.selectAll();
    }

    @Override
    public Map<String, Object> selectByPage(Map<String, Object> params) {
        int count = sysConfigMapper.selectCount(params);
        List<SysConfig> list = sysConfigMapper.selectByPage(params);
        return R.getListResultMap(200, "success", count, list);
    }

    @Override
    public SysConfig selectById(Long configId) {
        return sysConfigMapper.selectById(configId);
    }

    @Override
    public SysConfig selectByKey(String configKey) {
        return sysConfigMapper.selectByKey(configKey);
    }

    @Override
    public String getConfigValue(String configKey) {
        if (redisTemplate != null) {
            String value = redisTemplate.opsForValue().get(REDIS_KEY_PREFIX + configKey);
            if (value != null) {
                return value;
            }
        }
        SysConfig config = sysConfigMapper.selectByKey(configKey);
        if (config != null) {
            if (redisTemplate != null) {
                redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + configKey, config.getConfigValue());
            }
            return config.getConfigValue();
        }
        return null;
    }

    @Override
    public int insert(SysConfig config) {
        int result = sysConfigMapper.insert(config);
        if (redisTemplate != null && config.getConfigKey() != null) {
            redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    @Override
    public int updateById(SysConfig config) {
        int result = sysConfigMapper.updateById(config);
        if (redisTemplate != null && config.getConfigKey() != null) {
            redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    @Override
    public int deleteById(Long configId) {
        SysConfig config = sysConfigMapper.selectById(configId);
        int result = sysConfigMapper.deleteById(configId);
        if (redisTemplate != null && config != null && config.getConfigKey() != null) {
            redisTemplate.delete(REDIS_KEY_PREFIX + config.getConfigKey());
        }
        return result;
    }

    @Override
    public int deleteByIds(List<Long> configIds) {
        for (Long configId : configIds) {
            deleteById(configId);
        }
        return configIds.size();
    }
}
