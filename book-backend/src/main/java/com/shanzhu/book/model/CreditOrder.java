package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class CreditOrder implements Serializable {
    private Long orderId;
    private String orderNo;
    private Long borrowerId;
    private String borrowerName;
    private BigDecimal loanAmount;
    private Integer loanTerm;
    private BigDecimal interestRate;
    private String orderStatus;
    private Integer riskScore;
    private String riskLevel;
    private String stage;
    private Long userId;
    private Date applyTime;
    private Date approveTime;
    private Long approveUserId;
    private Date disburseTime;
    private Date settleTime;
    private BigDecimal totalRepaid;
    private String guaranteeType;
    private String remark;
    private Integer deleted;
    private Date createTime;
    private Date updateTime;
}