package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;

/**
 * Supplier data access interface.
 */
@Mapper
public interface SupplierMapper extends BaseMapper<Supplier> {
}
