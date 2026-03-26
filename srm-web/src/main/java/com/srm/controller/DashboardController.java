package com.srm.controller;

import com.srm.common.response.Result;
import com.srm.domain.entity.*;
import com.srm.domain.mapper.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final SupplierMapper supplierMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final QualityInspectionMapper qualityInspectionMapper;
    private final GoodsReceivingMapper goodsReceivingMapper;

    @Data
    public static class DashboardStats {
        private long totalSuppliers;
        private long activeSuppliers;
        private long totalOrders;
        private long pendingApprovalOrders;
        private long overdueOrders;
        private BigDecimal totalOrderAmount;
        private long totalInspections;
        private long passedInspections;
        private long failedInspections;
        private long totalReceivings;
        private Map<String, Long> ordersByStatus = new HashMap<>();
        private Map<String, Long> suppliersByStatus = new HashMap<>();
    }

    @GetMapping("/stats")
    public Result<DashboardStats> stats() {
        DashboardStats stats = new DashboardStats();

        // Supplier stats
        List<Supplier> suppliers = supplierMapper.selectList(null);
        stats.setTotalSuppliers(suppliers.size());
        stats.setActiveSuppliers(suppliers.stream().filter(s -> "active".equals(s.getStatus())).count());
        suppliers.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getStatus() != null ? s.getStatus() : "unknown",
                        Collectors.counting()))
                .forEach((k, v) -> stats.getSuppliersByStatus().put(k, v));

        // PO stats
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(null);
        stats.setTotalOrders(orders.size());
        stats.setPendingApprovalOrders(orders.stream()
                .filter(o -> "pending_approval".equals(o.getStatus())).count());
        stats.setOverdueOrders(orders.stream()
                .filter(o -> o.getExpectedDeliveryDate() != null
                        && o.getExpectedDeliveryDate().isBefore(LocalDate.now())
                        && !"closed".equals(o.getStatus())
                        && !"cancelled".equals(o.getStatus()))
                .count());
        stats.setTotalOrderAmount(orders.stream()
                .map(PurchaseOrder::getTotalAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        orders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getStatus() != null ? o.getStatus() : "unknown",
                        Collectors.counting()))
                .forEach((k, v) -> stats.getOrdersByStatus().put(k, v));

        // Quality stats
        List<QualityInspection> inspections = qualityInspectionMapper.selectList(null);
        stats.setTotalInspections(inspections.size());
        stats.setPassedInspections(inspections.stream()
                .filter(i -> "pass".equals(i.getResult())).count());
        stats.setFailedInspections(inspections.stream()
                .filter(i -> "fail".equals(i.getResult())).count());

        // Receiving stats
        stats.setTotalReceivings(goodsReceivingMapper.selectCount(null));

        return Result.success(stats);
    }

    /**
     * Monthly purchase trend: last 6 months purchase amount.
     */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend() {
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(null);
        LocalDate now = LocalDate.now();
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = now.minusMonths(i).withDayOfMonth(1);
            String label = month.getMonthValue() + "月";
            BigDecimal amount = orders.stream()
                    .filter(o -> o.getCreatedAt() != null
                            && o.getCreatedAt().toLocalDate().getYear() == month.getYear()
                            && o.getCreatedAt().toLocalDate().getMonthValue() == month.getMonthValue())
                    .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long count = orders.stream()
                    .filter(o -> o.getCreatedAt() != null
                            && o.getCreatedAt().toLocalDate().getYear() == month.getYear()
                            && o.getCreatedAt().toLocalDate().getMonthValue() == month.getMonthValue())
                    .count();
            result.add(Map.of("month", label, "amount", amount, "count", count));
        }
        return Result.success(result);
    }

    /**
     * TOP 10 suppliers by total order amount.
     */
    @GetMapping("/top-suppliers")
    public Result<List<Map<String, Object>>> topSuppliers() {
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(null);
        Map<Long, BigDecimal> amountBySupplierId = orders.stream()
                .filter(o -> o.getSupplierId() != null && o.getTotalAmount() != null)
                .collect(Collectors.groupingBy(
                        PurchaseOrder::getSupplierId,
                        Collectors.reducing(BigDecimal.ZERO, PurchaseOrder::getTotalAmount, BigDecimal::add)));

        Map<Long, String> supplierNames = supplierMapper.selectList(null).stream()
                .collect(Collectors.toMap(Supplier::getId, Supplier::getCompanyName, (a, b) -> a));

        List<Map<String, Object>> result = amountBySupplierId.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("supplierId", e.getKey());
                    item.put("supplierName", supplierNames.getOrDefault(e.getKey(), "未知供应商"));
                    item.put("totalAmount", e.getValue());
                    return item;
                })
                .collect(Collectors.toList());
        return Result.success(result);
    }

    /**
     * Order ageing distribution: open orders grouped by days since creation.
     */
    @GetMapping("/order-ageing")
    public Result<List<Map<String, Object>>> orderAgeing() {
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(null);
        LocalDate today = LocalDate.now();
        int within30 = 0, d30to60 = 0, d60to90 = 0, over90 = 0;
        for (PurchaseOrder o : orders) {
            if ("closed".equals(o.getStatus()) || "cancelled".equals(o.getStatus())) continue;
            if (o.getCreatedAt() == null) continue;
            long days = ChronoUnit.DAYS.between(o.getCreatedAt().toLocalDate(), today);
            if (days <= 30) within30++;
            else if (days <= 60) d30to60++;
            else if (days <= 90) d60to90++;
            else over90++;
        }
        List<Map<String, Object>> result = List.of(
                Map.of("name", "30天内", "value", within30),
                Map.of("name", "30-60天", "value", d30to60),
                Map.of("name", "60-90天", "value", d60to90),
                Map.of("name", "90天以上", "value", over90)
        );
        return Result.success(result);
    }

    /**
     * Todo items: counts of pending actions.
     */
    @GetMapping("/todos")
    public Result<List<Map<String, Object>>> todos() {
        long pendingApproval = purchaseOrderMapper.selectList(null).stream()
                .filter(o -> "pending_approval".equals(o.getStatus())).count();
        long pendingReview = supplierMapper.selectList(null).stream()
                .filter(s -> "under_review".equals(s.getStatus())).count();
        long pendingInspection = qualityInspectionMapper.selectList(null).stream()
                .filter(i -> "pending".equals(i.getResult()) || i.getResult() == null).count();
        List<Map<String, Object>> result = List.of(
                Map.of("key", "approval", "text", "待审批订单", "count", pendingApproval,
                        "type", "warning", "label", "采购审批", "route", "/purchase/orders"),
                Map.of("key", "supplier", "text", "待审核供应商", "count", pendingReview,
                        "type", "primary", "label", "供应商审核", "route", "/supplier/review"),
                Map.of("key", "inspection", "text", "待质检收货", "count", pendingInspection,
                        "type", "success", "label", "收货质检", "route", "/receiving/inspections")
        );
        return Result.success(result);
    }
}
