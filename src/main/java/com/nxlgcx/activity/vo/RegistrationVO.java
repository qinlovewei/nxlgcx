package com.nxlgcx.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegistrationVO {
    private Long registrationId;
    private Long activityId;
    private String activityTitle;
    private String activityType;
    private String reviewStatus;
    private String reviewComment;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
}
