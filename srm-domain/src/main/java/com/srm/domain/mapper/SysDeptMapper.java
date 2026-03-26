package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;

/**
 * Department data access interface.
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {
}
