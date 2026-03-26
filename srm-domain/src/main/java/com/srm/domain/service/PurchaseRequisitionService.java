package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.PurchaseRequisition;

/**
 * Purchase requisition service interface.
 */
public interface PurchaseRequisitionService {

    PurchaseRequisition create(PurchaseRequisition requisition);

    PurchaseRequisition findById(Long id);

    Page<PurchaseRequisition> list(int page, int limit, String status, Long deptId);

    /** Submits a draft requisition for approval. */
    PurchaseRequisition submit(Long id);

    /** Approves a submitted requisition. */
    PurchaseRequisition approve(Long id);

    /** Cancels a requisition that has not yet been converted to a PO. */
    PurchaseRequisition cancel(Long id, String reason);

    /**
     * Converts an approved requisition into a purchase order.
     * Sets the requisition status to CONVERTED and links the new PO id.
     */
    PurchaseOrder convertToOrder(Long requisitionId, Long supplierId);
}
