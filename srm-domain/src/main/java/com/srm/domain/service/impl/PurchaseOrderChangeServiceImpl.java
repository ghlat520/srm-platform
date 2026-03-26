package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.domain.entity.PurchaseOrderChange;
import com.srm.domain.mapper.PurchaseOrderChangeMapper;
import com.srm.domain.service.PurchaseOrderChangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Purchase order change log service implementation.
 */
@Service
@RequiredArgsConstructor
public class PurchaseOrderChangeServiceImpl implements PurchaseOrderChangeService {

    private final PurchaseOrderChangeMapper changeMapper;

    @Override
    @Transactional
    public PurchaseOrderChange record(Long orderId, String changeType,
                                      String beforeValue, String afterValue,
                                      String reason, String operator) {
        PurchaseOrderChange change = new PurchaseOrderChange();
        change.setOrderId(orderId);
        change.setChangeType(changeType);
        change.setBeforeValue(beforeValue);
        change.setAfterValue(afterValue);
        change.setReason(reason);
        change.setOperator(operator);
        changeMapper.insert(change);
        return change;
    }

    @Override
    public List<PurchaseOrderChange> findByOrderId(Long orderId) {
        return changeMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrderChange>()
                        .eq(PurchaseOrderChange::getOrderId, orderId)
                        .orderByAsc(PurchaseOrderChange::getCreatedAt));
    }
}
