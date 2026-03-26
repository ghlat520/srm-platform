package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.Asn;
import com.srm.domain.entity.AsnLine;
import com.srm.domain.entity.GoodsReceiving;
import com.srm.domain.entity.PurchaseOrderLine;
import com.srm.domain.mapper.AsnLineMapper;
import com.srm.domain.mapper.AsnMapper;
import com.srm.domain.mapper.GoodsReceivingMapper;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.service.AsnService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * ASN service implementation.
 */
@Service
@RequiredArgsConstructor
public class AsnServiceImpl implements AsnService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final AsnMapper asnMapper;
    private final AsnLineMapper asnLineMapper;
    private final GoodsReceivingMapper goodsReceivingMapper;

    @Override
    @Transactional
    public Asn create(Asn asn, List<AsnLine> lines) {
        if (asn.getSupplierId() == null) {
            throw new BizException("Supplier ID is required");
        }
        if (asn.getOrderId() == null) {
            throw new BizException("Order ID is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new BizException("At least one ASN line is required");
        }
        asn.setAsnNo(generateAsnNo());
        asn.setStatus("draft");
        asnMapper.insert(asn);

        for (AsnLine line : lines) {
            line.setAsnId(asn.getId());
            asnLineMapper.insert(line);
        }
        return asn;
    }

    @Override
    public Asn findById(Long id) {
        Asn asn = asnMapper.selectById(id);
        if (asn == null) {
            throw new BizException(404, "ASN not found: " + id);
        }
        return asn;
    }

    @Override
    public Page<Asn> list(int page, int limit, String status, Long supplierId) {
        LambdaQueryWrapper<Asn> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Asn::getStatus, status);
        }
        if (supplierId != null) {
            wrapper.eq(Asn::getSupplierId, supplierId);
        }
        wrapper.orderByDesc(Asn::getCreatedAt);
        return asnMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    public List<AsnLine> findLines(Long asnId) {
        return asnLineMapper.selectList(
                new LambdaQueryWrapper<AsnLine>()
                        .eq(AsnLine::getAsnId, asnId));
    }

    @Override
    @Transactional
    public Asn confirmReceipt(Long asnId) {
        Asn asn = findById(asnId);
        if ("received".equals(asn.getStatus()) || "cancelled".equals(asn.getStatus())) {
            throw new BizException("ASN is already " + asn.getStatus());
        }

        List<AsnLine> lines = findLines(asnId);
        // Create goods receiving records for each ASN line
        for (AsnLine line : lines) {
            GoodsReceiving receiving = new GoodsReceiving();
            receiving.setPurchaseOrderId(asn.getOrderId());
            receiving.setPurchaseOrderLineId(line.getOrderLineId());
            receiving.setReceivedQuantity(line.getShippedQty());
            receiving.setReceivingDate(LocalDate.now());
            receiving.setStatus("pending_inspection");
            goodsReceivingMapper.insert(receiving);
        }

        Asn updated = new Asn();
        updated.setId(asnId);
        updated.setStatus("received");
        asnMapper.updateById(updated);
        return asnMapper.selectById(asnId);
    }

    private String generateAsnNo() {
        String date = LocalDate.now().format(DATE_FORMAT);
        int seq = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ASN-" + date + "-" + seq;
    }
}
