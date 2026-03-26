package com.srm.domain.service.impl;

import com.srm.common.exception.BizException;
import com.srm.domain.entity.QualityInspection;
import com.srm.domain.mapper.QualityInspectionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for QualityInspectionServiceImpl (FR-10).
 */
@ExtendWith(MockitoExtension.class)
class QualityInspectionServiceImplTest {

    @Mock
    private QualityInspectionMapper qualityInspectionMapper;

    @InjectMocks
    private QualityInspectionServiceImpl qualityInspectionService;

    @Test
    void record_validInspection_persistsAndReturns() {
        QualityInspection qi = new QualityInspection();
        qi.setResult("pass");
        qi.setDisposition("accept");
        when(qualityInspectionMapper.insert(any())).thenReturn(1);

        QualityInspection result = qualityInspectionService.record(qi);

        assertNotNull(result);
        verify(qualityInspectionMapper).insert(qi);
    }

    @Test
    void record_failResultWithDisposition_persists() {
        QualityInspection qi = new QualityInspection();
        qi.setResult("fail");
        qi.setDisposition("return_to_supplier");
        qi.setDefectLevel("critical");
        when(qualityInspectionMapper.insert(any())).thenReturn(1);

        assertDoesNotThrow(() -> qualityInspectionService.record(qi));
    }

    @Test
    void record_missingResult_throwsBizException() {
        QualityInspection qi = new QualityInspection();
        qi.setDisposition("accept");

        assertThrows(BizException.class, () -> qualityInspectionService.record(qi));
        verifyNoInteractions(qualityInspectionMapper);
    }

    @Test
    void record_blankResult_throwsBizException() {
        QualityInspection qi = new QualityInspection();
        qi.setResult("   ");
        qi.setDisposition("accept");

        assertThrows(BizException.class, () -> qualityInspectionService.record(qi));
        verifyNoInteractions(qualityInspectionMapper);
    }

    @Test
    void record_missingDisposition_throwsBizException() {
        QualityInspection qi = new QualityInspection();
        qi.setResult("fail");

        assertThrows(BizException.class, () -> qualityInspectionService.record(qi));
        verifyNoInteractions(qualityInspectionMapper);
    }

    @Test
    void record_blankDisposition_throwsBizException() {
        QualityInspection qi = new QualityInspection();
        qi.setResult("pass");
        qi.setDisposition("");

        assertThrows(BizException.class, () -> qualityInspectionService.record(qi));
    }

    @Test
    void findByGoodsReceivingId_delegatesToMapper() {
        QualityInspection qi = new QualityInspection();
        qi.setGoodsReceivingId(1L);
        when(qualityInspectionMapper.selectList(any())).thenReturn(List.of(qi));

        List<QualityInspection> result = qualityInspectionService.findByGoodsReceivingId(1L);

        assertEquals(1, result.size());
        verify(qualityInspectionMapper).selectList(any());
    }

    @Test
    void findBySupplierId_delegatesToMapper() {
        when(qualityInspectionMapper.selectList(any())).thenReturn(List.of());

        List<QualityInspection> result = qualityInspectionService.findBySupplierId(99L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(qualityInspectionMapper).selectList(any());
    }
}
