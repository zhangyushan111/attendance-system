package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤记录表：一人一天一条，签到写入，签退更新
 * status 取值：NORMAL 正常 / LATE 迟到 / EARLY 早退 / LATE_EARLY 迟到且早退 / MISS 缺卡
 */
@Data
@TableName("attendance_record")
public class AttendanceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private LocalDate workDate;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private String status;

    /** FACE 人脸打卡，MANUAL 补卡 */
    private String source;

    /** 本次比对相似度，便于论文中做识别效果分析 */
    private BigDecimal similarity;
}
