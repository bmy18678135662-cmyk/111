package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class RepaymentPlan implements Serializable {
    private Long planId;
    private Long orderId;
    private Integer period;
    private Date dueDate;
    private BigDecimal principal;
    private BigDecimal interest;
    private BigDecimal totalAmount;
    private String status;
    private Date repayDate;
    private Date createTime;
    private Date updateTime;
}
