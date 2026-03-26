package com.srm.domain.service.impl;

import com.srm.common.exception.BizException;
import com.srm.domain.entity.Supplier;
import com.srm.domain.mapper.SupplierMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SupplierServiceImpl (FR-1, FR-4).
 */
@ExtendWith(MockitoExtension.class)
class SupplierServiceImplTest {

    @Mock
    private SupplierMapper supplierMapper;

    @InjectMocks
    private SupplierServiceImpl supplierService;

    private Supplier buildValidSupplier() {
        Supplier s = new Supplier();
        s.setId(1L);
        s.setCompanyName("Test Company");
        s.setCreditCode("91310000000000001X");
        s.setStatus("prospective");
        s.setSupplierCode("SRM-0001");
        return s;
    }

    @Test
    void create_validSupplier_setsProspectiveStatus() {
        Supplier input = new Supplier();
        input.setCompanyName("Test Co");
        input.setCreditCode("91310000000000001X");
        when(supplierMapper.insert(any())).thenReturn(1);

        Supplier result = supplierService.create(input);

        assertEquals("prospective", result.getStatus());
        verify(supplierMapper).insert(input);
    }

    @Test
    void create_blankCompanyName_throwsBizException() {
        Supplier input = new Supplier();
        input.setCompanyName("  ");
        input.setCreditCode("91310000000000001X");

        BizException ex = assertThrows(BizException.class, () -> supplierService.create(input));
        assertEquals(400, ex.getCode());
        verifyNoInteractions(supplierMapper);
    }

    @Test
    void create_nullCompanyName_throwsBizException() {
        Supplier input = new Supplier();
        input.setCreditCode("91310000000000001X");

        assertThrows(BizException.class, () -> supplierService.create(input));
        verifyNoInteractions(supplierMapper);
    }

    @Test
    void create_blankCreditCode_throwsBizException() {
        Supplier input = new Supplier();
        input.setCompanyName("Test Co");
        input.setCreditCode("");

        assertThrows(BizException.class, () -> supplierService.create(input));
        verifyNoInteractions(supplierMapper);
    }

    @Test
    void create_nullCreditCode_throwsBizException() {
        Supplier input = new Supplier();
        input.setCompanyName("Test Co");

        assertThrows(BizException.class, () -> supplierService.create(input));
        verifyNoInteractions(supplierMapper);
    }

    @Test
    void findById_existingId_returnsSupplier() {
        Supplier supplier = buildValidSupplier();
        when(supplierMapper.selectById(1L)).thenReturn(supplier);

        Supplier result = supplierService.findById(1L);

        assertEquals(supplier, result);
        verify(supplierMapper).selectById(1L);
    }

    @Test
    void findById_nonExistingId_throwsBizException404() {
        when(supplierMapper.selectById(999L)).thenReturn(null);

        BizException ex = assertThrows(BizException.class, () -> supplierService.findById(999L));
        assertEquals(404, ex.getCode());
        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void update_preservesStatusAndSupplierCode() {
        Supplier existing = buildValidSupplier();
        existing.setSupplierCode("SRM-0001");
        existing.setStatus("active");

        Supplier incoming = new Supplier();
        incoming.setId(1L);
        incoming.setCompanyName("Updated Co");
        incoming.setStatus("prospective"); // should be overridden by existing

        when(supplierMapper.selectById(1L))
                .thenReturn(existing)
                .thenReturn(incoming);
        when(supplierMapper.updateById(any())).thenReturn(1);

        supplierService.update(incoming);

        verify(supplierMapper).updateById(argThat(s ->
                "active".equals(s.getStatus()) && "SRM-0001".equals(s.getSupplierCode())));
    }

    @Test
    void transitionStatus_validTransition_callsUpdateWithNewStatus() {
        Supplier supplier = buildValidSupplier();
        supplier.setStatus("prospective");

        when(supplierMapper.selectById(1L))
                .thenReturn(supplier)
                .thenReturn(supplier);
        when(supplierMapper.updateById(any())).thenReturn(1);

        supplierService.transitionStatus(1L, "under_review", "audit started");

        verify(supplierMapper).updateById(argThat(s -> "under_review".equals(s.getStatus())));
    }

    @Test
    void softDelete_existingSupplier_callsDeleteById() {
        Supplier supplier = buildValidSupplier();
        when(supplierMapper.selectById(1L)).thenReturn(supplier);
        when(supplierMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> supplierService.softDelete(1L));
        verify(supplierMapper).deleteById(1L);
    }

    @Test
    void softDelete_nonExistingSupplier_throwsBizExceptionWithoutCallingDelete() {
        when(supplierMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> supplierService.softDelete(999L));
        verify(supplierMapper, never()).deleteById(any());
    }
}
