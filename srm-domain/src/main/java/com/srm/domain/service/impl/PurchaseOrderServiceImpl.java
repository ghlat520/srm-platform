package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.enums.ApprovalLevelEnum;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.Notification;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.mapper.NotificationMapper;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Purchase order service implementation (FR-7, FR-8).
 */
@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderMapper purchaseOrderMapper;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public PurchaseOrder create(PurchaseOrder po) {
        if (po.getSupplierId() == null) {
            throw new BizException("Supplier ID is required");
        }
        if (po.getTotalAmount() == null) {
            throw new BizException("Total amount is required");
        }
        po.setStatus("draft");
        po.setApprovalLevel(PurchaseOrder.resolveApprovalLevel(po.getTotalAmount()));
        purchaseOrderMapper.insert(po);
        return po;
    }

    @Override
    @Transactional
    public PurchaseOrder update(PurchaseOrder po) {
        PurchaseOrder existing = findById(po.getId());
        if (!"draft".equals(existing.getStatus())) {
            throw new BizException("Only DRAFT orders can be edited");
        }
        if (po.getTotalAmount() != null) {
            po.setApprovalLevel(PurchaseOrder.resolveApprovalLevel(po.getTotalAmount()));
        }
        purchaseOrderMapper.updateById(po);
        return purchaseOrderMapper.selectById(po.getId());
    }

    @Override
    public PurchaseOrder findById(Long id) {
        PurchaseOrder po = purchaseOrderMapper.selectById(id);
        if (po == null) {
            throw new BizException(404, "Purchase order not found: " + id);
        }
        return po;
    }

    @Override
    public Page<PurchaseOrder> list(int page, int limit, String status, Long supplierId, String keyword) {
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(PurchaseOrder::getPoNumber, keyword);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(PurchaseOrder::getStatus, status);
        }
        if (supplierId != null) {
            wrapper.eq(PurchaseOrder::getSupplierId, supplierId);
        }
        wrapper.orderByDesc(PurchaseOrder::getCreatedAt);
        return purchaseOrderMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    @Transactional
    public PurchaseOrder submit(Long id) {
        PurchaseOrder po = findById(id);
        PurchaseOrder updated = po.withStatus("pending_approval");
        purchaseOrderMapper.updateById(updated);
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder approve(Long id, Long approverId) {
        PurchaseOrder po = findById(id);
        PurchaseOrder updated = po.withStatus("approved");
        updated.setApproverId(approverId);
        purchaseOrderMapper.updateById(updated);
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder reject(Long id, Long approverId, String reason) {
        PurchaseOrder po = findById(id);
        PurchaseOrder updated = po.withStatus("draft");
        updated.setApproverId(approverId);
        updated.setRemarks(reason);
        purchaseOrderMapper.updateById(updated);
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder cancel(Long id, String reason) {
        PurchaseOrder po = findById(id);
        PurchaseOrder updated = po.withStatus("cancelled");
        updated.setRemarks(reason);
        purchaseOrderMapper.updateById(updated);
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder submitForApproval(Long id) {
        PurchaseOrder po = findById(id);
        ApprovalLevelEnum level = ApprovalLevelEnum.resolve(po.getTotalAmount());
        if (level == ApprovalLevelEnum.NO_APPROVAL) {
            // Auto-approve orders below threshold
            PurchaseOrder updated = po.withStatus("approved");
            updated.setApprovalLevel(level.getCode());
            purchaseOrderMapper.updateById(updated);
            return purchaseOrderMapper.selectById(id);
        }
        PurchaseOrder updated = po.withStatus("pending_approval");
        updated.setApprovalLevel(level.getCode());

        // Create approval notification
        Notification notification = new Notification();
        notification.setRecipientId(0L); // broadcast to approvers
        notification.setTitle("PO Approval Required: " + po.getPoNumber());
        notification.setContent("Purchase order " + po.getPoNumber() + " (amount: " + po.getTotalAmount() + ") requires " + level.getCode() + " approval");
        notification.setType("approval");
        notification.setRefType("PurchaseOrder");
        notification.setRefId(id);
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        purchaseOrderMapper.updateById(updated);
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder confirmBySupplier(Long id, boolean confirmed, String feedback) {
        PurchaseOrder po = findById(id);
        if (!"approved".equals(po.getStatus())) {
            throw new BizException("Only approved orders can be confirmed by supplier");
        }
        if (!confirmed) {
            PurchaseOrder updated = po.withStatus("cancelled");
            updated.setRemarks("Supplier declined: " + feedback);
            purchaseOrderMapper.updateById(updated);
            return purchaseOrderMapper.selectById(id);
        }
        // Confirmed — keep status as approved, append supplier feedback to remarks
        PurchaseOrder updated = new PurchaseOrder();
        updated.setId(id);
        updated.setRemarks("Supplier confirmed. " + (feedback != null ? feedback : ""));
        purchaseOrderMapper.updateById(updated);
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    public List<PurchaseOrder> findOverdueOrders() {
        return purchaseOrderMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrder>()
                        .in(PurchaseOrder::getStatus, "approved", "partially_received")
                        .lt(PurchaseOrder::getExpectedDeliveryDate, LocalDate.now())
                        .orderByAsc(PurchaseOrder::getExpectedDeliveryDate));
    }
}
