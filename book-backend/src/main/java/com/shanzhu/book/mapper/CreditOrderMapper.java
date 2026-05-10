package com.shanzhu.book.mapper;

import com.shanzhu.book.model.CreditOrder;

import java.util.List;
import java.util.Map;

public interface CreditOrderMapper {
    List<CreditOrder> selectByPage(Map<String, Object> params);
    int selectCount(Map<String, Object> params);
    CreditOrder selectById(Long orderId);
    int insert(CreditOrder order);
    int insertSelective(CreditOrder order);
    int updateById(CreditOrder order);
    int updateByIdSelective(CreditOrder order);
    int deleteById(Long orderId);
}