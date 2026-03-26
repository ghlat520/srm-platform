package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.SysDict;

import java.util.List;

/**
 * Data dictionary service interface.
 */
public interface SysDictService {

    SysDict create(SysDict dict);

    SysDict update(SysDict dict);

    SysDict findById(Long id);

    void softDelete(Long id);

    Page<SysDict> list(int page, int limit, String dictType);

    /**
     * Returns all active dictionary entries for a given type, ordered by sort.
     */
    List<SysDict> findByType(String dictType);
}
