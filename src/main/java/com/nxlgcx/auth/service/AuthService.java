package com.nxlgcx.auth.service;

import com.nxlgcx.auth.dto.LoginReq;
import com.nxlgcx.auth.vo.LoginResp;
import com.nxlgcx.auth.vo.MenuVO;
import com.nxlgcx.auth.vo.UserInfoVO;

import java.util.List;

public interface AuthService {

    LoginResp login(LoginReq req);

    UserInfoVO me();

    List<MenuVO> menus();
}
