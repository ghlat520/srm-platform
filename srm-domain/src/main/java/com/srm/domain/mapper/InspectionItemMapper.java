package com.srm.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.srm.domain.entity.InspectionItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * Inspection item data access interface.
 */
@Mapper
public interface InspectionItemMapper extends BaseMapper<InspectionItem> {
}
