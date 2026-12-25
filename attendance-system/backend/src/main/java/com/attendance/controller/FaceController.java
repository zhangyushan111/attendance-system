package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.entity.AttendanceRecord;
import com.attendance.service.AttendanceService;
import com.attendance.service.FaceService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 人脸接口：录入与刷脸打卡
 */
@RestController
@RequestMapping("/api/face")
@RequiredArgsConstructor
public class FaceController {

    private final FaceService faceService;
    private final AttendanceService attendanceService;

    /** 员工录入/更新自己的人脸信息，提交后等待人事审核 */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody ImageReq req, @RequestAttribute Long userId) {
        faceService.register(userId, req.getImage());
        return Result.ok();
    }

    /**
     * 刷脸打卡：先比对人脸，再写入考勤记录
     * 返回本次相似度，便于打卡页展示与论文测试数据收集
     */
    @PostMapping("/checkin")
    public Result<AttendanceRecord> checkin(@RequestBody ImageReq req, @RequestAttribute Long userId) {
        BigDecimal similarity = faceService.verify(userId, req.getImage());
        AttendanceRecord record = attendanceService.checkin(userId, similarity);
        return Result.ok(record);
    }

    @Data
    public static class ImageReq {
        /** 前端摄像头截图的 base64（不含 data:image/png;base64, 前缀） */
        private String image;
    }
}
