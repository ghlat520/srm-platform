package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.enums.ApprovalLevelEnum;
import com.srm.common.enums.RequisitionStatusEnum;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.PurchaseRequisition;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.mapper.PurchaseRequisitionMapper;
import com.srm.domain.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Purchase requisition service implementation.
 */
@Service
@RequiredArgsConstructor
public class PurchaseRequisitionServiceImpl implements PurchaseRequisitionService {

    private final PurchaseRequisitionMapper requisitionMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;

    @Override
    @Transactional
    public PurchaseRequisition create(PurchaseRequisition requisition) {
        if (requisition.getMaterialId() == null) {
            throw new BizException("Material ID is required");
        }
        if (requisition.getQuantity() == null || requisition.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("Quantity must be positive");
        }
        requisition.setStatus(RequisitionStatusEnum.DRAFT.getCode());
        requisitionMapper.insert(requisition);
        return requisition;
    }

    @Override
    public PurchaseRequisition findById(Long id) {
        PurchaseRequisition req = requisitionMapper.selectById(id);
        if (req == null) {
            throw new BizException(404, "Purchase requisition not found: " + id);
        }
        return req;
    }

    @Override
    public Page<PurchaseRequisition> list(int page, int limit, String status, Long deptId) {
        LambdaQueryWrapper<PurchaseRequisition> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(PurchaseRequisition::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(PurchaseRequisition::getDeptId, deptId);
        }
        wrapper.orderByDesc(PurchaseRequisition::getCreatedAt);
        return requisitionMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    @Transactional
    public PurchaseRequisition submit(Long id) {
        PurchaseRequisition req = findById(id);
        PurchaseRequisition updated = req.withStatus(RequisitionStatusEnum.SUBMITTED.getCode());
        requisitionMapper.updateById(updated);
        return requisitionMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseRequisition approve(Long id) {
        PurchaseRequisition req = findById(id);
        PurchaseRequisition updated = req.withStatus(RequisitionStatusEnum.APPROVED.getCode());
        requisitionMapper.updateById(updated);
        return requisitionMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseRequisition cancel(Long id, String reason) {
        PurchaseRequisition req = findById(id);
        PurchaseRequisition updated = req.withStatus(RequisitionStatusEnum.CANCELLED.getCode());
        requisitionMapper.updateById(updated);
        return requisitionMapper.selectById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder convertToOrder(Long requisitionId, Long supplierId) {
        PurchaseRequisition req = findById(requisitionId);
        if (!RequisitionStatusEnum.APPROVED.getCode().equals(req.getStatus())) {
            throw new BizException("Only approved requisitions can be converted to orders");
        }

        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(supplierId);
        po.setTotalAmount(BigDecimal.ZERO);
        po.setStatus("draft");
        po.setApprovalLevel(PurchaseOrder.resolveApprovalLevel(BigDecimal.ZERO));
        po.setExpectedDeliveryDate(req.getExpectedDeliveryDate() != null
                ? req.getExpectedDeliveryDate()
                : LocalDate.now().plusDays(30));
        po.setRemarks("Converted from requisition #" + requisitionId);
        purchaseOrderMapper.insert(po);

        // Mark requisition as converted
        PurchaseRequisition converted = req.withStatus(RequisitionStatusEnum.CONVERTED.getCode());
        converted.setConvertedPoId(po.getId());
        requisitionMapper.updateById(converted);

        return po;
    }
}
