package com.nxlgcx.activity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ProjectCreateReq {

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 200, message = "项目名称不能超过200字")
    private String projectName;

    @NotBlank(message = "项目类型不能为空")
    @Size(max = 100, message = "项目类型不能超过100字")
    private String projectType;

    @NotNull(message = "指导教师ID不能为空")
    @Positive(message = "指导教师ID必须为正数")
    private Long teacherUserId;

    @NotBlank(message = "学院不能为空")
    @Size(max = 100, message = "学院名称不能超过100字")
    private String college;

    @NotBlank(message = "专业不能为空")
    @Size(max = 100, message = "专业名称不能超过100字")
    private String major;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名不能超过50字")
    private String hostName;

    @NotBlank(message = "学号不能为空")
    @Size(max = 30, message = "学号不能超过30字")
    private String hostStudentNo;

    @NotBlank(message = "手机号不能为空")
    @Size(max = 30, message = "手机号不能超过30字")
    private String hostPhone;

    @NotBlank(message = "立项级别不能为空")
    @Size(max = 30, message = "立项级别不能超过30字")
    private String projectLevel;

    @NotBlank(message = "项目状态不能为空")
    @Size(max = 30, message = "项目状态不能超过30字")
    private String projectProgressStatus;

    @NotBlank(message = "立项时间不能为空")
    @Size(max = 7, message = "立项时间格式应为yyyy-MM")
    private String startMonth;

    @Size(max = 7, message = "结束时间格式应为yyyy-MM")
    private String endMonth;

    @Valid
    private List<ProjectMemberReq> members;

    @Size(max = 2000, message = "项目简介不能超过2000字")
    private String summary;
}
