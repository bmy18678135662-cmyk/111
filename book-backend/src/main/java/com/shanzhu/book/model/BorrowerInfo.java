package com.shanzhu.book.model;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class BorrowerInfo implements Serializable {
    private Long borrowerId;
    private String name;
    private String idCard;
    private String phone;
    private BigDecimal annualIncome;
    private BigDecimal totalDebt;
    private String occupation;
    private Date createTime;
}