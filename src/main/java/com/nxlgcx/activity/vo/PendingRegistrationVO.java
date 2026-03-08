package com.nxlgcx.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PendingRegistrationVO {
    private Long registrationId;
    private Long activityId;
    private String activityTitle;
    private String activityType;
    private Long studentUserId;
    private String applyReason;
    private LocalDateTime createdAt;
}
