package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.UserMapper;
import com.shanzhu.book.mapper.SysUserRoleMapper;
import com.shanzhu.book.model.User;
import com.shanzhu.book.service.UserService;
import com.shanzhu.book.utils.SHA256Util;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private RedisTemplate<Object, Object> redisTemplate;

    @Override
    public User login(User user) {
        String encryptedPassword = SHA256Util.encrypt(user.getPassword());
        return userMapper.selectByUsernameAndPassword(user.getUsername(), encryptedPassword);
    }

    @Override
    public void saveUser(String token, User user) {
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.opsForValue().set(token, user, 1, TimeUnit.HOURS);
    }

    @Override
    public User getUser(String token) {
        return (User) redisTemplate.opsForValue().get(token);
    }

    @Override
    public void removeUser(String token) {
        redisTemplate.delete(token);
    }

    @Override
    public Integer register(String username, String password) {
        User tmp = userMapper.selectByUsername(username);
        if(tmp != null) return 0;

        User user = new User();
        user.setUsername(username);
        user.setPassword(SHA256Util.encrypt(password));
        user.setStatus((byte)1);
        user.setRole((byte)1);
        return userMapper.insertSelective(user);
    }

    @Override
    public void setPassword(Long id, String password) {
        User user = new User();
        user.setUserId(id);
        user.setPassword(SHA256Util.encrypt(password));
        userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public Integer getCount() {
        return userMapper.selectCount();
    }

    @Override
    public List<User> queryUsers() {
        return userMapper.selectAll();
    }

    @Override
    public int getSearchCount(Map<String, Object> params) {
        return userMapper.selectCountBySearch(params);
    }

    @Override
    public List<User> searchUsersByPage(Map<String, Object> params) {
        return userMapper.selectBySearch(params);
    }

    @Override
    public Integer addUser(User user) {
        user.setPassword(SHA256Util.encrypt(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus((byte) 1);
        }
        if (user.getRole() == null) {
            user.setRole((byte) 1);
        }
        return userMapper.insertSelective(user);
    }

    @Override
    public Integer deleteUser(User user) {
        if(user.getUserId() == 1) return -2;
        return userMapper.deleteByPrimaryKey(user.getUserId());
    }

    @Override
    public Integer deleteUsers(List<User> users) {
        int count = 0;
        for(User user : users) {
            count += deleteUser(user);
        }
        return count;
    }

    @Override
    public Integer updateUser(User user) {
        return userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        return sysUserRoleMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    @Transactional
    public int assignRoles(Long userId, List<Long> roleIds) {
        sysUserRoleMapper.deleteByUserId(userId);
        if (roleIds != null && !roleIds.isEmpty()) {
            return sysUserRoleMapper.batchInsert(userId, roleIds);
        }
        return 1;
    }

}