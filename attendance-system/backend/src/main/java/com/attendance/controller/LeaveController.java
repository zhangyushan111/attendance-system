package com.attendance.controller;

import com.attendance.common.BizException;
import com.attendance.common.Result;
import com.attendance.entity.LeaveApply;
import com.attendance.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 申请与审批接口
 */
@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    /** 员工提交请假 / 加班 / 补卡申请 */
    @PostMapping
    public Result<Void> submit(@RequestBody LeaveApply apply, @RequestAttribute Long userId) {
        apply.setId(null);
        apply.setUserId(userId);
        leaveService.submit(apply);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<LeaveApply>> my(@RequestAttribute Long userId) {
        return Result.ok(leaveService.myApplies(userId));
    }

    /** 主管查看本部门待办与历史申请 */
    @GetMapping("/pending")
    public Result<List<LeaveApply>> pending(@RequestAttribute Long userId,
                                            @RequestAttribute String role) {
        if (!"supervisor".equals(role) && !"hr".equals(role)) {
            throw new BizException(403, "只有部门主管可以查看审批列表");
        }
        return Result.ok(leaveService.pendingForSupervisor(userId));
    }

    /** 审批：pass=true 通过，false 驳回 */
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                @RequestAttribute Long userId,
                                @RequestAttribute String role) {
        if (!"supervisor".equals(role) && !"hr".equals(role)) {
            throw new BizException(403, "无权审批");
        }
        Boolean pass = (Boolean) body.getOrDefault("pass", true);
        String remark = (String) body.getOrDefault("remark", "");
        leaveService.approve(id, userId, pass != null && pass, remark);
        return Result.ok();
    }
}
