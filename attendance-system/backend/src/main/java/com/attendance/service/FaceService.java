package com.attendance.service;

import com.attendance.common.BizException;
import com.attendance.entity.FaceInfo;
import com.attendance.entity.SysUser;
import com.attendance.mapper.FaceInfoMapper;
import com.attendance.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 人脸业务：调用 Python 人脸识别微服务完成特征提取与比对
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FaceService {

    private final FaceInfoMapper faceInfoMapper;
    private final SysUserMapper userMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.face.base-url}")
    private String faceServiceUrl;

    @Value("${app.face.threshold}")
    private double threshold;

    /** 人脸录入：提取特征并落库，等待人事审核 */
    public void register(Long userId, String imageBase64) {
        String feature = extractFeature(imageBase64);

        FaceInfo face = faceInfoMapper.selectOne(new LambdaQueryWrapper<FaceInfo>()
                .eq(FaceInfo::getUserId, userId).orderByDesc(FaceInfo::getId).last("limit 1"));
        if (face == null) {
            face = new FaceInfo();
            face.setUserId(userId);
            face.setCreateTime(LocalDateTime.now());
        }
        face.setFeature(feature);
        face.setStatus(0);
        face.setRemark(null);
        if (face.getId() == null) {
            faceInfoMapper.insert(face);
        } else {
            faceInfoMapper.updateById(face);
        }
    }

    /**
     * 人脸比对：返回相似度；低于阈值视为比对失败
     */
    public BigDecimal verify(Long userId, String imageBase64) {
        FaceInfo face = faceInfoMapper.selectOne(new LambdaQueryWrapper<FaceInfo>()
                .eq(FaceInfo::getUserId, userId).eq(FaceInfo::getStatus, 1).last("limit 1"));
        if (face == null) {
            throw new BizException("人脸信息未录入或未通过审核");
        }
        String feature = face.getFeature();

        Map<String, Object> body = Map.of("image", imageBase64, "feature", feature);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        CompareResp resp = restTemplate.postForObject(faceServiceUrl + "/api/face/compare", entity, CompareResp.class);
        if (resp == null || resp.getSimilarity() == null) {
            throw new BizException("人脸服务无响应，请稍后重试");
        }
        BigDecimal similarity = BigDecimal.valueOf(resp.getSimilarity());
        if (resp.getSimilarity() < threshold) {
            throw new BizException("人脸比对未通过，相似度 " + similarity.setScale(3, BigDecimal.ROUND_HALF_UP));
        }
        return similarity;
    }

    private String extractFeature(String imageBase64) {
        Map<String, Object> body = Map.of("image", imageBase64);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            FeatureResp resp = restTemplate.postForObject(faceServiceUrl + "/api/face/extract", entity, FeatureResp.class);
            if (resp == null || resp.getFeature() == null || resp.getFeature().isEmpty()) {
                throw new BizException("未从照片中检测到人脸，请重新拍摄");
            }
            return resp.getFeature();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用人脸服务失败", e);
            throw new BizException(503, "人脸服务不可用，请确认 face-service 已启动");
        }
    }

    // ---- 人脸服务返回结构 ----

    @Data
    public static class FeatureResp {
        private String feature;
        private String message;
    }

    @Data
    public static class CompareResp {
        private Double similarity;
        private Boolean matched;
        private String message;
    }
}
