package com.attendance.controller;

import com.attendance.common.BizException;
import com.attendance.common.Result;
import com.attendance.entity.Department;
import com.attendance.entity.FaceInfo;
import com.attendance.entity.SysUser;
import com.attendance.mapper.DepartmentMapper;
import com.attendance.mapper.FaceInfoMapper;
import com.attendance.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理接口：员工管理、部门管理、人脸审核（人事与系统管理员使用）
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SysUserMapper userMapper;
    private final DepartmentMapper deptMapper;
    private final FaceInfoMapper faceInfoMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private void checkHrOrAdmin(String role) {
        if (!"hr".equals(role) && !"admin".equals(role)) {
            throw new BizException(403, "无权执行该操作");
        }
    }

    @GetMapping("/user/list")
    public Result<List<SysUser>> users(@RequestParam(required = false) Long deptId,
                                       @RequestAttribute String role) {
        checkHrOrAdmin(role);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .orderByAsc(SysUser::getDeptId).orderByAsc(SysUser::getId);
        if (deptId != null) {
            wrapper.eq(SysUser::getDeptId, deptId);
        }
        List<SysUser> list = userMapper.selectList(wrapper);
        list.forEach(u -> u.setPassword(null));
        return Result.ok(list);
    }

    /** 新增员工 / 主管账号 */
    @PostMapping("/user")
    public Result<Void> addUser(@RequestBody AddUserReq req, @RequestAttribute String role) {
        checkHrOrAdmin(role);
        Long exist = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (exist != null && exist > 0) {
            throw new BizException("该账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setPassword(encoder.encode(req.getPassword() == null ? "123456" : req.getPassword()));
        user.setRealName(req.getRealName());
        user.setRole(req.getRole() == null ? "employee" : req.getRole());
        user.setDeptId(req.getDeptId());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        return Result.ok();
    }

    /** 启用 / 停用账号 */
    @PutMapping("/user/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status,
                                     @RequestAttribute String role) {
        checkHrOrAdmin(role);
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.ok();
    }

    @GetMapping("/dept/list")
    public Result<List<Department>> depts() {
        return Result.ok(deptMapper.selectList(null));
    }

    @PostMapping("/dept")
    public Result<Void> addDept(@RequestBody Department dept, @RequestAttribute String role) {
        checkHrOrAdmin(role);
        dept.setId(null);
        deptMapper.insert(dept);
        return Result.ok();
    }

    /** 待审核的人脸录入 */
    @GetMapping("/face/pending")
    public Result<List<FaceInfo>> pendingFaces(@RequestAttribute String role) {
        checkHrOrAdmin(role);
        return Result.ok(faceInfoMapper.selectList(new LambdaQueryWrapper<FaceInfo>()
                .eq(FaceInfo::getStatus, 0).orderByAsc(FaceInfo::getId)));
    }

    /** 人脸审核：pass=true 通过，false 驳回 */
    @PostMapping("/face/{id}/audit")
    public Result<Void> auditFace(@PathVariable Long id, @RequestParam boolean pass,
                                  @RequestParam(required = false) String remark,
                                  @RequestAttribute String role) {
        checkHrOrAdmin(role);
        FaceInfo face = faceInfoMapper.selectById(id);
        if (face == null) {
            throw new BizException("人脸记录不存在");
        }
        face.setStatus(pass ? 1 : 2);
        face.setRemark(remark);
        faceInfoMapper.updateById(face);
        return Result.ok();
    }

    @Data
    public static class AddUserReq {
        private String username;
        private String password;
        private String realName;
        private String role;
        private Long deptId;
    }
}
