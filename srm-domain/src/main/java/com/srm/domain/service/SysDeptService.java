package com.srm.domain.service;

import com.srm.domain.entity.SysDept;

import java.util.List;

/**
 * Department service interface.
 */
public interface SysDeptService {

    SysDept create(SysDept dept);

    SysDept update(SysDept dept);

    SysDept findById(Long id);

    void softDelete(Long id);

    /**
     * Returns all departments as a tree structure.
     */
    List<SysDept> tree();
}
