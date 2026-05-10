package com.shanzhu.book.mapper;

import com.shanzhu.book.model.RiskMaterial;
import java.util.List;
import java.util.Map;

public interface RiskMaterialMapper {
    RiskMaterial selectById(Long fileId);
    int insert(RiskMaterial riskMaterial);
    int insertSelective(RiskMaterial riskMaterial);
    int updateById(RiskMaterial riskMaterial);
    int updateByIdSelective(RiskMaterial riskMaterial);
    int deleteById(Long fileId);
    List<RiskMaterial> selectByOrderId(Long orderId);
    List<RiskMaterial> selectByPage(Map<String, Object> params);
    int selectCount(Map<String, Object> params);
}