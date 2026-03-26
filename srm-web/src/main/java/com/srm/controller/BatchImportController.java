package com.srm.controller;

import com.srm.common.exception.BizException;
import com.srm.common.response.Result;
import com.srm.domain.entity.Supplier;
import com.srm.domain.service.SupplierService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/batch")
@RequiredArgsConstructor
public class BatchImportController {

    private final SupplierService supplierService;

    @Data
    public static class BatchImportResult {
        private int total;
        private int success;
        private int failed;
        private List<String> errors = new ArrayList<>();
    }

    @PostMapping("/suppliers")
    public Result<BatchImportResult> importSuppliers(@RequestBody List<Supplier> suppliers) {
        if (suppliers == null || suppliers.isEmpty()) {
            throw new BizException("Import list cannot be empty");
        }
        if (suppliers.size() > 500) {
            throw new BizException("Maximum 500 records per batch");
        }
        BatchImportResult result = new BatchImportResult();
        result.setTotal(suppliers.size());
        for (int i = 0; i < suppliers.size(); i++) {
            try {
                supplierService.create(suppliers.get(i));
                result.setSuccess(result.getSuccess() + 1);
            } catch (Exception e) {
                result.setFailed(result.getFailed() + 1);
                result.getErrors().add("Row " + (i + 1) + ": " + e.getMessage());
            }
        }
        return Result.success(result);
    }
}
