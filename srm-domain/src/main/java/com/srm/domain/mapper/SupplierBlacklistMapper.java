package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.SupplierBlacklist;
import org.apache.ibatis.annotations.Mapper;

/**
 * Supplier blacklist data access interface.
 */
@Mapper
public interface SupplierBlacklistMapper extends BaseMapper<SupplierBlacklist> {
}
