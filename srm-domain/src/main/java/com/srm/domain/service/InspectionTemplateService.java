package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.InspectionItem;
import com.srm.domain.entity.InspectionTemplate;

import java.util.List;

/**
 * Inspection template service interface.
 */
public interface InspectionTemplateService {

    InspectionTemplate create(InspectionTemplate template, List<InspectionItem> items);

    InspectionTemplate findById(Long id);

    Page<InspectionTemplate> list(int page, int limit, String status);

    List<InspectionItem> findItems(Long templateId);

    /**
     * Finds the active template that matches the given material category.
     * Returns null if no matching template exists.
     */
    InspectionTemplate matchByMaterialCategory(Long materialCategoryId);

    void activate(Long id);

    void deprecate(Long id);
}
