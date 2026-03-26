package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_notification")
public class Notification extends BaseEntity {
    private Long recipientId;
    private String title;
    private String content;
    private String type;
    private String refType;
    private Long refId;
    private Integer isRead;
}
