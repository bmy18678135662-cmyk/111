package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class RiskMaterial implements Serializable {
    private Long fileId;
    private Long orderId;
    private String fileType;
    private String filePath;
    private String fileName;
    private Long fileSize;
    private String parseStatus;
    private String parseResult;
    private Date createTime;
    private Date updateTime;
}