package com.shanzhu.book.web;

import com.shanzhu.book.model.User;
import com.shanzhu.book.service.UserService;
import com.shanzhu.book.utils.PageUtils;
import com.shanzhu.book.utils.R;
import com.shanzhu.book.utils.TokenProcessor;
import com.shanzhu.book.utils.SHA256Util;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 登录
     *
     * @param user 用户信息
     * @return 登录信息
     */
    @RequestMapping(value = "/login")
    public Map<String, Object> login(@RequestBody User user) {
        User userObj = userService.login(user);
        if (userObj == null) {
            return R.getResultMap(420, "账号或密码错误");
        } else {
            String token = TokenProcessor.getInstance().generateToken();
            userService.saveUser(token, userObj);
            return R.getResultMap(200, "登录成功",
                    new HashMap<String, String>() {{
                        put("token", token);
                    }});
        }
    }

    /**
     * 查看用户信息
     *
     * @param token 用户token
     * @return 用户信息
     */
    @RequestMapping(value = "/info")
    public Map<String, Object> info(String token) {
        User user = userService.getUser(token);
        if (user == null) {
            return R.getResultMap(420, "获取用户信息失败");
        } else {
            return R.getResultMap(200, "获取用户信息成功", user);
        }
    }

    /**
     * 退出登录
     *
     * @param token 用户token
     * @return 结果
     */
    @RequestMapping(value = "/logout")
    public Map<String, Object> logout(String token) {
        userService.removeUser(token);
        return R.getResultMap(200, "退出登录成功");
    }

    /**
     * 注册
     *
     * @param username 用户名
     * @param password 密码
     * @return 结果
     */
    @RequestMapping(value = "/register")
    public Integer register(String username, String password) {
        return userService.register(username, password);
    }

    /**
     * 修改密码
     *
     * @param userId      用户id
     * @param username    用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 结果
     */
    @RequestMapping(value = {"/alterPassword", "reader/alterPassword"}, method = RequestMethod.POST)
    public Map<String, Object> alterPassword(@RequestBody Map<String, Object> params) {
        Long userId = params.get("userId") != null ? Long.parseLong(params.get("userId").toString()) : null;
        String oldPassword = params.get("oldPassword") != null ? params.get("oldPassword").toString() : null;
        String newPassword = params.get("newPassword") != null ? params.get("newPassword").toString() : null;

        if (userId == null || newPassword == null) {
            return R.getResultMap(400, "参数错误");
        }

        if (oldPassword == null || oldPassword.isEmpty()) {
            userService.setPassword(userId, newPassword);
            return R.getResultMap(200, "密码重置成功");
        }

        User userObj = new User();
        userObj.setUserId(userId);
        userObj.setPassword(oldPassword);

        User user = userService.login(userObj);
        if (user == null) {
            return R.getResultMap(420, "旧密码错误");
        } else {
            userService.setPassword(userId, newPassword);
            return R.getResultMap(200, "密码修改成功");
        }
    }

    /**
     * 获得数量
     *
     * @return 数量
     */
    @GetMapping(value = "/getCount")
    public Integer getCount() {
        return userService.getCount();
    }

    /**
     * 查询所有用户
     * @return 用户
     */
    @GetMapping(value = "/queryUsers")
    public List<User> queryUsers() {
        return userService.queryUsers();
    }


    /**
     * 分页查询用户
     *
     * @param params {page, limit, username, realName, status}
     * @return 用户信息
     */
    @GetMapping(value = "/queryUsersByPage")
    public Map<String, Object> queryUsersByPage(@RequestParam Map<String, Object> params) {
        PageUtils.parsePageParams(params);
        int count = userService.getSearchCount(params);
        List<User> users = userService.searchUsersByPage(params);
        return R.getListResultMap(0, "success", count, users);
    }

    /**
     * 添加用户
     *
     * @param user 用户信息
     * @return 结果
     */
    @PostMapping(value = "/addUser")
    public Map<String, Object> addUser(@RequestBody User user) {
        int result = userService.addUser(user);
        if (result > 0) {
            return R.getResultMap(200, "添加成功", result);
        } else {
            return R.getResultMap(500, "添加失败");
        }
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    @DeleteMapping(value = "/deleteUser/{userId}")
    public Map<String, Object> deleteUser(@PathVariable Long userId) {
        User user = new User();
        user.setUserId(userId);
        int result = userService.deleteUser(user);
        if (result == -2) {
            return R.getResultMap(500, "不能删除管理员");
        } else if (result > 0) {
            return R.getResultMap(200, "删除成功", result);
        } else {
            return R.getResultMap(500, "删除失败");
        }
    }

    /**
     * 批量删除用户
     *
     * @param userIds 用户ID列表
     * @return 结果
     */
    @DeleteMapping(value = "/deleteUsers")
    public Map<String, Object> deleteUsers(@RequestBody List<Long> userIds) {
        int count = 0;
        for(Long userId : userIds) {
            User user = new User();
            user.setUserId(userId);
            int result = userService.deleteUser(user);
            if (result == -2) {
                continue;
            }
            count += result;
        }
        if (count > 0) {
            return R.getResultMap(200, "删除成功", count);
        } else {
            return R.getResultMap(500, "删除失败");
        }
    }

    /**
     * 更新用户
     *
     * @param user 用户信息
     * @return 结果
     */
    @PostMapping(value = "/updateUser")
    public Map<String, Object> updateUser(@RequestBody User user) {
        int result = userService.updateUser(user);
        if (result > 0) {
            return R.getResultMap(200, "更新成功", result);
        } else {
            return R.getResultMap(500, "更新失败");
        }
    }

    @GetMapping(value = "/roleIds/{userId}")
    public Map<String, Object> getRoleIdsByUserId(@PathVariable Long userId) {
        try {
            List<Long> roleIds = userService.getRoleIdsByUserId(userId);
            return R.getResultMap(200, "获取成功", roleIds);
        } catch (Exception e) {
            return R.getResultMap(500, "获取失败：" + e.getMessage());
        }
    }

    @PostMapping(value = "/assignRoles")
    public Map<String, Object> assignRoles(@RequestParam Long userId, @RequestBody List<Long> roleIds) {
        try {
            int result = userService.assignRoles(userId, roleIds);
            return R.getResultMap(200, "分配成功", result);
        } catch (Exception e) {
            return R.getResultMap(500, "分配失败：" + e.getMessage());
        }
    }

}