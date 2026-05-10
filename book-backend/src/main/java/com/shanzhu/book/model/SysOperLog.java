package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class SysOperLog implements Serializable {
    private Long logId;
    private Long userId;
    private String username;
    private String operModule;
    private String operType;
    private String operContent;
    private String operResult;
    private Date operTime;
    private String operIp;
    private String requestMethod;
    private String requestUrl;
    private Integer costTime;
}
