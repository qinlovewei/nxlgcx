package com.nxlgcx.activity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherOptionVO {
    private Long teacherUserId;
    private String teacherNo;
    private String teacherName;
    private String teacherTitle;
    private String phone;
    private String college;
}
