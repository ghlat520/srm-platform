package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.Asn;
import com.srm.domain.entity.AsnLine;
import com.srm.domain.service.AsnService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ASN (Advance Ship Notice) REST API.
 */
@RestController
@RequestMapping("/api/v1/asns")
@RequiredArgsConstructor
public class AsnController {

    private final AsnService asnService;

    @GetMapping
    public Result<Page<Asn>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long supplierId) {
        return Result.success(asnService.list(page, size, status, supplierId));
    }

    @GetMapping("/{id}")
    public Result<Asn> get(@PathVariable Long id) {
        return Result.success(asnService.findById(id));
    }

    @GetMapping("/{id}/lines")
    public Result<List<AsnLine>> lines(@PathVariable Long id) {
        return Result.success(asnService.findLines(id));
    }

    @PostMapping
    public Result<Asn> create(@Valid @RequestBody AsnCreateRequest request) {
        return Result.success(asnService.create(request.getAsn(), request.getLines()));
    }

    /**
     * Confirms receipt of the ASN — generates goods receiving records for each line.
     */
    @PostMapping("/{id}/confirm-receipt")
    public Result<Asn> confirmReceipt(@PathVariable Long id) {
        return Result.success(asnService.confirmReceipt(id));
    }

    /**
     * Request body wrapping ASN header and its line items.
     */
    @Data
    public static class AsnCreateRequest {
        private Asn asn;
        private List<AsnLine> lines;
    }
}
