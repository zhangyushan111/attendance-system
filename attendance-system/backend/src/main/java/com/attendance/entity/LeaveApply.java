package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 申请单表：请假、加班、补卡三类申请，走"员工提交→主管审批"流程
 * type 取值：LEAVE / OVERTIME / FIX
 * status 取值：PENDING 待审批 / APPROVED 已通过 / REJECTED 已驳回
 */
@Data
@TableName("leave_apply")
public class LeaveApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String type;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String reason;

    private String status;

    private Long approverId;

    private String approveRemark;

    private LocalDateTime createTime;
}
