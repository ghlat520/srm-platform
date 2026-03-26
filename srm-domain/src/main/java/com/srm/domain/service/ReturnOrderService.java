package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.ReturnOrder;

/**
 * Return order service interface.
 */
public interface ReturnOrderService {

    /** Creates a return order from a failed quality inspection. */
    ReturnOrder create(ReturnOrder returnOrder);

    ReturnOrder findById(Long id);

    Page<ReturnOrder> list(int page, int limit, String status, Long supplierId);

    /** Approves the return, allowing the goods to be shipped back. */
    ReturnOrder approve(Long id);

    /** Rejects the return request. */
    ReturnOrder reject(Long id, String reason);

    /** Marks the return goods as shipped back to the supplier. */
    ReturnOrder markShipped(Long id);

    /** Marks the return as completed when the supplier confirms receipt. */
    ReturnOrder complete(Long id);
}
