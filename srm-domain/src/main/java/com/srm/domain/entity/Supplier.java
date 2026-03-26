package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import com.srm.common.enums.SupplierStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Supplier master data entity.
 * FR-1: CRUD with unique code, audit timestamps, soft-delete.
 * FR-4: Lifecycle state machine via SupplierStatusEnum.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_supplier")
public class Supplier extends BaseEntity {

    /** Unique supplier code (auto-generated prefix + sequence) */
    private String supplierCode;

    /** Company full name */
    private String companyName;

    /** Unified Social Credit Code (统一社会信用代码) */
    private String creditCode;

    /** Primary contact name */
    private String contactName;

    /** Primary contact phone */
    private String contactPhone;

    /** Primary contact email */
    private String contactEmail;

    /** Business category code */
    private String businessCategory;

    /** Registered address */
    private String address;

    /** Bank name */
    private String bankName;

    /** Bank account number */
    private String bankAccount;

    /** Lifecycle status (FR-4 state machine) */
    private String status;

    /** Evaluation score (0-100, FR-6) */
    private Integer evaluationScore;

    /** Source of registration: internal / portal */
    private String registrationSource;

    /**
     * Validates and applies a state transition.
     * Returns a new Supplier instance with the updated status (immutable pattern).
     */
    public Supplier withStatus(String nextStatus) {
        SupplierStatusEnum current = SupplierStatusEnum.fromCode(this.status);
        current.validateTransition(nextStatus);
        Supplier updated = new Supplier();
        updated.setId(this.getId());
        updated.setTenantId(this.getTenantId());
        updated.setSupplierCode(this.supplierCode);
        updated.setCompanyName(this.companyName);
        updated.setCreditCode(this.creditCode);
        updated.setContactName(this.contactName);
        updated.setContactPhone(this.contactPhone);
        updated.setContactEmail(this.contactEmail);
        updated.setBusinessCategory(this.businessCategory);
        updated.setAddress(this.address);
        updated.setBankName(this.bankName);
        updated.setBankAccount(this.bankAccount);
        updated.setEvaluationScore(this.evaluationScore);
        updated.setRegistrationSource(this.registrationSource);
        updated.setStatus(nextStatus);
        return updated;
    }
}
