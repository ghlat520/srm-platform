package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.SysDict;
import com.srm.domain.mapper.SysDictMapper;
import com.srm.domain.service.SysDictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Data dictionary service implementation.
 */
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {

    private final SysDictMapper sysDictMapper;

    @Override
    @Transactional
    public SysDict create(SysDict dict) {
        if (!StringUtils.hasText(dict.getDictType())) {
            throw new BizException("Dictionary type is required");
        }
        if (!StringUtils.hasText(dict.getDictLabel())) {
            throw new BizException("Dictionary label is required");
        }
        if (!StringUtils.hasText(dict.getDictValue())) {
            throw new BizException("Dictionary value is required");
        }
        dict.setStatus(0);
        sysDictMapper.insert(dict);
        return dict;
    }

    @Override
    @Transactional
    public SysDict update(SysDict dict) {
        findById(dict.getId());
        sysDictMapper.updateById(dict);
        return findById(dict.getId());
    }

    @Override
    public SysDict findById(Long id) {
        SysDict dict = sysDictMapper.selectById(id);
        if (dict == null) {
            throw new BizException(404, "Dictionary entry not found: " + id);
        }
        return dict;
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        findById(id);
        sysDictMapper.deleteById(id);
    }

    @Override
    public Page<SysDict> list(int page, int limit, String dictType) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dictType)) {
            wrapper.eq(SysDict::getDictType, dictType);
        }
        wrapper.orderByAsc(SysDict::getDictType).orderByAsc(SysDict::getSort);
        return sysDictMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    public List<SysDict> findByType(String dictType) {
        if (!StringUtils.hasText(dictType)) {
            throw new BizException("Dictionary type is required");
        }
        return sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getDictType, dictType)
                        .eq(SysDict::getStatus, 0)
                        .orderByAsc(SysDict::getSort));
    }
}
