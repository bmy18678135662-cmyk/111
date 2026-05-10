package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class RiskRecord implements Serializable {
    private Long recordId;
    private Long orderId;
    private String sceneType;
    private Integer riskScore;
    private String riskLevel;
    private String riskDetail;
    private String reviewStatus;
    private Long reviewerId;
    private String reviewOpinion;
    private Date createTime;
    private Date updateTime;
}