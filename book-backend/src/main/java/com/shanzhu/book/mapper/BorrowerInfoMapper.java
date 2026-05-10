package com.shanzhu.book.mapper;

import com.shanzhu.book.model.BorrowerInfo;
import java.util.List;
import java.util.Map;

public interface BorrowerInfoMapper {
    BorrowerInfo selectById(Long borrowerId);
    BorrowerInfo selectByIdCard(String idCard);
    int insert(BorrowerInfo borrowerInfo);
    int insertSelective(BorrowerInfo borrowerInfo);
    int updateById(BorrowerInfo borrowerInfo);
    int updateByIdSelective(BorrowerInfo borrowerInfo);
    int deleteById(Long borrowerId);
    List<BorrowerInfo> selectByPage(Map<String, Object> params);
    int selectCount(Map<String, Object> params);
}