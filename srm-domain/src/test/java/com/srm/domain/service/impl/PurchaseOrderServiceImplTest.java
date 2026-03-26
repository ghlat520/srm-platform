package com.srm.domain.service.impl;

import com.srm.common.exception.BizException;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.mapper.PurchaseOrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PurchaseOrderServiceImpl (FR-7, FR-8).
 */
@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceImplTest {

    @Mock
    private PurchaseOrderMapper purchaseOrderMapper;

    @InjectMocks
    private PurchaseOrderServiceImpl purchaseOrderService;

    private PurchaseOrder buildDraftPo() {
        PurchaseOrder po = new PurchaseOrder();
        po.setId(1L);
        po.setSupplierId(10L);
        po.setTotalAmount(new BigDecimal("5000"));
        po.setStatus("draft");
        po.setApprovalLevel("officer");
        return po;
    }

    private PurchaseOrder buildPendingPo() {
        PurchaseOrder po = buildDraftPo();
        po.setStatus("pending_approval");
        return po;
    }

    @Test
    void create_validPo_setsDraftStatusAndOfficerApprovalLevel() {
        PurchaseOrder input = new PurchaseOrder();
        input.setSupplierId(10L);
        input.setTotalAmount(new BigDecimal("5000"));
        when(purchaseOrderMapper.insert(any())).thenReturn(1);

        PurchaseOrder result = purchaseOrderService.create(input);

        assertEquals("draft", result.getStatus());
        assertEquals("officer", result.getApprovalLevel());
        verify(purchaseOrderMapper).insert(input);
    }

    @Test
    void create_amountBetween10kAnd100k_requiresManagerApproval() {
        PurchaseOrder input = new PurchaseOrder();
        input.setSupplierId(10L);
        input.setTotalAmount(new BigDecimal("50000"));
        when(purchaseOrderMapper.insert(any())).thenReturn(1);

        PurchaseOrder result = purchaseOrderService.create(input);

        assertEquals("manager", result.getApprovalLevel());
    }

    @Test
    void create_amountAbove100k_requiresDirectorApproval() {
        PurchaseOrder input = new PurchaseOrder();
        input.setSupplierId(10L);
        input.setTotalAmount(new BigDecimal("200000"));
        when(purchaseOrderMapper.insert(any())).thenReturn(1);

        PurchaseOrder result = purchaseOrderService.create(input);

        assertEquals("director", result.getApprovalLevel());
    }

    @Test
    void create_missingSupplierId_throwsBizException() {
        PurchaseOrder input = new PurchaseOrder();
        input.setTotalAmount(new BigDecimal("5000"));

        assertThrows(BizException.class, () -> purchaseOrderService.create(input));
        verifyNoInteractions(purchaseOrderMapper);
    }

    @Test
    void create_missingTotalAmount_throwsBizException() {
        PurchaseOrder input = new PurchaseOrder();
        input.setSupplierId(10L);

        assertThrows(BizException.class, () -> purchaseOrderService.create(input));
        verifyNoInteractions(purchaseOrderMapper);
    }

    @Test
    void update_draftOrder_allowsEdit() {
        PurchaseOrder existing = buildDraftPo();
        PurchaseOrder incoming = new PurchaseOrder();
        incoming.setId(1L);
        incoming.setTotalAmount(new BigDecimal("8000"));

        when(purchaseOrderMapper.selectById(1L))
                .thenReturn(existing)
                .thenReturn(incoming);
        when(purchaseOrderMapper.updateById(any())).thenReturn(1);

        assertDoesNotThrow(() -> purchaseOrderService.update(incoming));
        verify(purchaseOrderMapper).updateById(any());
    }

    @Test
    void update_nonDraftOrder_throwsBizException() {
        PurchaseOrder existing = buildDraftPo();
        existing.setStatus("approved");
        when(purchaseOrderMapper.selectById(1L)).thenReturn(existing);

        PurchaseOrder incoming = new PurchaseOrder();
        incoming.setId(1L);

        BizException ex = assertThrows(BizException.class, () -> purchaseOrderService.update(incoming));
        assertTrue(ex.getMessage().contains("DRAFT"));
    }

    @Test
    void update_recalculatesApprovalLevelWhenAmountChanges() {
        PurchaseOrder existing = buildDraftPo(); // officer level
        PurchaseOrder incoming = new PurchaseOrder();
        incoming.setId(1L);
        incoming.setTotalAmount(new BigDecimal("150000")); // should become director

        when(purchaseOrderMapper.selectById(1L))
                .thenReturn(existing)
                .thenReturn(incoming);
        when(purchaseOrderMapper.updateById(any())).thenReturn(1);

        purchaseOrderService.update(incoming);

        verify(purchaseOrderMapper).updateById(argThat(p -> "director".equals(p.getApprovalLevel())));
    }

    @Test
    void submit_draftPo_setsPendingApproval() {
        PurchaseOrder po = buildDraftPo();
        when(purchaseOrderMapper.selectById(1L))
                .thenReturn(po)
                .thenReturn(po);
        when(purchaseOrderMapper.updateById(any())).thenReturn(1);

        purchaseOrderService.submit(1L);

        verify(purchaseOrderMapper).updateById(argThat(p -> "pending_approval".equals(p.getStatus())));
    }

    @Test
    void approve_pendingPo_setsApprovedStatusWithApproverId() {
        PurchaseOrder po = buildPendingPo();
        when(purchaseOrderMapper.selectById(1L))
                .thenReturn(po)
                .thenReturn(po);
        when(purchaseOrderMapper.updateById(any())).thenReturn(1);

        purchaseOrderService.approve(1L, 99L);

        verify(purchaseOrderMapper).updateById(argThat(p ->
                "approved".equals(p.getStatus()) && Long.valueOf(99L).equals(p.getApproverId())));
    }

    @Test
    void reject_pendingPo_returnsToDraftWithReason() {
        PurchaseOrder po = buildPendingPo();
        when(purchaseOrderMapper.selectById(1L))
                .thenReturn(po)
                .thenReturn(po);
        when(purchaseOrderMapper.updateById(any())).thenReturn(1);

        purchaseOrderService.reject(1L, 99L, "insufficient budget");

        verify(purchaseOrderMapper).updateById(argThat(p ->
                "draft".equals(p.getStatus()) && "insufficient budget".equals(p.getRemarks())));
    }

    @Test
    void cancel_draftPo_setsCancelledWithReason() {
        PurchaseOrder po = buildDraftPo();
        when(purchaseOrderMapper.selectById(1L))
                .thenReturn(po)
                .thenReturn(po);
        when(purchaseOrderMapper.updateById(any())).thenReturn(1);

        purchaseOrderService.cancel(1L, "no longer needed");

        verify(purchaseOrderMapper).updateById(argThat(p ->
                "cancelled".equals(p.getStatus()) && "no longer needed".equals(p.getRemarks())));
    }

    @Test
    void findById_notFound_throwsBizException404() {
        when(purchaseOrderMapper.selectById(999L)).thenReturn(null);

        BizException ex = assertThrows(BizException.class, () -> purchaseOrderService.findById(999L));
        assertEquals(404, ex.getCode());
        assertTrue(ex.getMessage().contains("999"));
    }
}
