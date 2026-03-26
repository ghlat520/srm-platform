package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.AsnLine;
import org.apache.ibatis.annotations.Mapper;

/**
 * ASN line item data access interface.
 */
@Mapper
public interface AsnLineMapper extends BaseMapper<AsnLine> {
}
