package com.attendance.controller;

import com.attendance.common.BizException;
import com.attendance.common.Result;
import com.attendance.entity.AttendanceRecord;
import com.attendance.service.AttendanceService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 考勤接口：个人记录、补卡、月度统计
 */
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/my")
    public Result<List<AttendanceRecord>> my(@RequestParam(required = false) String month,
                                             @RequestAttribute Long userId) {
        return Result.ok(attendanceService.myRecords(userId, month));
    }

    /** 人事/管理员补卡 */
    @PostMapping("/fix")
    public Result<Void> fix(@RequestBody FixReq req, @RequestAttribute String role) {
        if (!"hr".equals(role) && !"admin".equals(role)) {
            throw new BizException(403, "只有人事管理员可以补卡");
        }
        attendanceService.manualFix(req.getUserId(), req.getDate(), req.getTime(), req.getType());
        return Result.ok();
    }

    /** 月度统计：人事、管理员、主管可查看 */
    @GetMapping("/report")
    public Result<List<Map<String, Object>>> report(@RequestParam(required = false) String month,
                                                    @RequestParam(required = false) Long deptId,
                                                    @RequestAttribute String role) {
        if (!"hr".equals(role) && !"admin".equals(role) && !"supervisor".equals(role)) {
            throw new BizException(403, "无权查看全员统计");
        }
        return Result.ok(attendanceService.report(month, deptId));
    }

    @Data
    public static class FixReq {
        private Long userId;
        private LocalDate date;
        private LocalDateTime time;
        /** IN 签到，OUT 签退 */
        private String type;
    }
}
