package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人脸信息表：保存人脸特征向量，特征由 Python 人脸服务提取
 */
@Data
@TableName("face_info")
public class FaceInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 128 维特征向量，以 JSON 数组字符串保存 */
    private String feature;

    /** 0 待审核，1 已通过，2 已驳回 */
    private Integer status;

    private String remark;

    private LocalDateTime createTime;
}
