package com.nxlgcx.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String passwordHash;
    private String realName;
    private String email;
    private String phone;
    private String college;
    private String major;
    private String className;
    private String teacherTitle;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
