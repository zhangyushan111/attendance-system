# 基于 Docker 和人脸识别的企业考勤签到系统

本科毕业设计配套工程代码（电子科技大学成都学院，题目：基于Docker和人脸识别的企业考勤签到系统设计与实现）。

技术栈与开题报告一致：**Vue3 + Element Plus / Spring Boot 3 + MyBatis-Plus + MySQL 8 / Python Flask 人脸识别服务 / Docker Compose 一键部署**。

---

## 一、目录结构

```
attendance-system
├── backend                 # Spring Boot 后端
│   ├── src/main/java/com/attendance
│   │   ├── common          # 统一返回、业务异常、全局异常
│   │   ├── config          # JWT、登录拦截、跨域
│   │   ├── controller      # 认证、人脸、考勤、申请审批、管理
│   │   ├── entity          # 用户、部门、人脸、考勤记录、申请单
│   │   ├── mapper          # MyBatis-Plus Mapper
│   │   └── service         # 登录、人脸、考勤判定、审批
│   ├── src/main/resources/application.yml
│   ├── pom.xml
│   └── Dockerfile
├── frontend                # Vue3 前端
│   ├── src/api             # 接口封装
│   ├── src/router          # 路由与角色拦截
│   ├── src/store           # 登录状态
│   ├── src/components      # 摄像头组件
│   ├── src/views           # 页面（打卡/人脸录入/记录/申请/审批/报表/管理）
│   ├── nginx.conf
│   └── Dockerfile
├── face-service            # Python 人脸识别微服务
│   ├── app.py              # /api/face/extract、/api/face/compare
│   ├── requirements.txt
│   └── Dockerfile
├── sql/schema.sql          # 建库建表脚本（容器首次启动自动执行）
└── docker-compose.yml      # 一键部署编排
```

---

## 二、功能与开题报告的对应关系

| 开题报告要求 | 代码落点 |
| --- | --- |
| 员工与部门管理 | `AdminController` 用户/部门接口 + `views/Manage.vue` |
| 人脸录入与审核 | `FaceService.register` + `views/FaceRegister.vue`；审核在 `Manage.vue` 人脸审核页签 |
| 刷脸打卡（1:N 比对） | `FaceService.verify` → `face-service /api/face/compare` |
| 签到/签退与迟到早退判定 | `AttendanceService.checkin`、`judge`（09:00 上班、18:00 下班、宽限 10 分钟，可在 `application.yml` 改） |
| 请假/加班/补卡与审批 | `LeaveService` + `views/Leave.vue`、`views/Approve.vue` |
| 月度考勤报表与统计 | `AttendanceService.report` + `views/Report.vue` |
| 角色权限隔离 | JWT 中带 role，`AuthInterceptor` 校验，前端路由 `meta.roles` 控制菜单 |
| Docker 一键部署 | `docker-compose.yml`、各服务 `Dockerfile` |

### 尚未落地、留作扩展的部分（论文中需如实说明）
- **活体检测**：当前只做"人脸比对"，防照片/翻拍需在 `face-service` 中接入活体模型（如静默活体、眨眼检测），接口位置已在 `compare` 前预留。
- **大模型助手**：开题报告列为增强功能，可在 `backend` 中新增 `LlmController` 调用开放接口，不影响主流程。
- **GPS 电子围栏**：需前端获取定位，`AttendanceRecord` 增加经纬度字段后启用。

---

## 三、本地开发运行

### 1. 数据库
```sql
-- 本机 MySQL 执行
source sql/schema.sql
```

### 2. 人脸服务
```bash
cd face-service
pip install -r requirements.txt
python app.py          # 监听 5000
```

### 3. 后端
```bash
cd backend
mvn spring-boot:run     # 监听 8080
```

### 4. 前端
```bash
cd frontend
npm install
npm run dev             # 监听 5173，/api 已代理到 8080
```

### 5. 初始化管理员账号（首次必做）
```bash
curl -X POST http://localhost:8080/api/auth/init-admin \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```
之后用 admin 登录，在"员工与组织"页新增部门与员工（新账号默认密码 `123456`）。

> 说明：密码使用 BCrypt 加密存储，SQL 脚本中不预置明文密码，避免把弱口令散落在脚本里。

---

## 四、Docker Compose 一键部署

```bash
docker compose up -d --build
```

启动顺序：MySQL（健康检查通过）→ 后端 → 人脸服务 / 前端。访问 `http://服务器IP`（前端 80 端口）。

- 前端 `nginx.conf` 把 `/api` 反向代理到 `backend:8080`，故浏览器端无需配置接口地址。
- 后端通过环境变量覆盖数据库与人脸服务地址（compose 中已配置）。
- 首次部署后仍需调用一次 `init-admin` 初始化管理员。

---

## 五、主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/login` | 登录，返回 JWT 与角色 |
| POST | `/api/auth/init-admin` | 初始化管理员 |
| POST | `/api/face/register` | 提交人脸，等待审核 |
| POST | `/api/face/checkin` | 刷脸签到/签退，返回相似度 |
| GET | `/api/attendance/my` | 个人月度考勤 |
| GET | `/api/attendance/report` | 部门/全员月度统计 |
| POST | `/api/attendance/fix` | 人事补卡 |
| POST | `/api/leave` | 提交请假/加班/补卡申请 |
| GET | `/api/leave/pending` | 主管查看本部门申请 |
| POST | `/api/leave/{id}/approve` | 审批 |
| GET/POST | `/api/admin/user`、`/api/admin/dept` | 员工、部门管理 |
| GET/POST | `/api/admin/face/pending`、`/api/admin/face/{id}/audit` | 人脸审核 |

统一返回：`{ "code": 0, "msg": "success", "data": ... }`。

---

## 六、论文可用的测试与实验建议

1. **识别准确率**：采集 10~20 名同学各 5 张正脸、3 张侧脸照片，按 `app.face.threshold`（默认 0.60）统计首位命中率；结果写入第 2 条预期目标。
2. **单次打卡耗时**：在后端 `FaceController#checkin` 前后打时间戳，统计 100 次平均响应；4 核 8G CPU 环境下预期 0.8~1.5s。
3. **并发打卡**：用 JMeter 以 30 人次/分钟的速率压测 `/api/face/checkin`，记录成功率与 P95 响应时间。
4. **防作弊**：用打印照片、手机翻拍各 20 次，记录被拒绝比例；当前版本只做身份比对，如未接入活体需在论文中如实说明拦截率来源。
