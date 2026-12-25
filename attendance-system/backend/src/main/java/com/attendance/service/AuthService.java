package com.attendance.service;

import com.attendance.common.BizException;
import com.attendance.config.JwtUtil;
import com.attendance.entity.SysUser;
import com.attendance.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录与账号初始化
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Map<String, Object> login(String username, String password) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null) {
            throw new BizException("账号不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException("账号已被停用，请联系管理员");
        }
        if (!encoder.matches(password, user.getPassword())) {
            throw new BizException("密码错误");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        data.put("deptId", user.getDeptId());
        return data;
    }

    /**
     * 首次部署时初始化一个管理员账号（库里已有 admin 时不会重复创建）
     */
    public void initAdmin(String username, String password) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (count != null && count > 0) {
            throw new BizException("该账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setRealName("系统管理员");
        user.setRole("admin");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }
}
