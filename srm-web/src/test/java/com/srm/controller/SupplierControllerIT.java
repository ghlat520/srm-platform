package com.srm.controller;

import com.alibaba.fastjson2.JSON;
import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.domain.entity.Supplier;
import com.srm.domain.mapper.SupplierMapper;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for SupplierController (FR-1, FR-4).
 */
@SpringBootTest(classes = SrmApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class SupplierControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SupplierMapper supplierMapper;

    @BeforeEach
    void setUp() {
        supplierMapper.delete(null);
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void createSupplier_shouldReturn200WithSupplierData() throws Exception {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Test Supplier Co.");
        supplier.setCreditCode("91110000123456789X");
        supplier.setContactName("Zhang San");
        supplier.setContactPhone("13800138000");

        mockMvc.perform(post("/api/v1/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(supplier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.companyName").value("Test Supplier Co."))
                .andExpect(jsonPath("$.data.status").value("prospective"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void createSupplier_missingCompanyName_shouldReturnErrorCode400() throws Exception {
        Supplier supplier = new Supplier();
        supplier.setCreditCode("91110000123456789X");

        // BizException returns HTTP 200 with code=400 in body
        mockMvc.perform(post("/api/v1/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(supplier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void getSupplier_nonExistentId_shouldReturnErrorCode404() throws Exception {
        // BizException(404, ...) returns HTTP 200 with code=404 in body
        mockMvc.perform(get("/api/v1/suppliers/999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void listSuppliers_shouldReturnPagedResults() throws Exception {
        // Insert test data
        for (int i = 1; i <= 3; i++) {
            Supplier s = new Supplier();
            s.setCompanyName("Supplier " + i);
            s.setCreditCode("9111000012345678" + i + "X");
            s.setStatus("prospective");
            supplierMapper.insert(s);
        }

        mockMvc.perform(get("/api/v1/suppliers")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(3));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void listSuppliers_withKeywordFilter_shouldReturnFiltered() throws Exception {
        Supplier s1 = new Supplier();
        s1.setCompanyName("Alpha Corp");
        s1.setCreditCode("91110000ALPHA00001");
        s1.setStatus("prospective");
        supplierMapper.insert(s1);

        Supplier s2 = new Supplier();
        s2.setCompanyName("Beta Ltd");
        s2.setCreditCode("91110000BETA00001X");
        s2.setStatus("prospective");
        supplierMapper.insert(s2);

        mockMvc.perform(get("/api/v1/suppliers")
                        .param("keyword", "Alpha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].companyName").value("Alpha Corp"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void updateSupplier_shouldReturn200WithUpdatedData() throws Exception {
        Supplier existing = new Supplier();
        existing.setCompanyName("Old Name");
        existing.setCreditCode("91110000UPDATE001X");
        existing.setStatus("prospective");
        supplierMapper.insert(existing);
        Long id = existing.getId();

        Supplier update = new Supplier();
        update.setCompanyName("New Name");
        update.setCreditCode("91110000UPDATE001X");

        mockMvc.perform(put("/api/v1/suppliers/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.companyName").value("New Name"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_OFFICER")
    void deleteSupplier_shouldReturn200AndSoftDelete() throws Exception {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("To Delete");
        supplier.setCreditCode("91110000DELETE001X");
        supplier.setStatus("prospective");
        supplierMapper.insert(supplier);
        Long id = supplier.getId();

        mockMvc.perform(delete("/api/v1/suppliers/" + id))
                .andExpect(status().isOk());

        // Verify soft-deleted: findById should return null
        Supplier deleted = supplierMapper.selectById(id);
        assert deleted == null : "Supplier should be soft-deleted";
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_MANAGER")
    void transitionStatus_prospectiveToUnderReview_shouldSucceed() throws Exception {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Lifecycle Test");
        supplier.setCreditCode("91110000LIFE001XXX");
        supplier.setStatus("prospective");
        supplierMapper.insert(supplier);

        mockMvc.perform(post("/api/v1/suppliers/" + supplier.getId() + "/status")
                        .param("targetStatus", "under_review")
                        .param("reason", "Initial review"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("under_review"));
    }

    @Test
    @WithMockUser(roles = "PROCUREMENT_MANAGER")
    void transitionStatus_invalidTransition_shouldReturn400() throws Exception {
        Supplier supplier = new Supplier();
        supplier.setCompanyName("Invalid Transition Test");
        supplier.setCreditCode("91110000INVTRANS01");
        supplier.setStatus("prospective");
        supplierMapper.insert(supplier);

        // prospective -> active is invalid
        mockMvc.perform(post("/api/v1/suppliers/" + supplier.getId() + "/status")
                        .param("targetStatus", "active"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void accessWithoutAuth_shouldReturn401Or403() throws Exception {
        mockMvc.perform(get("/api/v1/suppliers"))
                .andExpect(status().is4xxClientError());
    }
}
