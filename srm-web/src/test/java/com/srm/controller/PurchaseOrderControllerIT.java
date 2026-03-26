package com.srm.controller;

import com.alibaba.fastjson2.JSON;
import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.mapper.PurchaseOrderMapper;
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
 * Integration tests for PurchaseOrderController (FR-7, FR-8).
 */
@SpringBootTest(classes = SrmApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class PurchaseOrderControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @BeforeEach
    void setUp() {
        purchaseOrderMapper.delete(null);
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void createPurchaseOrder_shouldReturn200WithDraftStatus() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("5000.00"));
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(30));
        po.setDeliveryWarehouse("WH-001");

        mockMvc.perform(post("/api/v1/purchase-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(po)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("draft"))
                .andExpect(jsonPath("$.data.approvalLevel").value("officer"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void createPurchaseOrder_largeAmount_shouldRequireDirectorApproval() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("500000.00"));
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(60));

        mockMvc.perform(post("/api/v1/purchase-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(po)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalLevel").value("director"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void createPurchaseOrder_midAmount_shouldRequireManagerApproval() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("50000.00"));
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(45));

        mockMvc.perform(post("/api/v1/purchase-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(po)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalLevel").value("manager"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void getPurchaseOrder_existingId_shouldReturn200() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(10L);
        po.setTotalAmount(new BigDecimal("8000.00"));
        po.setStatus("draft");
        po.setApprovalLevel("officer");
        purchaseOrderMapper.insert(po);

        mockMvc.perform(get("/api/v1/purchase-orders/" + po.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.supplierId").value(10));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void getPurchaseOrder_nonExistentId_shouldReturnErrorCode404() throws Exception {
        // BizException(404, ...) returns HTTP 200 with code=404 in body
        mockMvc.perform(get("/api/v1/purchase-orders/999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void listPurchaseOrders_shouldReturnPagedResults() throws Exception {
        for (int i = 1; i <= 5; i++) {
            PurchaseOrder po = new PurchaseOrder();
            po.setSupplierId((long) i);
            po.setTotalAmount(new BigDecimal(i * 1000));
            po.setStatus("draft");
            purchaseOrderMapper.insert(po);
        }

        mockMvc.perform(get("/api/v1/purchase-orders")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(5));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void listPurchaseOrders_filterByStatus_shouldReturnFiltered() throws Exception {
        PurchaseOrder draft = new PurchaseOrder();
        draft.setSupplierId(1L);
        draft.setTotalAmount(BigDecimal.TEN);
        draft.setStatus("draft");
        purchaseOrderMapper.insert(draft);

        PurchaseOrder approved = new PurchaseOrder();
        approved.setSupplierId(2L);
        approved.setTotalAmount(BigDecimal.ONE);
        approved.setStatus("approved");
        purchaseOrderMapper.insert(approved);

        mockMvc.perform(get("/api/v1/purchase-orders")
                        .param("status", "draft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void submitPurchaseOrder_draftStatus_shouldTransitionToPendingApproval() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("5000.00"));
        po.setStatus("draft");
        po.setApprovalLevel("officer");
        purchaseOrderMapper.insert(po);

        mockMvc.perform(post("/api/v1/purchase-orders/" + po.getId() + "/submit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("pending_approval"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_MANAGER")
    void approvePurchaseOrder_pendingApproval_shouldTransitionToApproved() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("5000.00"));
        po.setStatus("pending_approval");
        po.setApprovalLevel("officer");
        purchaseOrderMapper.insert(po);

        mockMvc.perform(post("/api/v1/purchase-orders/" + po.getId() + "/approve")
                        .param("approverId", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("approved"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_MANAGER")
    void rejectPurchaseOrder_shouldRevertToDraft() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("5000.00"));
        po.setStatus("pending_approval");
        po.setApprovalLevel("officer");
        purchaseOrderMapper.insert(po);

        // reject() transitions back to draft per FSM: pending_approval -> draft
        mockMvc.perform(post("/api/v1/purchase-orders/" + po.getId() + "/reject")
                        .param("approverId", "100")
                        .param("reason", "Budget exceeded"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("draft"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void cancelPurchaseOrder_draftStatus_shouldTransitionToCancelled() throws Exception {
        PurchaseOrder po = new PurchaseOrder();
        po.setSupplierId(1L);
        po.setTotalAmount(new BigDecimal("5000.00"));
        po.setStatus("draft");
        purchaseOrderMapper.insert(po);

        mockMvc.perform(post("/api/v1/purchase-orders/" + po.getId() + "/cancel")
                        .param("reason", "No longer needed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("cancelled"));
    }
}
