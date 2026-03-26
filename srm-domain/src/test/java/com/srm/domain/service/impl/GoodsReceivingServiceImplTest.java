package com.srm.domain.service.impl;

import com.srm.common.exception.BizException;
import com.srm.domain.entity.GoodsReceiving;
import com.srm.domain.mapper.GoodsReceivingMapper;
import com.srm.domain.mapper.PurchaseOrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GoodsReceivingServiceImpl (FR-9).
 */
@ExtendWith(MockitoExtension.class)
class GoodsReceivingServiceImplTest {

    @Mock
    private GoodsReceivingMapper goodsReceivingMapper;

    @Mock
    private PurchaseOrderMapper purchaseOrderMapper;

    @InjectMocks
    private GoodsReceivingServiceImpl goodsReceivingService;

    @Test
    void receive_validQuantity_setsPendingInspectionStatus() {
        GoodsReceiving gr = new GoodsReceiving();
        gr.setPurchaseOrderId(1L);
        gr.setReceivedQuantity(new BigDecimal("10"));
        when(goodsReceivingMapper.insert(any())).thenReturn(1);

        GoodsReceiving result = goodsReceivingService.receive(gr);

        assertEquals("pending_inspection", result.getStatus());
        verify(goodsReceivingMapper).insert(gr);
    }

    @Test
    void receive_nullQuantity_throwsBizException() {
        GoodsReceiving gr = new GoodsReceiving();
        gr.setPurchaseOrderId(1L);
        gr.setReceivedQuantity(null);

        assertThrows(BizException.class, () -> goodsReceivingService.receive(gr));
        verifyNoInteractions(goodsReceivingMapper);
    }

    @Test
    void receive_zeroQuantity_throwsBizExceptionWithPositiveMessage() {
        GoodsReceiving gr = new GoodsReceiving();
        gr.setPurchaseOrderId(1L);
        gr.setReceivedQuantity(BigDecimal.ZERO);

        BizException ex = assertThrows(BizException.class, () -> goodsReceivingService.receive(gr));
        assertTrue(ex.getMessage().contains("positive"));
    }

    @Test
    void receive_negativeQuantity_throwsBizException() {
        GoodsReceiving gr = new GoodsReceiving();
        gr.setPurchaseOrderId(1L);
        gr.setReceivedQuantity(new BigDecimal("-5"));

        assertThrows(BizException.class, () -> goodsReceivingService.receive(gr));
        verifyNoInteractions(goodsReceivingMapper);
    }

    @Test
    void receive_fractionalQuantity_succeeds() {
        GoodsReceiving gr = new GoodsReceiving();
        gr.setPurchaseOrderId(1L);
        gr.setReceivedQuantity(new BigDecimal("0.5"));
        when(goodsReceivingMapper.insert(any())).thenReturn(1);

        GoodsReceiving result = goodsReceivingService.receive(gr);

        assertEquals("pending_inspection", result.getStatus());
    }

    @Test
    void findByPurchaseOrderId_delegatesToMapper() {
        GoodsReceiving gr = new GoodsReceiving();
        gr.setPurchaseOrderId(1L);
        when(goodsReceivingMapper.selectList(any())).thenReturn(List.of(gr));

        List<GoodsReceiving> result = goodsReceivingService.findByPurchaseOrderId(1L);

        assertEquals(1, result.size());
        verify(goodsReceivingMapper).selectList(any());
    }

    @Test
    void findByPurchaseOrderId_emptyResult_returnsEmptyList() {
        when(goodsReceivingMapper.selectList(any())).thenReturn(List.of());

        List<GoodsReceiving> result = goodsReceivingService.findByPurchaseOrderId(999L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
