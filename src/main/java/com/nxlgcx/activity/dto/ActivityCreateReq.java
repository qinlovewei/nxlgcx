package com.nxlgcx.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ActivityCreateReq {

    @NotBlank(message = "活动标题不能为空")
    @Size(max = 200, message = "活动标题不能超过200字")
    private String title;

    @NotBlank(message = "活动类型不能为空")
    @Size(max = 100, message = "活动类型不能超过100字")
    private String activityType;

    @NotBlank(message = "主办方不能为空")
    @Size(max = 100, message = "主办方不能超过100字")
    private String organizer;

    private String signupStart;
    private String signupEnd;
    private String activityStart;
    private String activityEnd;

    @Size(max = 2000, message = "活动简介不能超过2000字")
    private String description;
}
