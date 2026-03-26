package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Supplier qualification certificate entity.
 * Tracks certification documents with expiry warning support.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sup_qualification")
public class SupplierQualification extends BaseEntity {

    private Long supplierId;

    /** Qualification type code, e.g. ISO9001, ISO14001, HACCP */
    private String qualType;

    /** Qualification display name */
    private String qualName;

    /** Certificate number */
    private String certNo;

    /** Issue date */
    private LocalDate issueDate;

    /** Expiry date; null means permanent */
    private LocalDate expiryDate;

    /** File storage path or URL */
    private String filePath;

    /** Status: valid / expired / revoked */
    private String status;
}
