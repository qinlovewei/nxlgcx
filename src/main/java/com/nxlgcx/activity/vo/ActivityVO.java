package com.nxlgcx.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityVO {
    private Long id;
    private String title;
    private String activityType;
    private String organizer;
    private LocalDateTime signupStart;
    private LocalDateTime signupEnd;
    private LocalDateTime activityStart;
    private LocalDateTime activityEnd;
    private String status;
    private String description;
    private Boolean canRegister;
}
