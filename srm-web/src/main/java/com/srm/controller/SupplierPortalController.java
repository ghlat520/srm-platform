package com.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.response.Result;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.Supplier;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplier-portal")
@RequiredArgsConstructor
public class SupplierPortalController {

    private final SupplierService supplierService;
    private final PurchaseOrderMapper purchaseOrderMapper;

    /** Self-register as a new supplier (prospective status). */
    @PostMapping("/register")
    public Result<Supplier> register(@Valid @RequestBody Supplier supplier) {
        supplier.setRegistrationSource("portal");
        return Result.success(supplierService.create(supplier));
    }

    /** Supplier views their own orders. */
    @GetMapping("/orders")
    public Result<List<PurchaseOrder>> myOrders(@RequestParam Long supplierId) {
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrder>()
                        .eq(PurchaseOrder::getSupplierId, supplierId)
                        .orderByDesc(PurchaseOrder::getCreatedAt));
        return Result.success(orders);
    }

    /** Supplier views their profile. */
    @GetMapping("/profile")
    public Result<Supplier> profile(@RequestParam Long supplierId) {
        return Result.success(supplierService.findById(supplierId));
    }
}
