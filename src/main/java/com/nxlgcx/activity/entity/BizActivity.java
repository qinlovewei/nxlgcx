package com.nxlgcx.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_activity")
public class BizActivity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String activityType;
    private String organizer;
    private Long publishUserId;
    private LocalDateTime signupStart;
    private LocalDateTime signupEnd;
    private LocalDateTime activityStart;
    private LocalDateTime activityEnd;
    private String status;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
