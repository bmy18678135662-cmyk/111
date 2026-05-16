package com.shanzhu.book.service;

import com.shanzhu.book.model.User;

import java.util.List;
import java.util.Map;

public interface UserService {

    User login(User user);

    void saveUser(String token, User user);

    User getUser(String token);

    void removeUser(String token);

    Integer register(String username, String password);

    void setPassword(Long id, String password);

    Integer getCount();

    List<User> queryUsers();

    int getSearchCount(Map<String, Object> searchParam);

    List<User> searchUsersByPage(Map<String, Object> params);

    Integer addUser(User user);

    Integer deleteUser(User user);

    Integer deleteUsers(List<User> users);

    Integer updateUser(User user);
    
    List<Long> getRoleIdsByUserId(Long userId);
    
    int assignRoles(Long userId, List<Long> roleIds);
}