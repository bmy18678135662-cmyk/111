package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class AlertRecord implements Serializable {
    private Long alertId;
    private String alertNo;
    private Long orderId;
    private String alertType;
    private String alertLevel;
    private String triggerCondition;
    private String alertStatus;
    private Long handlerId;
    private String handleOpinion;
    private Date triggerTime;
    private Date handleTime;
    private Date createTime;
    private Date updateTime;
}