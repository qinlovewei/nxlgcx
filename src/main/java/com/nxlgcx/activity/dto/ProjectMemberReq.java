package com.nxlgcx.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProjectMemberReq {

    @NotBlank(message = "成员姓名不能为空")
    @Size(max = 50, message = "成员姓名不能超过50字")
    private String name;

    @NotBlank(message = "成员学号不能为空")
    @Size(max = 30, message = "成员学号不能超过30字")
    private String studentNo;

    @NotBlank(message = "成员手机号不能为空")
    @Size(max = 30, message = "成员手机号不能超过30字")
    private String phone;
}
