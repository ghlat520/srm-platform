package com.srm.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * Purchase requisition lifecycle status enum.
 */
@Getter
public enum RequisitionStatusEnum {

    DRAFT("draft", "草稿", List.of("submitted", "cancelled")),
    SUBMITTED("submitted", "已提交", List.of("approved", "draft", "cancelled")),
    APPROVED("approved", "已审批", List.of("converted", "cancelled")),
    CONVERTED("converted", "已转订单", List.of()),
    CANCELLED("cancelled", "已取消", List.of());

    private final String code;
    private final String label;
    private final List<String> allowedNextStates;

    RequisitionStatusEnum(String code, String label, List<String> allowedNextStates) {
        this.code = code;
        this.label = label;
        this.allowedNextStates = allowedNextStates;
    }

    public static RequisitionStatusEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown requisition status: " + code));
    }

    public void validateTransition(String nextCode) {
        if (!allowedNextStates.contains(nextCode)) {
            throw new IllegalStateException(
                    String.format("Invalid requisition transition: %s → %s. Valid: %s",
                            this.code, nextCode, this.allowedNextStates));
        }
    }
}
