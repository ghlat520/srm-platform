package com.srm.service;

import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.service.PurchaseOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Service layer integration tests for PurchaseOrderService (FR-7, FR-8).
 */
@SpringBootTest(classes = SrmApplication.class)
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class PurchaseOrderServiceIT {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @BeforeEach
    void setUp() {
        purchaseOrderMapper.delete(null);
    }

    @Test
    void create_belowOfficerThreshold_shouldSetOfficerApprovalLevel() {
        PurchaseOrder po = newPo(1L, new BigDecimal("9999.99"));

        PurchaseOrder created = purchaseOrderService.create(po);

        assertThat(created.getStatus()).isEqualTo("draft");
        assertThat(created.getApprovalLevel()).isEqualTo("officer");
    }

    @Test
    void create_betweenOfficerAndManager_shouldSetManagerApprovalLevel() {
        PurchaseOrder po = newPo(1L, new BigDecimal("50000.00"));

        PurchaseOrder created = purchaseOrderService.create(po);

        assertThat(created.getApprovalLevel()).isEqualTo("manager");
    }

    @Test
    void create_aboveDirectorThreshold_shouldSetDirectorApprovalLevel() {
        PurchaseOrder po = newPo(1L, new BigDecimal("100000.00"));

        PurchaseOrder created = purchaseOrderService.create(po);

        assertThat(created.getApprovalLevel()).isEqualTo("director");
    }

    @Test
    void create_exactBoundary_10000_shouldSetManagerApprovalLevel() {
        PurchaseOrder po = newPo(1L, new BigDecimal("10000.00"));

        PurchaseOrder created = purchaseOrderService.create(po);

        assertThat(created.getApprovalLevel()).isEqualTo("manager");
    }

    @Test
    void submit_draftPo_shouldTransitionToPendingApproval() {
        PurchaseOrder po = purchaseOrderService.create(newPo(1L, new BigDecimal("5000")));

        PurchaseOrder submitted = purchaseOrderService.submit(po.getId());

        assertThat(submitted.getStatus()).isEqualTo("pending_approval");
    }

    @Test
    void submit_nonDraftPo_shouldThrowException() {
        PurchaseOrder po = purchaseOrderService.create(newPo(1L, BigDecimal.TEN));
        purchaseOrderService.submit(po.getId()); // now pending_approval

        assertThatThrownBy(() -> purchaseOrderService.submit(po.getId()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void approve_pendingApproval_shouldTransitionToApproved() {
        PurchaseOrder po = purchaseOrderService.create(newPo(1L, new BigDecimal("5000")));
        purchaseOrderService.submit(po.getId());

        PurchaseOrder approved = purchaseOrderService.approve(po.getId(), 100L);

        assertThat(approved.getStatus()).isEqualTo("approved");
        assertThat(approved.getApproverId()).isEqualTo(100L);
    }

    @Test
    void reject_pendingApproval_shouldRevertToDraft() {
        PurchaseOrder po = purchaseOrderService.create(newPo(1L, BigDecimal.valueOf(5000)));
        purchaseOrderService.submit(po.getId());

        // reject() per FSM: pending_approval -> draft
        PurchaseOrder rejected = purchaseOrderService.reject(po.getId(), 200L, "Over budget");

        assertThat(rejected.getStatus()).isEqualTo("draft");
        assertThat(rejected.getRemarks()).isEqualTo("Over budget");
    }

    @Test
    void cancel_draftPo_shouldTransitionToCancelled() {
        PurchaseOrder po = purchaseOrderService.create(newPo(1L, BigDecimal.valueOf(3000)));

        PurchaseOrder cancelled = purchaseOrderService.cancel(po.getId(), "No longer needed");

        assertThat(cancelled.getStatus()).isEqualTo("cancelled");
    }

    @Test
    void findById_nonExistentId_shouldThrowBizException() {
        assertThatThrownBy(() -> purchaseOrderService.findById(999999L))
                .isInstanceOf(BizException.class);
    }

    @Test
    void fullApprovalWorkflow_shouldCompleteSatisfactorily() {
        PurchaseOrder po = purchaseOrderService.create(newPo(1L, new BigDecimal("8000")));
        assertThat(po.getStatus()).isEqualTo("draft");

        PurchaseOrder submitted = purchaseOrderService.submit(po.getId());
        assertThat(submitted.getStatus()).isEqualTo("pending_approval");

        PurchaseOrder approved = purchaseOrderService.approve(submitted.getId(), 50L);
        assertThat(approved.getStatus()).isEqualTo("approved");
    }

    private PurchaseOrder newPo(Long supplierId, BigDecimal amount) {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(supplierId);
        po.setTotalAmount(amount);
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(30));
        po.setDeliveryWarehouse("WH-001");
        return po;
    }
}
