package com.nxlgcx.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuVO {
    private String name;
    private String path;
    private String icon;
    private List<MenuVO> children;
}
