package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.Supplier;
import com.srm.domain.service.SupplierService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Supplier management REST API (FR-1, FR-4, FR-5, FR-18).
 */
@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    public Result<Page<Supplier>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String businessCategory) {
        return Result.success(supplierService.list(page, size, keyword, status, businessCategory));
    }

    @GetMapping("/{id}")
    public Result<Supplier> get(@PathVariable Long id) {
        return Result.success(supplierService.findById(id));
    }

    @PostMapping
    public Result<Supplier> create(@Valid @RequestBody Supplier supplier) {
        return Result.success(supplierService.create(supplier));
    }

    @PutMapping("/{id}")
    public Result<Supplier> update(@PathVariable Long id, @Valid @RequestBody Supplier supplier) {
        supplier.setId(id);
        return Result.success(supplierService.update(supplier));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        supplierService.softDelete(id);
        return Result.success();
    }

    @PostMapping("/{id}/status")
    public Result<Supplier> transitionStatus(
            @PathVariable Long id,
            @RequestParam String targetStatus,
            @RequestParam(required = false) String reason) {
        return Result.success(supplierService.transitionStatus(id, targetStatus, reason));
    }

    @PostMapping("/{id}/approve")
    public Result<Supplier> approve(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String reason) {
        return Result.success(supplierService.approveSupplier(id, approved, reason));
    }

    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String businessCategory,
            HttpServletResponse response) throws Exception {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=" + URLEncoder.encode("供应商列表.csv", StandardCharsets.UTF_8));
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF}); // BOM for Excel
        PrintWriter writer = new PrintWriter(response.getOutputStream(), true, StandardCharsets.UTF_8);
        writer.println("供应商编码,公司名称,统一信用代码,联系人,联系电话,邮箱,业务分类,状态");
        List<Supplier> list = supplierService.list(1, 10000, keyword, status, businessCategory).getRecords();
        for (Supplier s : list) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",
                    csv(s.getSupplierCode()), csv(s.getCompanyName()), csv(s.getCreditCode()),
                    csv(s.getContactName()), csv(s.getContactPhone()), csv(s.getContactEmail()),
                    csv(s.getBusinessCategory()), csv(s.getStatus()));
        }
        writer.flush();
    }

    private String csv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    @PostMapping("/{id}/category")
    public Result<Supplier> assignCategory(
            @PathVariable Long id,
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "1") Integer level) {
        return Result.success(supplierService.assignCategory(id, categoryId, level));
    }
}
