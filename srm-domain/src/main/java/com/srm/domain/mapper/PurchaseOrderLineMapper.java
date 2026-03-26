package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.PurchaseOrderLine;
import org.apache.ibatis.annotations.Mapper;

/**
 * Purchase order line item data access interface.
 */
@Mapper
public interface PurchaseOrderLineMapper extends BaseMapper<PurchaseOrderLine> {
}
