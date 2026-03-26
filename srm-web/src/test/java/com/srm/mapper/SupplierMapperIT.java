package com.srm.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.domain.entity.Supplier;
import com.srm.domain.mapper.SupplierMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Database integration tests for SupplierMapper with H2.
 */
@SpringBootTest(classes = SrmApplication.class)
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class SupplierMapperIT {

    @Autowired
    private SupplierMapper supplierMapper;

    @BeforeEach
    void setUp() {
        supplierMapper.delete(null);
    }

    @Test
    void insert_shouldPersistSupplier() {
        Supplier supplier = newSupplier("Test Corp", "9111MAPPER001XXXX");
        int rows = supplierMapper.insert(supplier);

        assertThat(rows).isEqualTo(1);
        assertThat(supplier.getId()).isNotNull();
    }

    @Test
    void selectById_shouldReturnSupplier() {
        Supplier supplier = newSupplier("Select Corp", "9111MAPPER002XXXX");
        supplierMapper.insert(supplier);

        Supplier found = supplierMapper.selectById(supplier.getId());

        assertThat(found).isNotNull();
        assertThat(found.getCompanyName()).isEqualTo("Select Corp");
    }

    @Test
    void updateById_shouldModifySupplier() {
        Supplier supplier = newSupplier("Old Corp", "9111MAPPER003XXXX");
        supplierMapper.insert(supplier);

        supplier.setCompanyName("New Corp");
        supplierMapper.updateById(supplier);

        Supplier updated = supplierMapper.selectById(supplier.getId());
        assertThat(updated.getCompanyName()).isEqualTo("New Corp");
    }

    @Test
    void deleteById_shouldSoftDeleteSupplier() {
        Supplier supplier = newSupplier("Delete Corp", "9111MAPPER004XXXX");
        supplierMapper.insert(supplier);
        Long id = supplier.getId();

        supplierMapper.deleteById(id);

        // After soft-delete, selectById should return null (filtered by deleted=0)
        Supplier result = supplierMapper.selectById(id);
        assertThat(result).isNull();
    }

    @Test
    void selectPage_withKeywordFilter_shouldReturnMatchingRecords() {
        supplierMapper.insert(newSupplier("Alpha Supplies", "9111MAPPER005XXXX"));
        supplierMapper.insert(newSupplier("Beta Industries", "9111MAPPER006XXXX"));
        supplierMapper.insert(newSupplier("Alpha Manufacturing", "9111MAPPER007XXXX"));

        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Supplier::getCompanyName, "Alpha");
        Page<Supplier> page = supplierMapper.selectPage(new Page<>(1, 10), wrapper);

        assertThat(page.getTotal()).isEqualTo(2);
        assertThat(page.getRecords()).extracting(Supplier::getCompanyName)
                .allMatch(name -> name.contains("Alpha"));
    }

    @Test
    void selectPage_withStatusFilter_shouldReturnMatchingRecords() {
        Supplier active = newSupplier("Active Corp", "9111MAPPER008XXXX");
        active.setStatus("active");
        supplierMapper.insert(active);

        Supplier prospective = newSupplier("Prospective Corp", "9111MAPPER009XXXX");
        prospective.setStatus("prospective");
        supplierMapper.insert(prospective);

        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getStatus, "active");
        List<Supplier> results = supplierMapper.selectList(wrapper);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getStatus()).isEqualTo("active");
    }

    @Test
    void selectList_multipleInserts_shouldReturnAll() {
        for (int i = 1; i <= 5; i++) {
            supplierMapper.insert(newSupplier("Supplier " + i, "9111MAPPER01" + i + "XXXX"));
        }

        List<Supplier> all = supplierMapper.selectList(null);
        assertThat(all).hasSize(5);
    }

    private Supplier newSupplier(String name, String creditCode) {
        Supplier s = new Supplier();
        s.setCompanyName(name);
        s.setCreditCode(creditCode);
        s.setStatus("prospective");
        s.setTenantId(1L);
        return s;
    }
}
