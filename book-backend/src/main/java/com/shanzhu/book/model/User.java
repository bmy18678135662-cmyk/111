package com.shanzhu.book.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户信息
 *
 * @author: ShanZhu
 * @date: 2023-12-31
 */
@Data
public class User implements Serializable {

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态（1-启用 0-禁用）
     */
    private Byte status;

    /**
     * 角色（1-管理员，2-风控专员，3-信贷业务员）
     */
    private Byte role;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}