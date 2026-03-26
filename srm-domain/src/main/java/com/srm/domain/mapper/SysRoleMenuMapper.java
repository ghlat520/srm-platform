package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * Role-Menu association data access interface.
 */
@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
}
