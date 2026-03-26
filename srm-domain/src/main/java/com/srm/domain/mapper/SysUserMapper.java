package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * System user data access interface.
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
