package com.nxlgcx.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistrationReviewReq {

    @NotBlank(message = "审核结果不能为空")
    private String reviewResult;

    @Size(max = 500, message = "审核意见不能超过500字")
    private String reviewComment;
}
