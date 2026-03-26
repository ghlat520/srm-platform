package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.PurchaseRequisition;
import org.apache.ibatis.annotations.Mapper;

/**
 * Purchase requisition data access interface.
 */
@Mapper
public interface PurchaseRequisitionMapper extends BaseMapper<PurchaseRequisition> {
}
