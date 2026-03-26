package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.PurchaseOrder;

import java.util.List;

/**
 * Purchase order service interface (FR-7, FR-8).
 */
public interface PurchaseOrderService {

    PurchaseOrder create(PurchaseOrder po);

    PurchaseOrder update(PurchaseOrder po);

    PurchaseOrder findById(Long id);

    Page<PurchaseOrder> list(int page, int limit, String status, Long supplierId, String keyword);

    PurchaseOrder submit(Long id);

    PurchaseOrder approve(Long id, Long approverId);

    PurchaseOrder reject(Long id, Long approverId, String reason);

    PurchaseOrder cancel(Long id, String reason);

    /**
     * Submits a PO for approval, auto-determining the approval level by total amount.
     * Amount less than 10,000 → no_approval (auto-approved);
     * 10,000–100,000 → dept_approval; over 100,000 → gm_approval.
     */
    PurchaseOrder submitForApproval(Long id);

    /**
     * Supplier confirms or declines the purchase order.
     */
    PurchaseOrder confirmBySupplier(Long id, boolean confirmed, String feedback);

    /**
     * Returns all orders whose expected delivery date has passed and that
     * are not yet fully received or closed.
     */
    List<PurchaseOrder> findOverdueOrders();
}
