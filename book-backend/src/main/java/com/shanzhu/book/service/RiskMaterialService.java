package com.shanzhu.book.service;

import com.shanzhu.book.model.RiskMaterial;
import java.util.List;
import java.util.Map;

public interface RiskMaterialService {
    RiskMaterial getById(Long fileId);
    int save(RiskMaterial riskMaterial);
    int update(RiskMaterial riskMaterial);
    int delete(Long fileId);
    List<RiskMaterial> getByOrderId(Long orderId);
    List<RiskMaterial> queryByPage(Map<String, Object> params);
    int getCount(Map<String, Object> params);
}