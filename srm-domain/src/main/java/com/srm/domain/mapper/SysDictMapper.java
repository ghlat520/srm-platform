package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;

/**
 * Data dictionary data access interface.
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}
