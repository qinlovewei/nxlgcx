package com.nxlgcx.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_project_review")
public class BizProjectReview {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;
    private Long reviewerUserId;
    private String reviewStage;
    private String reviewResult;
    private String reviewComment;
    private LocalDateTime reviewedAt;
}
