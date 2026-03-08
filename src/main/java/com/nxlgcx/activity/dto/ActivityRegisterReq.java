package com.nxlgcx.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ActivityRegisterReq {

    @NotBlank(message = "报名理由不能为空")
    @Size(max = 500, message = "报名理由不能超过500字")
    private String applyReason;
}
