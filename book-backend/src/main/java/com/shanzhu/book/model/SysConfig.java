package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class SysConfig implements Serializable {
    private Long configId;
    private String configName;
    private String configKey;
    private String configValue;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
