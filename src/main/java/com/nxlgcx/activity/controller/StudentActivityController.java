package com.nxlgcx.activity.controller;

import com.nxlgcx.activity.dto.ActivityRegisterReq;
import com.nxlgcx.activity.dto.ProjectCreateReq;
import com.nxlgcx.activity.service.StudentActivityService;
import com.nxlgcx.activity.service.StudentProjectService;
import com.nxlgcx.activity.vo.TeacherOptionVO;
import com.nxlgcx.audit.annotation.AuditAction;
import com.nxlgcx.auth.annotation.RequireRole;
import com.nxlgcx.common.api.ApiResponse;
import com.nxlgcx.common.enums.RoleCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/student")
@RequiredArgsConstructor
@Tag(name = "学生模块")
@RequireRole(RoleCode.STUDENT)
public class StudentActivityController {

    private final StudentActivityService studentActivityService;
    private final StudentProjectService studentProjectService;

    @GetMapping("/activities")
    @Operation(summary = "活动列表", description = "学生查看已发布活动并支持关键词分页查询")
    public ApiResponse<Map<String, Object>> listActivities(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(studentActivityService.listActivities(page, pageSize, keyword));
    }

    @PostMapping("/activities/{activityId}/register")
    @Operation(summary = "报名活动")
    @AuditAction(action = "ACTIVITY_REGISTER", targetType = "activity")
    public ApiResponse<Void> register(@PathVariable Long activityId, @Valid @RequestBody ActivityRegisterReq req) {
        studentActivityService.register(activityId, req);
        return ApiResponse.success();
    }

    @GetMapping("/registrations")
    @Operation(summary = "我的报名记录")
    public ApiResponse<Map<String, Object>> myRegistrations(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return ApiResponse.success(studentActivityService.myRegistrations(page, pageSize));
    }

    @PostMapping("/projects")
    @Operation(summary = "提交项目申报")
    @AuditAction(action = "PROJECT_CREATE", targetType = "project")
    public ApiResponse<Map<String, Object>> createProject(@Valid @RequestBody ProjectCreateReq req) {
        Long projectId = studentProjectService.createProject(req);
        return ApiResponse.success(Map.of("projectId", projectId));
    }

    @GetMapping("/projects")
    @Operation(summary = "我的项目列表")
    public ApiResponse<Map<String, Object>> myProjects(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return ApiResponse.success(studentProjectService.myProjects(page, pageSize));
    }

    @GetMapping("/project-teachers")
    @Operation(summary = "项目申报可选指导教师")
    public ApiResponse<List<TeacherOptionVO>> projectTeachers(@RequestParam(required = false) String keyword) {
        return ApiResponse.success(studentProjectService.teacherOptions(keyword));
    }

    @PutMapping("/projects/{projectId}")
    @Operation(summary = "更新项目（主持人/指导老师/管理员）")
    @AuditAction(action = "PROJECT_UPDATE", targetType = "project")
    public ApiResponse<Void> updateProject(@PathVariable Long projectId, @Valid @RequestBody ProjectCreateReq req) {
        studentProjectService.updateProject(projectId, req);
        return ApiResponse.success();
    }
}
