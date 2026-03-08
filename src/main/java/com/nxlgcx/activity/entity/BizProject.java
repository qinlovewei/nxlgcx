package com.nxlgcx.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_project")
public class BizProject {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String projectName;
    private String projectType;
    private Long studentUserId;
    private Long teacherUserId;
    private String college;
    private String major;
    private String hostName;
    private String hostStudentNo;
    private String hostPhone;
    private String projectLevel;
    private String projectProgressStatus;
    private String startMonth;
    private String endMonth;
    private String membersJson;
    private String summary;
    private String currentStage;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
