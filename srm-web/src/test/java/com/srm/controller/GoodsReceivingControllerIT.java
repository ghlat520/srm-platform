package com.srm.controller;

import com.alibaba.fastjson2.JSON;
import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.domain.entity.GoodsReceiving;
import com.srm.domain.mapper.GoodsReceivingMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for GoodsReceivingController (FR-9).
 */
@SpringBootTest(classes = SrmApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class GoodsReceivingControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GoodsReceivingMapper goodsReceivingMapper;

    @BeforeEach
    void setUp() {
        goodsReceivingMapper.delete(null);
    }

    @Test
    @WithMockUser(roles = "WAREHOUSE_OPERATOR")
    void receiveGoods_shouldReturn200WithPendingInspectionStatus() throws Exception {
        GoodsReceiving receiving = new GoodsReceiving();
        receiving.setPurchaseOrderId(1001L);
        receiving.setMaterialId(2001L);
        receiving.setReceivedQuantity(new BigDecimal("100.00"));
        receiving.setReceivingDate(LocalDate.now());
        receiving.setWarehouseLocation("WH-A-001");
        receiving.setBatchNumber("BATCH-20260325");

        mockMvc.perform(post("/api/v1/goods-receiving")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(receiving)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("pending_inspection"))
                .andExpect(jsonPath("$.data.purchaseOrderId").value(1001));
    }

    @Test
    @WithMockUser(roles = "WAREHOUSE_OPERATOR")
    void listByPurchaseOrder_shouldReturnAllReceivingsForPo() throws Exception {
        long poId = 3001L;
        for (int i = 1; i <= 3; i++) {
            GoodsReceiving r = new GoodsReceiving();
            r.setPurchaseOrderId(poId);
            r.setMaterialId((long) (2000 + i));
            r.setReceivedQuantity(new BigDecimal(i * 50));
            r.setReceivingDate(LocalDate.now());
            r.setStatus("pending_inspection");
            goodsReceivingMapper.insert(r);
        }

        // Another PO's receiving — should not be included
        GoodsReceiving other = new GoodsReceiving();
        other.setPurchaseOrderId(9999L);
        other.setMaterialId(5001L);
        other.setReceivedQuantity(BigDecimal.TEN);
        other.setStatus("pending_inspection");
        goodsReceivingMapper.insert(other);

        mockMvc.perform(get("/api/v1/goods-receiving/by-po/" + poId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));
    }

    @Test
    @WithMockUser(roles = "WAREHOUSE_OPERATOR")
    void listByPurchaseOrder_noReceivings_shouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/goods-receiving/by-po/99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void accessWithoutAuth_shouldReturn401Or403() throws Exception {
        mockMvc.perform(get("/api/v1/goods-receiving/by-po/1"))
                .andExpect(status().is4xxClientError());
    }
}
