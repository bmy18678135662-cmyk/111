package com.shanzhu.book.service;

import com.shanzhu.book.model.BorrowerInfo;
import java.util.List;
import java.util.Map;

public interface BorrowerInfoService {
    BorrowerInfo getById(Long borrowerId);
    BorrowerInfo getByIdCard(String idCard);
    int save(BorrowerInfo borrowerInfo);
    int update(BorrowerInfo borrowerInfo);
    int delete(Long borrowerId);
    List<BorrowerInfo> queryByPage(Map<String, Object> params);
    int getCount(Map<String, Object> params);
    Long saveOrUpdate(BorrowerInfo borrowerInfo);
}