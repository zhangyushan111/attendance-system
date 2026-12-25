package com.attendance.service;

import com.attendance.common.BizException;
import com.attendance.entity.LeaveApply;
import com.attendance.entity.SysUser;
import com.attendance.mapper.LeaveApplyMapper;
import com.attendance.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 申请审批业务：请假 / 加班 / 补卡
 * 流程：员工提交（PENDING）→ 本部门主管审批（APPROVED / REJECTED）
 */
@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveApplyMapper applyMapper;
    private final SysUserMapper userMapper;

    public void submit(LeaveApply apply) {
        if (apply.getStartTime() == null || apply.getEndTime() == null) {
            throw new BizException("请填写开始与结束时间");
        }
        if (apply.getEndTime().isBefore(apply.getStartTime())) {
            throw new BizException("结束时间不能早于开始时间");
        }
        apply.setStatus("PENDING");
        apply.setCreateTime(LocalDateTime.now());
        applyMapper.insert(apply);
    }

    /** 员工查看自己的申请 */
    public List<LeaveApply> myApplies(Long userId) {
        return applyMapper.selectList(new LambdaQueryWrapper<LeaveApply>()
                .eq(LeaveApply::getUserId, userId)
                .orderByDesc(LeaveApply::getId));
    }

    /**
     * 主管查看待审批列表：只看本部门员工的申请
     */
    public List<LeaveApply> pendingForSupervisor(Long supervisorId) {
        SysUser supervisor = userMapper.selectById(supervisorId);
        if (supervisor == null || supervisor.getDeptId() == null) {
            throw new BizException("当前账号未归属任何部门，无法查看审批列表");
        }
        List<SysUser> staff = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, supervisor.getDeptId()));
        if (staff.isEmpty()) {
            return List.of();
        }
        List<Long> ids = staff.stream().map(SysUser::getId).toList();
        return applyMapper.selectList(new LambdaQueryWrapper<LeaveApply>()
                .in(LeaveApply::getUserId, ids)
                .orderByDesc(LeaveApply::getId));
    }

    public void approve(Long applyId, Long approverId, boolean pass, String remark) {
        LeaveApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException("申请单不存在");
        }
        if (!"PENDING".equals(apply.getStatus())) {
            throw new BizException("该申请已处理，无需重复审批");
        }
        apply.setStatus(pass ? "APPROVED" : "REJECTED");
        apply.setApproverId(approverId);
        apply.setApproveRemark(remark);
        applyMapper.updateById(apply);
    }
}
