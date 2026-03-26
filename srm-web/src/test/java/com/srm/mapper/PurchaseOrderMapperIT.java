package com.srm.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.mapper.PurchaseOrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Database integration tests for PurchaseOrderMapper.
 */
@SpringBootTest(classes = SrmApplication.class)
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class PurchaseOrderMapperIT {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @BeforeEach
    void setUp() {
        purchaseOrderMapper.delete(null);
    }

    @Test
    void insert_shouldPersistPurchaseOrder() {
        PurchaseOrder po = newPo(1L, "draft", new BigDecimal("5000.00"));
        int rows = purchaseOrderMapper.insert(po);

        assertThat(rows).isEqualTo(1);
        assertThat(po.getId()).isNotNull();
    }

    @Test
    void selectById_shouldReturnPurchaseOrder() {
        PurchaseOrder po = newPo(2L, "draft", new BigDecimal("8000.00"));
        purchaseOrderMapper.insert(po);

        PurchaseOrder found = purchaseOrderMapper.selectById(po.getId());

        assertThat(found).isNotNull();
        assertThat(found.getSupplierId()).isEqualTo(2L);
        assertThat(found.getTotalAmount()).isEqualByComparingTo(new BigDecimal("8000.00"));
    }

    @Test
    void filterByStatus_shouldReturnMatchingOrders() {
        purchaseOrderMapper.insert(newPo(1L, "draft", BigDecimal.valueOf(1000)));
        purchaseOrderMapper.insert(newPo(2L, "pending_approval", BigDecimal.valueOf(2000)));
        purchaseOrderMapper.insert(newPo(3L, "approved", BigDecimal.valueOf(3000)));
        purchaseOrderMapper.insert(newPo(4L, "draft", BigDecimal.valueOf(4000)));

        List<PurchaseOrder> drafts = purchaseOrderMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrder>().eq(PurchaseOrder::getStatus, "draft"));

        assertThat(drafts).hasSize(2);
        assertThat(drafts).extracting(PurchaseOrder::getStatus).allMatch("draft"::equals);
    }

    @Test
    void filterBySupplierId_shouldReturnMatchingOrders() {
        purchaseOrderMapper.insert(newPo(100L, "draft", BigDecimal.valueOf(500)));
        purchaseOrderMapper.insert(newPo(100L, "approved", BigDecimal.valueOf(600)));
        purchaseOrderMapper.insert(newPo(200L, "draft", BigDecimal.valueOf(700)));

        List<PurchaseOrder> result = purchaseOrderMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrder>().eq(PurchaseOrder::getSupplierId, 100L));

        assertThat(result).hasSize(2);
    }

    @Test
    void pagination_shouldReturnCorrectPage() {
        for (int i = 1; i <= 15; i++) {
            purchaseOrderMapper.insert(newPo((long) i, "draft", BigDecimal.valueOf(i * 100)));
        }

        Page<PurchaseOrder> page = purchaseOrderMapper.selectPage(new Page<>(2, 5), null);

        assertThat(page.getTotal()).isEqualTo(15);
        assertThat(page.getRecords()).hasSize(5);
        assertThat(page.getCurrent()).isEqualTo(2);
    }

    @Test
    void softDelete_shouldNotBeReturnedInSubsequentQueries() {
        PurchaseOrder po = newPo(1L, "draft", BigDecimal.TEN);
        purchaseOrderMapper.insert(po);
        Long id = po.getId();

        purchaseOrderMapper.deleteById(id);

        assertThat(purchaseOrderMapper.selectById(id)).isNull();
        assertThat(purchaseOrderMapper.selectList(null)).isEmpty();
    }

    private PurchaseOrder newPo(Long supplierId, String status, BigDecimal amount) {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(supplierId);
        po.setStatus(status);
        po.setTotalAmount(amount);
        po.setTenantId(1L);
        return po;
    }
}
