package com.nxlgcx.auth.vo;

import lombok.Data;

@Data
public class LoginResp {
    private String token;
    private UserInfoVO userInfo;
}
