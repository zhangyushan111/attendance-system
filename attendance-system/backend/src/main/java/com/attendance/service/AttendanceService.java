package com.attendance.service;

import com.attendance.common.BizException;
import com.attendance.entity.AttendanceRecord;
import com.attendance.entity.SysUser;
import com.attendance.mapper.AttendanceRecordMapper;
import com.attendance.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 考勤业务：刷脸签到 / 签退、按公司规则判定迟到早退、月度统计
 */
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRecordMapper recordMapper;
    private final SysUserMapper userMapper;

    @Value("${app.attendance.work-start}")
    private String workStart;

    @Value("${app.attendance.work-end}")
    private String workEnd;

    @Value("${app.attendance.late-grace-minutes}")
    private long lateGraceMinutes;

    /**
     * 当日第一次刷脸记为签到，之后刷脸记为签退
     */
    public AttendanceRecord checkin(Long userId, BigDecimal similarity) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        AttendanceRecord record = recordMapper.selectOne(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getUserId, userId)
                .eq(AttendanceRecord::getWorkDate, today));

        if (record == null) {
            record = new AttendanceRecord();
            record.setUserId(userId);
            record.setWorkDate(today);
            record.setCheckInTime(now);
            record.setSource("FACE");
            record.setSimilarity(similarity);
            record.setStatus(isLate(now.toLocalTime()) ? "LATE" : "NORMAL");
            recordMapper.insert(record);
        } else {
            record.setCheckOutTime(now);
            String status = judge(record.getCheckInTime(), now);
            record.setStatus(status);
            recordMapper.updateById(record);
        }
        return record;
    }

    /**
     * 补卡：由人事管理员在后台补录，来源标记 MANUAL
     */
    public void manualFix(Long userId, LocalDate date, LocalDateTime time, String type) {
        AttendanceRecord record = recordMapper.selectOne(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getUserId, userId)
                .eq(AttendanceRecord::getWorkDate, date));
        if (record == null) {
            record = new AttendanceRecord();
            record.setUserId(userId);
            record.setWorkDate(date);
        }
        if ("IN".equalsIgnoreCase(type)) {
            record.setCheckInTime(time);
        } else {
            record.setCheckOutTime(time);
        }
        record.setSource("MANUAL");
        record.setStatus(judge(record.getCheckInTime(), record.getCheckOutTime()));
        if (record.getId() == null) {
            recordMapper.insert(record);
        } else {
            recordMapper.updateById(record);
        }
    }

    /** 个人月度记录 */
    public List<AttendanceRecord> myRecords(Long userId, String month) {
        YearMonth ym = month == null ? YearMonth.now() : YearMonth.parse(month);
        return recordMapper.selectList(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getUserId, userId)
                .ge(AttendanceRecord::getWorkDate, ym.atDay(1))
                .le(AttendanceRecord::getWorkDate, ym.atEndOfMonth())
                .orderByDesc(AttendanceRecord::getWorkDate));
    }

    /**
     * 月度统计：按人汇总出勤天数、迟到次数、早退次数、缺卡次数
     */
    public List<Map<String, Object>> report(String month, Long deptId) {
        YearMonth ym = month == null ? YearMonth.now() : YearMonth.parse(month);

        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "employee").eq(SysUser::getStatus, 1);
        if (deptId != null) {
            userWrapper.eq(SysUser::getDeptId, deptId);
        }
        List<SysUser> users = userMapper.selectList(userWrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            List<AttendanceRecord> records = recordMapper.selectList(new LambdaQueryWrapper<AttendanceRecord>()
                    .eq(AttendanceRecord::getUserId, user.getId())
                    .ge(AttendanceRecord::getWorkDate, ym.atDay(1))
                    .le(AttendanceRecord::getWorkDate, ym.atEndOfMonth()));

            int days = records.size();
            int late = 0, early = 0, miss = 0, normal = 0;
            for (AttendanceRecord r : records) {
                String st = r.getStatus() == null ? "NORMAL" : r.getStatus();
                switch (st) {
                    case "LATE" -> late++;
                    case "EARLY" -> early++;
                    case "LATE_EARLY" -> { late++; early++; }
                    case "MISS" -> miss++;
                    default -> normal++;
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", user.getId());
            row.put("realName", user.getRealName());
            row.put("days", days);
            row.put("normal", normal);
            row.put("late", late);
            row.put("early", early);
            row.put("miss", miss);
            result.add(row);
        }
        return result;
    }

    private boolean isLate(LocalTime checkIn) {
        LocalTime start = LocalTime.parse(workStart).plusMinutes(lateGraceMinutes);
        return checkIn.isAfter(start);
    }

    private boolean isEarly(LocalTime checkOut) {
        return checkOut.isBefore(LocalTime.parse(workEnd));
    }

    /** 综合判定当日状态 */
    private String judge(LocalDateTime checkIn, LocalDateTime checkOut) {
        boolean late = checkIn != null && isLate(checkIn.toLocalTime());
        boolean early = checkOut != null && isEarly(checkOut.toLocalTime());
        if (late && early) {
            return "LATE_EARLY";
        }
        if (late) {
            return "LATE";
        }
        if (early) {
            return "EARLY";
        }
        return checkIn == null || checkOut == null ? "MISS" : "NORMAL";
    }
}
