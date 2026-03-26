package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.InspectionItem;
import com.srm.domain.entity.InspectionTemplate;
import com.srm.domain.mapper.InspectionItemMapper;
import com.srm.domain.mapper.InspectionTemplateMapper;
import com.srm.domain.service.InspectionTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Inspection template service implementation.
 */
@Service
@RequiredArgsConstructor
public class InspectionTemplateServiceImpl implements InspectionTemplateService {

    private final InspectionTemplateMapper templateMapper;
    private final InspectionItemMapper itemMapper;

    @Override
    @Transactional
    public InspectionTemplate create(InspectionTemplate template, List<InspectionItem> items) {
        if (!StringUtils.hasText(template.getTemplateName())) {
            throw new BizException("Template name is required");
        }
        template.setStatus("draft");
        templateMapper.insert(template);

        if (items != null) {
            for (InspectionItem item : items) {
                item.setTemplateId(template.getId());
                itemMapper.insert(item);
            }
        }
        return template;
    }

    @Override
    public InspectionTemplate findById(Long id) {
        InspectionTemplate template = templateMapper.selectById(id);
        if (template == null) {
            throw new BizException(404, "Inspection template not found: " + id);
        }
        return template;
    }

    @Override
    public Page<InspectionTemplate> list(int page, int limit, String status) {
        LambdaQueryWrapper<InspectionTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(InspectionTemplate::getStatus, status);
        }
        wrapper.orderByDesc(InspectionTemplate::getCreatedAt);
        return templateMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    public List<InspectionItem> findItems(Long templateId) {
        return itemMapper.selectList(
                new LambdaQueryWrapper<InspectionItem>()
                        .eq(InspectionItem::getTemplateId, templateId)
                        .orderByAsc(InspectionItem::getId));
    }

    @Override
    public InspectionTemplate matchByMaterialCategory(Long materialCategoryId) {
        return templateMapper.selectOne(
                new LambdaQueryWrapper<InspectionTemplate>()
                        .eq(InspectionTemplate::getMaterialCategoryId, materialCategoryId)
                        .eq(InspectionTemplate::getStatus, "active")
                        .orderByDesc(InspectionTemplate::getTemplateVersion)
                        .last("LIMIT 1"));
    }

    @Override
    @Transactional
    public void activate(Long id) {
        InspectionTemplate template = findById(id);
        if ("active".equals(template.getStatus())) {
            return;
        }
        InspectionTemplate updated = new InspectionTemplate();
        updated.setId(id);
        updated.setStatus("active");
        templateMapper.updateById(updated);
    }

    @Override
    @Transactional
    public void deprecate(Long id) {
        InspectionTemplate template = findById(id);
        InspectionTemplate updated = new InspectionTemplate();
        updated.setId(id);
        updated.setStatus("deprecated");
        templateMapper.updateById(updated);
    }
}
