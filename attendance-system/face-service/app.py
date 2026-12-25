"""
人脸识别微服务（Flask）
职责：提供两个最小接口
  1) POST /api/face/extract  入参 base64 图片，返回 128 维人脸特征
  2) POST /api/face/compare  入参 base64 图片 + 已存特征，返回相似度
引擎：face_recognition（基于 dlib 的 ResNet 人脸编码），CPU 即可运行，
     单张图检测+编码在普通 4 核机器上约 0.3~0.8s，满足开题报告"单次打卡≤2秒"的指标前提。
"""
import base64
import io
import json

from flask import Flask, jsonify, request
from PIL import Image

app = Flask(__name__)

try:
    import face_recognition
    import numpy as np
    ENGINE_READY = True
except Exception as e:  # 引擎未安装时服务仍可启动，接口返回明确原因
    ENGINE_READY = False
    ENGINE_ERROR = str(e)


def decode_image(image_base64: str) -> "Image.Image":
    """把前端传来的 base64（可能带 data:image 前缀）解码成 RGB 图片"""
    if image_base64.startswith("data:"):
        image_base64 = image_base64.split(",", 1)[1]
    raw = base64.b64decode(image_base64)
    image = Image.open(io.BytesIO(raw)).convert("RGB")
    # 限制最大边，避免大图拖慢 CPU 推理
    max_side = 1024
    if max(image.size) > max_side:
        ratio = max_side / max(image.size)
        image = image.resize((int(image.width * ratio), int(image.height * ratio)))
    return image


def encode_face(image: "Image.Image"):
    """返回第一张人脸的 128 维特征；未检测到人脸返回 None"""
    np_image = np.array(image)
    locations = face_recognition.face_locations(np_image, model="hog")
    if not locations:
        return None
    encodings = face_recognition.face_encodings(np_image, known_face_locations=locations[:1])
    if not encodings:
        return None
    return encodings[0]


@app.get("/health")
def health():
    return jsonify({"ok": True, "engine_ready": ENGINE_READY})


@app.post("/api/face/extract")
def extract():
    if not ENGINE_READY:
        return jsonify({"message": "人脸引擎未安装：" + ENGINE_ERROR}), 503
    body = request.get_json(silent=True) or {}
    image_base64 = body.get("image")
    if not image_base64:
        return jsonify({"message": "缺少 image 参数"}), 400

    try:
        image = decode_image(image_base64)
    except Exception:
        return jsonify({"message": "图片解码失败，请重新拍摄"}), 400

    feature = encode_face(image)
    if feature is None:
        return jsonify({"message": "未检测到人脸，请正对镜头重新拍摄"}), 422

    return jsonify({"feature": json.dumps(feature.tolist()), "message": "ok"})


@app.post("/api/face/compare")
def compare():
    if not ENGINE_READY:
        return jsonify({"message": "人脸引擎未安装：" + ENGINE_ERROR}), 503
    body = request.get_json(silent=True) or {}
    image_base64 = body.get("image")
    feature_json = body.get("feature")
    if not image_base64 or not feature_json:
        return jsonify({"message": "缺少 image 或 feature 参数"}), 400

    try:
        image = decode_image(image_base64)
        known = np.array(json.loads(feature_json), dtype=np.float64)
    except Exception:
        return jsonify({"message": "图片或特征数据格式错误"}), 400

    probe = encode_face(image)
    if probe is None:
        return jsonify({"message": "未检测到人脸，请正对镜头重新拍摄"}), 422

    # 用欧氏距离换算相似度：distance 越小越像，similarity = 1 - distance
    distance = float(np.linalg.norm(probe - known))
    similarity = max(0.0, min(1.0, 1.0 - distance))
    return jsonify({
        "similarity": round(similarity, 4),
        "matched": bool(distance <= 0.6),
        "message": "ok"
    })


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
