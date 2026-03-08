package com.nxlgcx.auth.service.impl;

import com.nxlgcx.auth.dto.LoginReq;
import com.nxlgcx.auth.security.AuthContext;
import com.nxlgcx.auth.security.JwtUtil;
import com.nxlgcx.auth.security.LoginUser;
import com.nxlgcx.auth.service.AuthService;
import com.nxlgcx.auth.vo.LoginResp;
import com.nxlgcx.auth.vo.MenuVO;
import com.nxlgcx.auth.vo.UserInfoVO;
import com.nxlgcx.common.enums.ResultCode;
import com.nxlgcx.common.enums.RoleCode;
import com.nxlgcx.common.exception.BusinessException;
import com.nxlgcx.system.entity.SysRole;
import com.nxlgcx.system.entity.SysUser;
import com.nxlgcx.system.mapper.SysRoleMapper;
import com.nxlgcx.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResp login(LoginReq req) {
        String username = req.getUsername() == null ? "" : req.getUsername().trim();
        SysUser user = sysUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .last("limit 1")
        );
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用");
        }
        if (user.getPasswordHash() == null || !passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }

        List<SysRole> roleEntities = sysRoleMapper.selectRolesByUserId(user.getId());
        List<String> roles = roleEntities.stream().map(SysRole::getRoleCode).toList();
        String loginRole = RoleCode.normalize(req.getLoginRole());
        if (loginRole == null || roles.stream().noneMatch(r -> r.equalsIgnoreCase(loginRole))) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前账号不具备所选角色权限");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), loginRole, roles);

        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setRoles(roles);

        LoginResp resp = new LoginResp();
        resp.setToken(token);
        resp.setUserInfo(userInfo);
        return resp;
    }

    @Override
    public UserInfoVO me() {
        LoginUser loginUser = requireLogin();
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户不存在");
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoles(loginUser.getRoles());
        return vo;
    }

    @Override
    public List<MenuVO> menus() {
        LoginUser loginUser = requireLogin();
        String role = RoleCode.normalize(loginUser.getLoginRole());

        if (RoleCode.STUDENT.name().equals(role)) {
            return List.of(
                    new MenuVO("首页", "/student/dashboard", null, null),
                    new MenuVO("活动报名", "/student/activities", null, null),
                    new MenuVO("我的报名", "/student/registrations", null, null),
                    new MenuVO("项目申报", "/student/projects", null, null),
                    new MenuVO("我的项目", "/student/my-projects", null, null),
                    new MenuVO("通知公告", "/student/notices", null, null)
            );
        }
        if (RoleCode.TEACHER.name().equals(role)) {
            return List.of(
                    new MenuVO("首页", "/teacher/dashboard", null, null),
                    new MenuVO("待审核报名", "/teacher/registrations", null, null),
                    new MenuVO("待审核项目", "/teacher/projects", null, null)
            );
        }
        if (RoleCode.ADMIN.name().equals(role)) {
            List<MenuVO> list = new ArrayList<>();
            list.add(new MenuVO("首页", "/admin/dashboard", null, null));
            list.add(new MenuVO("活动管理", "/admin/activities", null, null));
            list.add(new MenuVO("统计分析", "/admin/statistics", null, null));
            list.add(new MenuVO("审计日志", "/admin/audit-logs", null, null));
            return list;
        }
        return List.of();
    }

    private LoginUser requireLogin() {
        LoginUser loginUser = AuthContext.get();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "请先登录");
        }
        return loginUser;
    }
}
