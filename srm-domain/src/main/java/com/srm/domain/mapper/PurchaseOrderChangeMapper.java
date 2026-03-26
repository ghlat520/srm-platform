package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.PurchaseOrderChange;
import org.apache.ibatis.annotations.Mapper;

/**
 * Purchase order change log data access interface.
 */
@Mapper
public interface PurchaseOrderChangeMapper extends BaseMapper<PurchaseOrderChange> {
}
