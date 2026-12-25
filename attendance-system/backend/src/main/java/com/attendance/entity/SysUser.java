package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表：员工、部门主管、人事管理员、系统管理员共用
 * role 取值：employee / supervisor / hr / admin
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String realName;

    private String role;

    private Long deptId;

    /** 1 启用，0 停用 */
    private Integer status;

    private LocalDateTime createTime;
}
