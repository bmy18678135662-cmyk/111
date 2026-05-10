package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.BorrowerInfoMapper;
import com.shanzhu.book.model.BorrowerInfo;
import com.shanzhu.book.service.BorrowerInfoService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class BorrowerInfoServiceImpl implements BorrowerInfoService {

    @Resource
    private BorrowerInfoMapper borrowerInfoMapper;

    @Override
    public BorrowerInfo getById(Long borrowerId) {
        return borrowerInfoMapper.selectById(borrowerId);
    }

    @Override
    public BorrowerInfo getByIdCard(String idCard) {
        return borrowerInfoMapper.selectByIdCard(idCard);
    }

    @Override
    public int save(BorrowerInfo borrowerInfo) {
        borrowerInfo.setCreateTime(new Date());
        return borrowerInfoMapper.insertSelective(borrowerInfo);
    }

    @Override
    public int update(BorrowerInfo borrowerInfo) {
        return borrowerInfoMapper.updateByIdSelective(borrowerInfo);
    }

    @Override
    public int delete(Long borrowerId) {
        return borrowerInfoMapper.deleteById(borrowerId);
    }

    @Override
    public List<BorrowerInfo> queryByPage(Map<String, Object> params) {
        return borrowerInfoMapper.selectByPage(params);
    }

    @Override
    public int getCount(Map<String, Object> params) {
        return borrowerInfoMapper.selectCount(params);
    }

    @Override
    public Long saveOrUpdate(BorrowerInfo borrowerInfo) {
        if (borrowerInfo.getBorrowerId() != null) {
            borrowerInfoMapper.updateByIdSelective(borrowerInfo);
            return borrowerInfo.getBorrowerId();
        }
        BorrowerInfo existing = borrowerInfoMapper.selectByIdCard(borrowerInfo.getIdCard());
        if (existing != null) {
            return existing.getBorrowerId();
        }
        borrowerInfo.setCreateTime(new Date());
        borrowerInfoMapper.insertSelective(borrowerInfo);
        return borrowerInfo.getBorrowerId();
    }
}