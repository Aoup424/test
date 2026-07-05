package com.xdy.houduan.controller;

import com.xdy.houduan.common.Result;
import com.xdy.houduan.mapper.SysUserMapper;
import com.xdy.houduan.mapper.SysUserRoleMapper;
import com.xdy.houduan.model.SysUser;
import com.xdy.houduan.model.SysUserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String account = (String) body.get("account");
        String password = (String) body.get("password");
        String role = (String) body.get("role");
        Integer active = (Integer) body.get("active");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (account == null || account.trim().isEmpty()) {
            return Result.error("账号不能为空");
        }
        if (!account.matches("\\d+")) {
            return Result.error("账号必须是纯数字");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (sysUserMapper.findByAccount(account.trim()) != null) {
            return Result.error("该账号已被注册");
        }

        SysUser user = new SysUser();
        user.setUsername(username.trim());
        user.setAccount(account.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setActive(active != null ? active : 1);
        sysUserMapper.insert(user);

        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId("ROLE_admin".equals(role) ? 1 : 2);
        sysUserRoleMapper.insert(userRole);

        return Result.success("添加成功", null);
    }

    @PostMapping("/edit")
    public Result<Void> edit(@RequestBody Map<String, Object> body) {
        Integer id = (Integer) body.get("id");
        String username = (String) body.get("username");
        String account = (String) body.get("account");
        String password = (String) body.get("password");
        String role = (String) body.get("role");
        Integer active = (Integer) body.get("active");

        if (id == null) {
            return Result.error("用户ID不能为空");
        }
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (account == null || account.trim().isEmpty()) {
            return Result.error("账号不能为空");
        }
        if (!account.matches("\\d+")) {
            return Result.error("账号必须是纯数字");
        }

        SysUser existing = sysUserMapper.findById(id);
        if (existing == null) {
            return Result.error("用户不存在");
        }

        SysUser accountCheck = sysUserMapper.findByAccount(account.trim());
        if (accountCheck != null && !accountCheck.getId().equals(id)) {
            return Result.error("该账号已被其他用户使用");
        }

        SysUser user = new SysUser();
        user.setId(id);
        user.setUsername(username.trim());
        user.setAccount(account.trim());
        user.setActive(active != null ? active : 1);
        sysUserMapper.update(user);

        if (password != null && !password.isEmpty()) {
            sysUserMapper.updatePassword(id, passwordEncoder.encode(password));
        }

        sysUserRoleMapper.deleteByUserId(id);
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(id);
        userRole.setRoleId("ROLE_admin".equals(role) ? 1 : 2);
        sysUserRoleMapper.insert(userRole);

        return Result.success("修改成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        sysUserRoleMapper.deleteByUserId(id);
        sysUserMapper.deleteById(id);
        return Result.success("删除成功", null);
    }
}
