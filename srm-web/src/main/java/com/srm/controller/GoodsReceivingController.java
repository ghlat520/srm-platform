package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.GoodsReceiving;
import com.srm.domain.mapper.GoodsReceivingMapper;
import com.srm.domain.service.GoodsReceivingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/goods-receiving")
@RequiredArgsConstructor
public class GoodsReceivingController {

    private final GoodsReceivingService goodsReceivingService;
    private final GoodsReceivingMapper goodsReceivingMapper;

    @GetMapping
    public Result<Page<GoodsReceiving>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<GoodsReceiving> p = goodsReceivingMapper.selectPage(new Page<>(page, size), null);
        return Result.success(p);
    }

    @PostMapping
    public Result<GoodsReceiving> receive(@Valid @RequestBody GoodsReceiving receiving) {
        return Result.success(goodsReceivingService.receive(receiving));
    }

    @GetMapping("/by-po/{purchaseOrderId}")
    public Result<List<GoodsReceiving>> listByPo(@PathVariable Long purchaseOrderId) {
        return Result.success(goodsReceivingService.findByPurchaseOrderId(purchaseOrderId));
    }

    @PostMapping("/{id}/complete")
    public Result<GoodsReceiving> completeReceiving(@PathVariable Long id) {
        return Result.success(goodsReceivingService.completeReceiving(id));
    }
}
