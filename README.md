# 基于人脸识别的运动俱乐部管理系统

基于 Spring Boot + Vue 3 + Python FastAPI 的运动俱乐部管理系统，集成人脸识别实现会员签到与注册。

## 技术栈

| 模块 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2.5 / Spring Security / Spring Data JPA / MySQL |
| 前端 | Vue 3 / Element Plus / Pinia / Vue Router / ECharts |
| 人脸识别 | Python FastAPI / face-recognition / OpenCV |
| 认证 | JWT (jjwt 0.12.5) |
| API文档 | Knife4j (OpenAPI 3) |

## 项目结构

```
├── club-backend/          # Spring Boot 后端
│   ├── src/main/java/com/club/
│   │   ├── controller/    # REST 控制器
│   │   ├── service/       # 业务逻辑
│   │   ├── entity/        # JPA 实体
│   │   ├── repository/    # 数据访问层
│   │   ├── security/      # JWT 认证
│   │   └── config/        # 系统配置
│   └── src/main/resources/application-example.yml
├── club-frontend/         # Vue 3 前端
│   └── src/
│       ├── views/         # 页面组件
│       ├── components/    # 公共组件
│       ├── api/           # API 请求
│       ├── stores/        # Pinia 状态管理
│       └── router/        # 路由配置
├── face-service/          # Python 人脸识别服务
│   ├── services/          # 识别引擎
│   ├── routers/           # API 路由
│   └── models/            # 数据模型
├── docs/                  # 数据库脚本
└── 论文_基于人脸识别的运动俱乐部管理系统的设计与实现.md
```

## 功能模块

- **会员管理** - 会员 CRUD、详情查看
- **人脸注册** - 摄像头采集人脸并注册
- **人脸签到** - 基于人脸识别的签到签退
- **活动管理** - 运动活动的创建与管理
- **场馆管理** - 场地信息维护
- **智能推荐** - 运动推荐
- **数据统计** - ECharts 可视化仪表盘
- **用户管理** - 系统用户与角色管理（管理员）
- **操作日志** - 系统操作审计（管理员）

## 快速开始

### 环境要求

- Java 21+
- Node.js 18+
- Python 3.10+
- MySQL 8.0+

### 1. 数据库

```bash
mysql -u root -p < docs/database.sql
mysql -u root -p < docs/sample-data.sql
```

### 2. 后端

```bash
cd club-backend
cp src/main/resources/application-example.yml src/main/resources/application.yml
# 编辑 application.yml 填入数据库密码和 JWT 密钥
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`，API文档 `http://localhost:8080/swagger-ui.html`。

### 3. 人脸识别服务

```bash
cd face-service
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```

服务运行在 `http://localhost:8000`。

### 4. 前端

```bash
cd club-frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`。

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user | user123 |

## 许可证

本项目为课程设计项目，仅供学习参考。
