package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.ReturnOrder;
import com.srm.domain.mapper.ReturnOrderMapper;
import com.srm.domain.service.ReturnOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * Return order service implementation.
 */
@Service
@RequiredArgsConstructor
public class ReturnOrderServiceImpl implements ReturnOrderService {

    private final ReturnOrderMapper returnOrderMapper;

    @Override
    @Transactional
    public ReturnOrder create(ReturnOrder returnOrder) {
        if (returnOrder.getSupplierId() == null) {
            throw new BizException("Supplier ID is required");
        }
        if (returnOrder.getInspectionId() == null) {
            throw new BizException("Inspection ID is required");
        }
        if (returnOrder.getQty() == null || returnOrder.getQty().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("Return quantity must be positive");
        }
        if (!StringUtils.hasText(returnOrder.getReason())) {
            throw new BizException("Return reason is required");
        }
        returnOrder.setStatus("pending");
        returnOrderMapper.insert(returnOrder);
        return returnOrder;
    }

    @Override
    public ReturnOrder findById(Long id) {
        ReturnOrder returnOrder = returnOrderMapper.selectById(id);
        if (returnOrder == null) {
            throw new BizException(404, "Return order not found: " + id);
        }
        return returnOrder;
    }

    @Override
    public Page<ReturnOrder> list(int page, int limit, String status, Long supplierId) {
        LambdaQueryWrapper<ReturnOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(ReturnOrder::getStatus, status);
        }
        if (supplierId != null) {
            wrapper.eq(ReturnOrder::getSupplierId, supplierId);
        }
        wrapper.orderByDesc(ReturnOrder::getCreatedAt);
        return returnOrderMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    @Transactional
    public ReturnOrder approve(Long id) {
        ReturnOrder returnOrder = findById(id);
        assertStatus(returnOrder, "pending");
        ReturnOrder updated = new ReturnOrder();
        updated.setId(id);
        updated.setStatus("approved");
        returnOrderMapper.updateById(updated);
        return returnOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public ReturnOrder reject(Long id, String reason) {
        ReturnOrder returnOrder = findById(id);
        assertStatus(returnOrder, "pending");
        ReturnOrder updated = new ReturnOrder();
        updated.setId(id);
        updated.setStatus("rejected");
        updated.setReason(returnOrder.getReason() + " | Rejection: " + reason);
        returnOrderMapper.updateById(updated);
        return returnOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public ReturnOrder markShipped(Long id) {
        ReturnOrder returnOrder = findById(id);
        assertStatus(returnOrder, "approved");
        ReturnOrder updated = new ReturnOrder();
        updated.setId(id);
        updated.setStatus("shipped");
        returnOrderMapper.updateById(updated);
        return returnOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public ReturnOrder complete(Long id) {
        ReturnOrder returnOrder = findById(id);
        assertStatus(returnOrder, "shipped");
        ReturnOrder updated = new ReturnOrder();
        updated.setId(id);
        updated.setStatus("completed");
        returnOrderMapper.updateById(updated);
        return returnOrderMapper.selectById(id);
    }

    private void assertStatus(ReturnOrder returnOrder, String expectedStatus) {
        if (!expectedStatus.equals(returnOrder.getStatus())) {
            throw new BizException(String.format(
                    "Return order status must be '%s' but is '%s'",
                    expectedStatus, returnOrder.getStatus()));
        }
    }
}
