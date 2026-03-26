package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.Asn;
import com.srm.domain.entity.AsnLine;

import java.util.List;

/**
 * ASN (Advance Ship Notice) service interface.
 */
public interface AsnService {

    /**
     * Creates an ASN with its line items.
     */
    Asn create(Asn asn, List<AsnLine> lines);

    Asn findById(Long id);

    Page<Asn> list(int page, int limit, String status, Long supplierId);

    List<AsnLine> findLines(Long asnId);

    /**
     * Confirms receipt of an ASN — triggers goods receiving records for each line.
     */
    Asn confirmReceipt(Long asnId);
}
