package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.GoodsReceiving;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.PurchaseOrderLine;
import com.srm.domain.mapper.GoodsReceivingMapper;
import com.srm.domain.mapper.PurchaseOrderLineMapper;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.service.GoodsReceivingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Goods receiving service implementation (FR-9).
 */
@Service
@RequiredArgsConstructor
public class GoodsReceivingServiceImpl implements GoodsReceivingService {

    private final GoodsReceivingMapper goodsReceivingMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderLineMapper purchaseOrderLineMapper;

    @Override
    @Transactional
    public GoodsReceiving receive(GoodsReceiving receiving) {
        if (receiving.getReceivedQuantity() == null
                || receiving.getReceivedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("Received quantity must be positive");
        }
        receiving.setStatus("pending_inspection");
        goodsReceivingMapper.insert(receiving);
        return receiving;
    }

    @Override
    public List<GoodsReceiving> findByPurchaseOrderId(Long purchaseOrderId) {
        return goodsReceivingMapper.selectList(
                new LambdaQueryWrapper<GoodsReceiving>()
                        .eq(GoodsReceiving::getPurchaseOrderId, purchaseOrderId)
                        .orderByDesc(GoodsReceiving::getCreatedAt));
    }

    @Override
    @Transactional
    public GoodsReceiving completeReceiving(Long receivingId) {
        GoodsReceiving receiving = goodsReceivingMapper.selectById(receivingId);
        if (receiving == null) {
            throw new BizException(404, "Goods receiving record not found: " + receivingId);
        }

        // Update the purchase order line's received quantity
        if (receiving.getPurchaseOrderLineId() != null) {
            PurchaseOrderLine line = purchaseOrderLineMapper.selectById(receiving.getPurchaseOrderLineId());
            if (line != null) {
                BigDecimal currentReceived = line.getReceivedQuantity() != null
                        ? line.getReceivedQuantity() : BigDecimal.ZERO;
                PurchaseOrderLine updatedLine = new PurchaseOrderLine();
                updatedLine.setId(line.getId());
                updatedLine.setReceivedQuantity(currentReceived.add(receiving.getReceivedQuantity()));
                // Mark line as fully received if quantity matches
                if (updatedLine.getReceivedQuantity().compareTo(line.getQuantity()) >= 0) {
                    updatedLine.setLineStatus("fully_received");
                } else {
                    updatedLine.setLineStatus("partially_received");
                }
                purchaseOrderLineMapper.updateById(updatedLine);
            }
        }

        // Mark receiving record as accepted
        GoodsReceiving updatedReceiving = new GoodsReceiving();
        updatedReceiving.setId(receivingId);
        updatedReceiving.setStatus("accepted");
        goodsReceivingMapper.updateById(updatedReceiving);

        // Check if all lines on the order are fully received → close the order
        autoCloseOrderIfComplete(receiving.getPurchaseOrderId());

        return goodsReceivingMapper.selectById(receivingId);
    }

    private void autoCloseOrderIfComplete(Long purchaseOrderId) {
        if (purchaseOrderId == null) {
            return;
        }
        List<PurchaseOrderLine> lines = purchaseOrderLineMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrderLine>()
                        .eq(PurchaseOrderLine::getPurchaseOrderId, purchaseOrderId));
        if (lines.isEmpty()) {
            return;
        }
        boolean allComplete = lines.stream()
                .allMatch(l -> "fully_received".equals(l.getLineStatus()));
        if (allComplete) {
            PurchaseOrder closedOrder = new PurchaseOrder();
            closedOrder.setId(purchaseOrderId);
            closedOrder.setStatus("closed");
            purchaseOrderMapper.updateById(closedOrder);
        } else {
            // At least one line received — mark order as partially received
            PurchaseOrder order = purchaseOrderMapper.selectById(purchaseOrderId);
            if (order != null && "approved".equals(order.getStatus())) {
                PurchaseOrder partialOrder = new PurchaseOrder();
                partialOrder.setId(purchaseOrderId);
                partialOrder.setStatus("partially_received");
                purchaseOrderMapper.updateById(partialOrder);
            }
        }
    }
}
