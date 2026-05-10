package com.shanzhu.book.service.impl;

import com.shanzhu.book.mapper.RiskMaterialMapper;
import com.shanzhu.book.model.RiskMaterial;
import com.shanzhu.book.service.RiskMaterialService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class RiskMaterialServiceImpl implements RiskMaterialService {

    @Resource
    private RiskMaterialMapper riskMaterialMapper;

    @Override
    public RiskMaterial getById(Long fileId) {
        return riskMaterialMapper.selectById(fileId);
    }

    @Override
    public int save(RiskMaterial riskMaterial) {
        riskMaterial.setCreateTime(new Date());
        if (riskMaterial.getParseStatus() == null) {
            riskMaterial.setParseStatus("待解析");
        }
        return riskMaterialMapper.insertSelective(riskMaterial);
    }

    @Override
    public int update(RiskMaterial riskMaterial) {
        return riskMaterialMapper.updateByIdSelective(riskMaterial);
    }

    @Override
    public int delete(Long fileId) {
        return riskMaterialMapper.deleteById(fileId);
    }

    @Override
    public List<RiskMaterial> getByOrderId(Long orderId) {
        return riskMaterialMapper.selectByOrderId(orderId);
    }

    @Override
    public List<RiskMaterial> queryByPage(Map<String, Object> params) {
        return riskMaterialMapper.selectByPage(params);
    }

    @Override
    public int getCount(Map<String, Object> params) {
        return riskMaterialMapper.selectCount(params);
    }
}