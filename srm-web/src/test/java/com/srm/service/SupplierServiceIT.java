package com.srm.service;

import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.Supplier;
import com.srm.domain.mapper.SupplierMapper;
import com.srm.domain.service.SupplierService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Service layer integration tests for SupplierService.
 */
@SpringBootTest(classes = SrmApplication.class)
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class SupplierServiceIT {

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private SupplierMapper supplierMapper;

    @BeforeEach
    void setUp() {
        supplierMapper.delete(null);
    }

    @Test
    void create_validSupplier_shouldPersistWithProspectiveStatus() {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Service Test Corp");
        supplier.setCreditCode("9111SERVICE001XXXX");

        Supplier created = supplierService.create(supplier);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo("prospective");
        assertThat(supplierMapper.selectById(created.getId())).isNotNull();
    }

    @Test
    void create_missingCompanyName_shouldThrowBizException() {
        Supplier supplier = new Supplier();
        supplier.setCreditCode("9111SERVICE002XXXX");

        assertThatThrownBy(() -> supplierService.create(supplier))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("Company name");
    }

    @Test
    void create_missingCreditCode_shouldThrowBizException() {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Missing Code Corp");

        assertThatThrownBy(() -> supplierService.create(supplier))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("credit code");
    }

    @Test
    void findById_nonExistent_shouldThrowBizException() {
        assertThatThrownBy(() -> supplierService.findById(999999L))
                .isInstanceOf(BizException.class);
    }

    @Test
    void update_shouldPreserveStatusAndCode() {
        Supplier original = new Supplier();
        original.setCompanyName("Original");
        original.setCreditCode("9111SERVICE003XXXX");
        Supplier created = supplierService.create(original);
        Long id = created.getId();

        Supplier update = new Supplier();
        update.setId(id);
        update.setCompanyName("Updated Name");
        update.setCreditCode("9111SERVICE003XXXX");
        update.setStatus("active"); // This should be ignored/preserved

        Supplier result = supplierService.update(update);

        assertThat(result.getCompanyName()).isEqualTo("Updated Name");
        assertThat(result.getStatus()).isEqualTo("prospective"); // Should remain unchanged
    }

    @Test
    void transitionStatus_prospectiveToUnderReview_shouldSucceed() {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("FSM Test Corp");
        supplier.setCreditCode("9111SERVICE004XXXX");
        Supplier created = supplierService.create(supplier);

        Supplier result = supplierService.transitionStatus(created.getId(), "under_review", "test");

        assertThat(result.getStatus()).isEqualTo("under_review");
    }

    @Test
    void transitionStatus_invalidTransition_shouldThrowException() {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Invalid FSM Corp");
        supplier.setCreditCode("9111SERVICE005XXXX");
        Supplier created = supplierService.create(supplier);

        // prospective -> active is not allowed
        assertThatThrownBy(() ->
                supplierService.transitionStatus(created.getId(), "active", "skip"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid state transition");
    }

    @Test
    void transitionStatus_fullHappyPath_shouldSucceed() {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Full Path Corp");
        supplier.setCreditCode("9111SERVICE006XXXX");
        Supplier created = supplierService.create(supplier);
        Long id = created.getId();

        // prospective -> under_review -> approved -> active
        supplierService.transitionStatus(id, "under_review", "submit");
        supplierService.transitionStatus(id, "approved", "approved by manager");
        Supplier active = supplierService.transitionStatus(id, "active", "activated");

        assertThat(active.getStatus()).isEqualTo("active");
    }

    @Test
    void softDelete_shouldRemoveFromQueries() {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("To Delete");
        supplier.setCreditCode("9111SERVICE007XXXX");
        Supplier created = supplierService.create(supplier);

        supplierService.softDelete(created.getId());

        assertThat(supplierMapper.selectById(created.getId())).isNull();
    }
}
