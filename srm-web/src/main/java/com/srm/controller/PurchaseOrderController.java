package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.PurchaseOrderChange;
import com.srm.domain.service.PurchaseOrderChangeService;
import com.srm.domain.service.PurchaseOrderService;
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
 * Purchase order REST API (FR-7, FR-8).
 */
@RestController
@RequestMapping("/api/v1/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final PurchaseOrderChangeService changeService;

    @GetMapping
    public Result<Page<PurchaseOrder>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String keyword) {
        return Result.success(purchaseOrderService.list(page, size, status, supplierId, keyword));
    }

    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) throws Exception {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=" + URLEncoder.encode("采购订单.csv", StandardCharsets.UTF_8));
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        PrintWriter writer = new PrintWriter(response.getOutputStream(), true, StandardCharsets.UTF_8);
        writer.println("订单编号,供应商ID,状态,总金额,审批级别,期望交期,收货仓库,备注");
        List<PurchaseOrder> list = purchaseOrderService.list(1, 10000, status, supplierId, keyword).getRecords();
        for (PurchaseOrder po : list) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",
                    csv(po.getPoNumber()), po.getSupplierId(), csv(po.getStatus()),
                    po.getTotalAmount(), csv(po.getApprovalLevel()),
                    po.getExpectedDeliveryDate(), csv(po.getDeliveryWarehouse()), csv(po.getRemarks()));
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

    @GetMapping("/{id}")
    public Result<PurchaseOrder> get(@PathVariable Long id) {
        return Result.success(purchaseOrderService.findById(id));
    }

    @PostMapping
    public Result<PurchaseOrder> create(@Valid @RequestBody PurchaseOrder po) {
        return Result.success(purchaseOrderService.create(po));
    }

    @PutMapping("/{id}")
    public Result<PurchaseOrder> update(@PathVariable Long id, @Valid @RequestBody PurchaseOrder po) {
        po.setId(id);
        return Result.success(purchaseOrderService.update(po));
    }

    @PostMapping("/{id}/submit")
    public Result<PurchaseOrder> submit(@PathVariable Long id) {
        return Result.success(purchaseOrderService.submit(id));
    }

    @PostMapping("/{id}/approve")
    public Result<PurchaseOrder> approve(
            @PathVariable Long id,
            @RequestParam Long approverId) {
        return Result.success(purchaseOrderService.approve(id, approverId));
    }

    @PostMapping("/{id}/reject")
    public Result<PurchaseOrder> reject(
            @PathVariable Long id,
            @RequestParam Long approverId,
            @RequestParam(required = false) String reason) {
        return Result.success(purchaseOrderService.reject(id, approverId, reason));
    }

    @PostMapping("/{id}/cancel")
    public Result<PurchaseOrder> cancel(
            @PathVariable Long id,
            @RequestParam String reason) {
        return Result.success(purchaseOrderService.cancel(id, reason));
    }

    /**
     * Submits a PO for approval with auto-determined approval level based on total amount.
     */
    @PostMapping("/{id}/submit-for-approval")
    public Result<PurchaseOrder> submitForApproval(@PathVariable Long id) {
        return Result.success(purchaseOrderService.submitForApproval(id));
    }

    /**
     * Supplier confirms or declines the purchase order.
     */
    @PostMapping("/{id}/supplier-confirm")
    public Result<PurchaseOrder> supplierConfirm(
            @PathVariable Long id,
            @RequestParam boolean confirmed,
            @RequestParam(required = false) String feedback) {
        return Result.success(purchaseOrderService.confirmBySupplier(id, confirmed, feedback));
    }

    /**
     * Returns all orders past their expected delivery date and not yet closed.
     */
    @GetMapping("/overdue")
    public Result<List<PurchaseOrder>> overdue() {
        return Result.success(purchaseOrderService.findOverdueOrders());
    }

    /**
     * Returns the full change log for a purchase order.
     */
    @GetMapping("/{id}/changes")
    public Result<List<PurchaseOrderChange>> changes(@PathVariable Long id) {
        return Result.success(changeService.findByOrderId(id));
    }
}
