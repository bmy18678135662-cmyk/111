package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class SysRole implements Serializable {
    private Long roleId;
    private String roleName;
    private String roleKey;
    private Integer roleSort;
    private Integer status;
    private Integer delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
    
    private List<Long> menuIds;
}
