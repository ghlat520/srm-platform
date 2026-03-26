package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.ReturnOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * Return order data access interface.
 */
@Mapper
public interface ReturnOrderMapper extends BaseMapper<ReturnOrder> {
}
