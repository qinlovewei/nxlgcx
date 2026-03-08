package com.nxlgcx.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nxlgcx.activity.dto.ProjectCreateReq;
import com.nxlgcx.activity.dto.ProjectMemberReq;
import com.nxlgcx.activity.entity.BizProject;
import com.nxlgcx.activity.mapper.BizProjectMapper;
import com.nxlgcx.activity.service.StudentProjectService;
import com.nxlgcx.activity.vo.ProjectVO;
import com.nxlgcx.activity.vo.TeacherOptionVO;
import com.nxlgcx.auth.security.AuthContext;
import com.nxlgcx.auth.security.LoginUser;
import com.nxlgcx.common.enums.ProjectStage;
import com.nxlgcx.common.enums.ProjectStatus;
import com.nxlgcx.common.enums.ResultCode;
import com.nxlgcx.common.enums.RoleCode;
import com.nxlgcx.common.exception.BusinessException;
import com.nxlgcx.system.entity.SysRole;
import com.nxlgcx.system.entity.SysUser;
import com.nxlgcx.system.mapper.SysRoleMapper;
import com.nxlgcx.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentProjectServiceImpl implements StudentProjectService {

    private final BizProjectMapper bizProjectMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Long createProject(ProjectCreateReq req) {
        LoginUser student = requireStudentLogin();
        validateTeacher(req.getTeacherUserId());

        BizProject project = new BizProject();
        applyReq(project, req);
        project.setStudentUserId(student.getUserId());
        project.setCurrentStage(ProjectStage.SUBMITTED.name());
        project.setStatus(ProjectStatus.ACTIVE.name());

        bizProjectMapper.insert(project);
        return project.getId();
    }

    @Override
    public void updateProject(Long projectId, ProjectCreateReq req) {
        LoginUser loginUser = requireLogin();
        BizProject project = bizProjectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "项目不存在");
        }

        boolean isAdmin = RoleCode.ADMIN.name().equals(loginUser.getLoginRole());
        boolean isTeacher = loginUser.getUserId() != null && loginUser.getUserId().equals(project.getTeacherUserId());
        boolean isHost = loginUser.getUsername() != null && loginUser.getUsername().equals(project.getHostStudentNo());
        if (!(isAdmin || isTeacher || isHost)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅主持人、指导老师或管理员可修改项目");
        }

        validateTeacher(req.getTeacherUserId());
        applyReq(project, req);
        bizProjectMapper.updateById(project);
    }

    @Override
    public Map<String, Object> myProjects(long page, long pageSize) {
        LoginUser loginUser = requireLogin();

        Page<BizProject> p = new Page<>(page, pageSize);
        Page<BizProject> result = bizProjectMapper.selectPage(p,
                new LambdaQueryWrapper<BizProject>()
                        .eq(BizProject::getStudentUserId, loginUser.getUserId())
                        .or(w -> w.like(BizProject::getMembersJson, "\"studentNo\":\"" + loginUser.getUsername() + "\""))
                        .orderByDesc(BizProject::getCreatedAt));

        List<ProjectVO> records = result.getRecords().stream().map(this::toVo).toList();

        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("pageSize", result.getSize());
        data.put("records", records);
        return data;
    }

    @Override
    public List<TeacherOptionVO> teacherOptions(String keyword) {
        LoginUser studentLogin = requireStudentLogin();
        SysUser student = sysUserMapper.selectById(studentLogin.getUserId());
        if (student == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "学生信息不存在");
        }

        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, 1)
                .eq(student.getCollege() != null && !student.getCollege().isBlank(), SysUser::getCollege, student.getCollege())
                .and(keyword != null && !keyword.isBlank(), w ->
                        w.like(SysUser::getRealName, keyword.trim())
                                .or().like(SysUser::getUsername, keyword.trim())
                                .or().like(SysUser::getCollege, keyword.trim()))
                .orderByAsc(SysUser::getId));

        Set<Long> teacherIds = users.stream()
                .filter(u -> sysRoleMapper.selectRolesByUserId(u.getId()).stream()
                        .anyMatch(r -> RoleCode.TEACHER.name().equals(r.getRoleCode())))
                .map(SysUser::getId)
                .collect(Collectors.toSet());

        return users.stream()
                .filter(u -> teacherIds.contains(u.getId()))
                .map(u -> new TeacherOptionVO(
                        u.getId(),
                        u.getUsername(),
                        u.getRealName(),
                        u.getTeacherTitle(),
                        u.getPhone(),
                        u.getCollege()
                ))
                .toList();
    }

    private void validateTeacher(Long teacherUserId) {
        SysUser teacher = sysUserMapper.selectById(teacherUserId);
        if (teacher == null) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "指导教师不存在");
        }
        List<SysRole> teacherRoles = sysRoleMapper.selectRolesByUserId(teacher.getId());
        boolean isTeacher = teacherRoles.stream().anyMatch(r -> RoleCode.TEACHER.name().equals(r.getRoleCode()));
        if (!isTeacher) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "所选用户不是教师");
        }
    }

    private void applyReq(BizProject project, ProjectCreateReq req) {
        project.setProjectName(req.getProjectName());
        project.setProjectType(req.getProjectType());
        project.setTeacherUserId(req.getTeacherUserId());
        project.setCollege(req.getCollege());
        project.setMajor(req.getMajor());
        project.setHostName(req.getHostName());
        project.setHostStudentNo(req.getHostStudentNo());
        project.setHostPhone(req.getHostPhone());
        project.setProjectLevel(req.getProjectLevel());
        project.setProjectProgressStatus(req.getProjectProgressStatus());
        project.setStartMonth(req.getStartMonth());
        project.setEndMonth(req.getEndMonth());
        project.setMembersJson(toJson(req.getMembers()));
        project.setSummary(req.getSummary());
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "成员信息格式错误");
        }
    }

    private List<ProjectMemberReq> parseMembers(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<List<ProjectMemberReq>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    private ProjectVO toVo(BizProject p) {
        ProjectVO vo = new ProjectVO();
        vo.setId(p.getId());
        vo.setProjectName(p.getProjectName());
        vo.setProjectType(p.getProjectType());
        vo.setStudentUserId(p.getStudentUserId());
        vo.setTeacherUserId(p.getTeacherUserId());

        SysUser teacher = sysUserMapper.selectById(p.getTeacherUserId());
        if (teacher != null) {
            vo.setTeacherName(teacher.getRealName());
        }

        vo.setCollege(p.getCollege());
        vo.setMajor(p.getMajor());
        vo.setHostName(p.getHostName());
        vo.setHostStudentNo(p.getHostStudentNo());
        vo.setHostPhone(p.getHostPhone());
        vo.setProjectLevel(p.getProjectLevel());
        vo.setProjectProgressStatus(p.getProjectProgressStatus());
        vo.setStartMonth(p.getStartMonth());
        vo.setEndMonth(p.getEndMonth());
        vo.setMembers(parseMembers(p.getMembersJson()));
        vo.setSummary(p.getSummary());
        vo.setCurrentStage(p.getCurrentStage());
        vo.setStatus(p.getStatus());
        vo.setCreatedAt(p.getCreatedAt());

        LoginUser loginUser = AuthContext.get();
        boolean editable = false;
        if (loginUser != null) {
            editable = RoleCode.ADMIN.name().equals(loginUser.getLoginRole())
                    || (loginUser.getUsername() != null && loginUser.getUsername().equals(p.getHostStudentNo()))
                    || (loginUser.getUserId() != null && loginUser.getUserId().equals(p.getTeacherUserId()));
        }
        vo.setEditable(editable);

        return vo;
    }

    private LoginUser requireStudentLogin() {
        LoginUser loginUser = requireLogin();
        if (!RoleCode.STUDENT.name().equals(loginUser.getLoginRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅学生可访问该接口");
        }
        return loginUser;
    }

    private LoginUser requireLogin() {
        LoginUser loginUser = AuthContext.get();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "请先登录");
        }
        return loginUser;
    }
}
