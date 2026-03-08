package com.nxlgcx.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nxlgcx.activity.dto.ActivityRegisterReq;
import com.nxlgcx.activity.entity.BizActivity;
import com.nxlgcx.activity.entity.BizActivityRegistration;
import com.nxlgcx.activity.mapper.BizActivityMapper;
import com.nxlgcx.activity.mapper.BizActivityRegistrationMapper;
import com.nxlgcx.activity.service.StudentActivityService;
import com.nxlgcx.activity.vo.ActivityVO;
import com.nxlgcx.activity.vo.RegistrationVO;
import com.nxlgcx.auth.security.AuthContext;
import com.nxlgcx.auth.security.LoginUser;
import com.nxlgcx.common.enums.ActivityStatus;
import com.nxlgcx.common.enums.ResultCode;
import com.nxlgcx.common.enums.ReviewStatus;
import com.nxlgcx.common.enums.RoleCode;
import com.nxlgcx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentActivityServiceImpl implements StudentActivityService {

    private final BizActivityMapper bizActivityMapper;
    private final BizActivityRegistrationMapper registrationMapper;

    @Override
    public Map<String, Object> listActivities(long page, long pageSize, String keyword) {
        LocalDateTime now = LocalDateTime.now();
        Page<BizActivity> p = new Page<>(page, pageSize);

        LambdaQueryWrapper<BizActivity> wrapper = new LambdaQueryWrapper<BizActivity>()
                .eq(BizActivity::getStatus, ActivityStatus.PUBLISHED.name())
                .orderByDesc(BizActivity::getCreatedAt);

        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(BizActivity::getTitle, keyword.trim());
        }

        Page<BizActivity> result = bizActivityMapper.selectPage(p, wrapper);
        List<ActivityVO> records = result.getRecords().stream().map(a -> {
            ActivityVO vo = new ActivityVO();
            vo.setId(a.getId());
            vo.setTitle(a.getTitle());
            vo.setActivityType(a.getActivityType());
            vo.setOrganizer(a.getOrganizer());
            vo.setSignupStart(a.getSignupStart());
            vo.setSignupEnd(a.getSignupEnd());
            vo.setActivityStart(a.getActivityStart());
            vo.setActivityEnd(a.getActivityEnd());
            vo.setStatus(a.getStatus());
            vo.setDescription(a.getDescription());
            boolean canRegister = a.getSignupStart() != null && a.getSignupEnd() != null
                    && !now.isBefore(a.getSignupStart()) && !now.isAfter(a.getSignupEnd());
            vo.setCanRegister(canRegister);
            return vo;
        }).toList();

        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("pageSize", result.getSize());
        data.put("records", records);
        return data;
    }

    @Override
    public void register(Long activityId, ActivityRegisterReq req) {
        LoginUser loginUser = requireStudentLogin();

        BizActivity activity = bizActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "活动不存在");
        }
        if (!ActivityStatus.PUBLISHED.name().equals(activity.getStatus())) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "活动未发布，不能报名");
        }

        LocalDateTime now = LocalDateTime.now();
        if (activity.getSignupStart() == null || activity.getSignupEnd() == null
                || now.isBefore(activity.getSignupStart()) || now.isAfter(activity.getSignupEnd())) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "当前不在报名时间范围内");
        }

        Long exists = registrationMapper.selectCount(new LambdaQueryWrapper<BizActivityRegistration>()
                .eq(BizActivityRegistration::getActivityId, activityId)
                .eq(BizActivityRegistration::getStudentUserId, loginUser.getUserId()));
        if (exists != null && exists > 0) {
            throw new BusinessException(ResultCode.BIZ_ERROR.getCode(), "您已报名该活动，请勿重复提交");
        }

        BizActivityRegistration reg = new BizActivityRegistration();
        reg.setActivityId(activityId);
        reg.setStudentUserId(loginUser.getUserId());
        reg.setApplyReason(req.getApplyReason());
        reg.setReviewStatus(ReviewStatus.PENDING.name());
        registrationMapper.insert(reg);
    }

    @Override
    public Map<String, Object> myRegistrations(long page, long pageSize) {
        LoginUser loginUser = requireStudentLogin();

        Page<BizActivityRegistration> p = new Page<>(page, pageSize);
        Page<BizActivityRegistration> result = registrationMapper.selectPage(p,
                new LambdaQueryWrapper<BizActivityRegistration>()
                        .eq(BizActivityRegistration::getStudentUserId, loginUser.getUserId())
                        .orderByDesc(BizActivityRegistration::getCreatedAt));

        List<RegistrationVO> records = result.getRecords().stream().map(r -> {
            RegistrationVO vo = new RegistrationVO();
            vo.setRegistrationId(r.getId());
            vo.setActivityId(r.getActivityId());
            BizActivity activity = bizActivityMapper.selectById(r.getActivityId());
            if (activity != null) {
                vo.setActivityTitle(activity.getTitle());
                vo.setActivityType(activity.getActivityType());
            }
            vo.setReviewStatus(r.getReviewStatus());
            vo.setReviewComment(r.getReviewComment());
            vo.setReviewedAt(r.getReviewedAt());
            vo.setCreatedAt(r.getCreatedAt());
            return vo;
        }).toList();

        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("pageSize", result.getSize());
        data.put("records", records);
        return data;
    }

    private LoginUser requireStudentLogin() {
        LoginUser loginUser = AuthContext.get();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "请先登录");
        }
        if (!RoleCode.STUDENT.name().equals(loginUser.getLoginRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅学生可访问该接口");
        }
        return loginUser;
    }
}
