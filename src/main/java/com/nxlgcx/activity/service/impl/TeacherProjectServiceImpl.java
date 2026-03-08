package com.nxlgcx.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nxlgcx.activity.dto.ProjectReviewReq;
import com.nxlgcx.activity.entity.BizProject;
import com.nxlgcx.activity.entity.BizProjectReview;
import com.nxlgcx.activity.mapper.BizProjectMapper;
import com.nxlgcx.activity.mapper.BizProjectReviewMapper;
import com.nxlgcx.activity.service.TeacherProjectService;
import com.nxlgcx.activity.vo.ProjectVO;
import com.nxlgcx.auth.security.AuthContext;
import com.nxlgcx.auth.security.LoginUser;
import com.nxlgcx.common.enums.ProjectStage;
import com.nxlgcx.common.enums.ProjectStatus;
import com.nxlgcx.common.enums.ResultCode;
import com.nxlgcx.common.enums.ReviewStatus;
import com.nxlgcx.common.enums.RoleCode;
import com.nxlgcx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeacherProjectServiceImpl implements TeacherProjectService {

    private final BizProjectMapper bizProjectMapper;
    private final BizProjectReviewMapper bizProjectReviewMapper;

    @Override
    public Map<String, Object> pendingProjects(long page, long pageSize) {
        LoginUser teacher = requireTeacherLogin();

        Page<BizProject> p = new Page<>(page, pageSize);
        Page<BizProject> result = bizProjectMapper.selectPage(p,
                new LambdaQueryWrapper<BizProject>()
                        .eq(BizProject::getTeacherUserId, teacher.getUserId())
                        .in(BizProject::getCurrentStage, List.of(ProjectStage.SUBMITTED.name(), ProjectStage.FIRST_REVIEW.name()))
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
    public void reviewProject(Long projectId, ProjectReviewReq req) {
        LoginUser teacher = requireTeacherLogin();

        String reviewResult = req.getReviewResult().toUpperCase(Locale.ROOT);
        if (!List.of(ReviewStatus.APPROVED.name(), ReviewStatus.REJECTED.name(), ReviewStatus.RETURNED.name()).contains(reviewResult)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "审核结果仅支持 APPROVED / REJECTED / RETURNED");
        }

        BizProject project = bizProjectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "项目不存在");
        }
        if (!teacher.getUserId().equals(project.getTeacherUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅可审核分配给自己的项目");
        }

        BizProjectReview review = new BizProjectReview();
        review.setProjectId(projectId);
        review.setReviewerUserId(teacher.getUserId());
        review.setReviewStage("FIRST");
        review.setReviewResult(reviewResult);
        review.setReviewComment(req.getReviewComment());
        bizProjectReviewMapper.insert(review);

        if (ReviewStatus.APPROVED.name().equals(reviewResult)) {
            project.setCurrentStage(ProjectStage.APPROVED.name());
        } else if (ReviewStatus.RETURNED.name().equals(reviewResult)) {
            project.setCurrentStage(ProjectStage.FIRST_REVIEW.name());
        } else {
            project.setCurrentStage(ProjectStage.REJECTED.name());
            project.setStatus(ProjectStatus.CANCELLED.name());
        }
        bizProjectMapper.updateById(project);
    }

    private ProjectVO toVo(BizProject p) {
        ProjectVO vo = new ProjectVO();
        vo.setId(p.getId());
        vo.setProjectName(p.getProjectName());
        vo.setProjectType(p.getProjectType());
        vo.setStudentUserId(p.getStudentUserId());
        vo.setTeacherUserId(p.getTeacherUserId());
        vo.setCollege(p.getCollege());
        vo.setSummary(p.getSummary());
        vo.setCurrentStage(p.getCurrentStage());
        vo.setStatus(p.getStatus());
        vo.setCreatedAt(p.getCreatedAt());
        return vo;
    }

    private LoginUser requireTeacherLogin() {
        LoginUser loginUser = AuthContext.get();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "请先登录");
        }
        if (!RoleCode.TEACHER.name().equals(loginUser.getLoginRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅教师可访问该接口");
        }
        return loginUser;
    }
}
