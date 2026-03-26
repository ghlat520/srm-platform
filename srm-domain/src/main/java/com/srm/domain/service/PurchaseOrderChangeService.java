package com.srm.domain.service;

import com.srm.domain.entity.PurchaseOrderChange;

import java.util.List;

/**
 * Purchase order change log service interface.
 */
public interface PurchaseOrderChangeService {

    /** Records a single field-level change event. */
    PurchaseOrderChange record(Long orderId, String changeType,
                               String beforeValue, String afterValue,
                               String reason, String operator);

    /** Returns all change records for a given order, ordered chronologically. */
    List<PurchaseOrderChange> findByOrderId(Long orderId);
}
