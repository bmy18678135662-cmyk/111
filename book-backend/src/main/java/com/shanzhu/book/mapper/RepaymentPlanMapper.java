package com.shanzhu.book.mapper;

import com.shanzhu.book.model.RepaymentPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RepaymentPlanMapper {
    
    int insert(RepaymentPlan plan);
    
    int insertBatch(List<RepaymentPlan> plans);
    
    int updateByIdSelective(RepaymentPlan plan);
    
    RepaymentPlan selectById(Long planId);
    
    List<RepaymentPlan> selectByOrderId(Long orderId);
    
    int deleteByOrderId(Long orderId);
}
