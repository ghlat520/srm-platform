package com.srm.controller;

import com.alibaba.fastjson2.JSON;
import com.srm.SrmApplication;
import com.srm.config.TestConfig;
import com.srm.domain.entity.QualityInspection;
import com.srm.domain.mapper.QualityInspectionMapper;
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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for QualityInspectionController (FR-10).
 */
@SpringBootTest(classes = SrmApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class QualityInspectionControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QualityInspectionMapper qualityInspectionMapper;

    @BeforeEach
    void setUp() {
        qualityInspectionMapper.delete(null);
    }

    @Test
    @WithMockUser(roles = "QUALITY_INSPECTOR")
    void recordInspection_pass_shouldReturn200() throws Exception {
        QualityInspection inspection = new QualityInspection();
        inspection.setGoodsReceivingId(5001L);
        inspection.setMaterialId(2001L);
        inspection.setSupplierId(1001L);
        inspection.setResult("pass");
        inspection.setDisposition("accept");
        inspection.setInspectorId("inspector-001");
        inspection.setInspectionDate(LocalDate.now());

        mockMvc.perform(post("/api/v1/quality-inspections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(inspection)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.result").value("pass"))
                .andExpect(jsonPath("$.data.disposition").value("accept"));
    }

    @Test
    @WithMockUser(roles = "QUALITY_INSPECTOR")
    void recordInspection_fail_shouldReturn200WithRejectDisposition() throws Exception {
        QualityInspection inspection = new QualityInspection();
        inspection.setGoodsReceivingId(5002L);
        inspection.setMaterialId(2002L);
        inspection.setSupplierId(1001L);
        inspection.setResult("fail");
        inspection.setDefectLevel("critical");
        inspection.setDisposition("return_to_supplier");
        inspection.setInspectorId("inspector-002");
        inspection.setInspectionDate(LocalDate.now());
        inspection.setRemarks("Critical dimensional defect");

        mockMvc.perform(post("/api/v1/quality-inspections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(inspection)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.result").value("fail"))
                .andExpect(jsonPath("$.data.defectLevel").value("critical"));
    }

    @Test
    @WithMockUser(roles = "QUALITY_INSPECTOR")
    void listByReceiving_shouldReturnAllInspectionsForReceiving() throws Exception {
        long receivingId = 7001L;
        for (int i = 1; i <= 2; i++) {
            QualityInspection qi = new QualityInspection();
            qi.setGoodsReceivingId(receivingId);
            qi.setMaterialId((long) (2000 + i));
            qi.setSupplierId(1001L);
            qi.setResult("pass");
            qi.setDisposition("accept");
            qi.setInspectionDate(LocalDate.now());
            qualityInspectionMapper.insert(qi);
        }

        mockMvc.perform(get("/api/v1/quality-inspections/by-receiving/" + receivingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "QUALITY_INSPECTOR")
    void listBySupplier_shouldReturnAllInspectionsForSupplier() throws Exception {
        long supplierId = 9001L;

        QualityInspection qi1 = new QualityInspection();
        qi1.setGoodsReceivingId(8001L);
        qi1.setSupplierId(supplierId);
        qi1.setResult("pass");
        qi1.setInspectionDate(LocalDate.now());
        qualityInspectionMapper.insert(qi1);

        QualityInspection qi2 = new QualityInspection();
        qi2.setGoodsReceivingId(8002L);
        qi2.setSupplierId(supplierId);
        qi2.setResult("fail");
        qi2.setInspectionDate(LocalDate.now());
        qualityInspectionMapper.insert(qi2);

        // Different supplier
        QualityInspection other = new QualityInspection();
        other.setGoodsReceivingId(8003L);
        other.setSupplierId(9999L);
        other.setResult("pass");
        other.setInspectionDate(LocalDate.now());
        qualityInspectionMapper.insert(other);

        mockMvc.perform(get("/api/v1/quality-inspections/by-supplier/" + supplierId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void accessWithoutAuth_shouldReturn401Or403() throws Exception {
        mockMvc.perform(get("/api/v1/quality-inspections/by-receiving/1"))
                .andExpect(status().is4xxClientError());
    }
}
