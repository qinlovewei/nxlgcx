package com.nxlgcx.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_activity_registration")
public class BizActivityRegistration {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long activityId;
    private Long studentUserId;
    private String applyReason;
    private String reviewStatus;
    private Long reviewUserId;
    private String reviewComment;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
}
