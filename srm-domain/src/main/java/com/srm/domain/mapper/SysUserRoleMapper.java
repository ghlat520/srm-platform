package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * User-Role association data access interface.
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
