package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.Asn;
import org.apache.ibatis.annotations.Mapper;

/**
 * ASN (Advance Ship Notice) data access interface.
 */
@Mapper
public interface AsnMapper extends BaseMapper<Asn> {
}
