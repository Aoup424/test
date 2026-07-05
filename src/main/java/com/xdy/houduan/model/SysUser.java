package com.xdy.houduan.model;

import lombok.Data;
import java.util.List;

@Data
public class SysUser {
    private Integer id;
    private String username;
    private String account;
    private String password;
    private Integer active;
    private List<String> roles;
}
