package com.srm.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * Purchase order lifecycle status enum.
 */
@Getter
public enum PurchaseOrderStatusEnum {

    DRAFT("draft", "草稿", List.of("pending_approval", "cancelled")),
    PENDING_APPROVAL("pending_approval", "待审批", List.of("approved", "draft", "cancelled")),
    APPROVED("approved", "已审批", List.of("partially_received", "fully_received", "cancelled")),
    PARTIALLY_RECEIVED("partially_received", "部分收货", List.of("fully_received", "closed")),
    FULLY_RECEIVED("fully_received", "全部收货", List.of("closed")),
    CLOSED("closed", "已关闭", List.of()),
    CANCELLED("cancelled", "已取消", List.of());

    private final String code;
    private final String label;
    private final List<String> allowedNextStates;

    PurchaseOrderStatusEnum(String code, String label, List<String> allowedNextStates) {
        this.code = code;
        this.label = label;
        this.allowedNextStates = allowedNextStates;
    }

    public static PurchaseOrderStatusEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown PO status: " + code));
    }

    public void validateTransition(String nextCode) {
        if (!allowedNextStates.contains(nextCode)) {
            throw new IllegalStateException(
                    String.format("Invalid PO transition: %s → %s. Valid: %s",
                            this.code, nextCode, this.allowedNextStates));
        }
    }
}
