package com.nxlgcx.activity.vo;

import com.nxlgcx.activity.dto.ProjectMemberReq;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjectVO {
    private Long id;
    private String projectName;
    private String projectType;
    private Long studentUserId;
    private Long teacherUserId;
    private String teacherName;
    private String college;
    private String major;
    private String hostName;
    private String hostStudentNo;
    private String hostPhone;
    private String projectLevel;
    private String projectProgressStatus;
    private String startMonth;
    private String endMonth;
    private List<ProjectMemberReq> members;
    private String summary;
    private String currentStage;
    private String status;
    private LocalDateTime createdAt;
    private Boolean editable;
}
