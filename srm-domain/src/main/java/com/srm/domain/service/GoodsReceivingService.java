package com.srm.domain.service;

import com.srm.domain.entity.GoodsReceiving;

import java.util.List;

/**
 * Goods receiving service interface (FR-9).
 */
public interface GoodsReceivingService {

    GoodsReceiving receive(GoodsReceiving receiving);

    List<GoodsReceiving> findByPurchaseOrderId(Long purchaseOrderId);

    /**
     * Completes a receiving record: updates the order line's received quantity,
     * and closes the order if all lines are fully received.
     */
    GoodsReceiving completeReceiving(Long receivingId);
}
