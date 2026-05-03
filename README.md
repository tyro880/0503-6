# 小旅馆房态管理系统

一个简单的小旅馆房态管理系统，用于管理十几间客房的入住退房。

## 技术栈

- **前端**: Vue 3 + Vite + Element Plus + Vue Router + Axios
- **后端**: Spring Boot 3.2 + Spring Security + JPA + JWT
- **数据库**: MySQL

## 功能特性

### 登录功能
- 支持管理员和前台接待员两种角色登录
- 密码使用 BCrypt 加密存储
- 使用 JWT 进行身份认证

### 房态看板
- 网格展示所有房间状态
- 绿色表示空房，蓝色表示已入住
- 已入住房间显示住客姓名和离店日期
- 顶部统计空房数量和住房数量
- 点击空房办理入住
- 点击住房办理退房

### 入住功能
- 填写住客姓名、手机号、入住天数
- 自动计算离店日期和总费用
- 确认后房间状态变为已入住

### 退房功能
- 显示房间信息、住客信息、入住天数、总费用
- 确认后房间状态变为空房

### 房间设置（管理员专属）
- 增删房间
- 修改房间基础房价
- 普通前台账号看不到此入口

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 前台接待 | reception | 123456 |

## 运行步骤

### 1. 准备数据库

在 MySQL 中创建数据库：

```sql
CREATE DATABASE hotel_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

如果数据库用户名或密码不是 `root/123456`，请修改 `backend/src/main/resources/application.properties` 文件中的数据库配置：

```properties
spring.datasource.username=你的用户名
spring.datasource.password=你的密码
```

### 2. 启动后端

```bash
cd backend

# 使用 Maven 启动（需要安装 Maven）
mvn spring-boot:run

# 或者先打包再运行
mvn clean package
java -jar target/hotel-management-0.0.1-SNAPSHOT.jar
```

后端服务将在 `http://localhost:8080` 启动。

首次启动时会自动创建数据库表，并初始化：
- 2 个默认用户（admin 和 reception）
- 10 个示例房间（101-105, 201-205）

### 3. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:3000` 启动。

### 4. 访问系统

打开浏览器访问 `http://localhost:3000`，使用默认账号登录即可。

## 项目结构

```
0503-6/
├── backend/                    # 后端项目
│   ├── src/main/java/com/hotel/management/
│   │   ├── config/            # 配置类（安全配置、数据初始化）
│   │   ├── controller/        # 控制器（认证、房间管理）
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类（用户、房间）
│   │   ├── repository/        # 数据访问层
│   │   ├── security/          # 安全相关（JWT 服务、过滤器）
│   │   └── service/           # 业务逻辑层
│   ├── src/main/resources/
│   │   └── application.properties  # 应用配置
│   └── pom.xml                # Maven 配置
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── router/            # 路由配置
│   │   ├── views/             # 页面组件
│   │   │   ├── Login.vue      # 登录页
│   │   │   ├── Dashboard.vue  # 房态看板
│   │   │   └── Rooms.vue      # 房间设置
│   │   ├── App.vue            # 根组件
│   │   └── main.js            # 入口文件
│   ├── index.html
│   ├── vite.config.js         # Vite 配置
│   └── package.json
└── README.md
```

## API 接口

### 认证接口
- `POST /api/auth/login` - 用户登录

### 房间接口
- `GET /api/rooms` - 获取所有房间
- `GET /api/rooms/{id}` - 获取单个房间
- `POST /api/rooms` - 创建房间（管理员）
- `PUT /api/rooms/{id}` - 修改房间房价（管理员）
- `DELETE /api/rooms/{id}` - 删除房间（管理员）
- `POST /api/rooms/{id}/check-in` - 办理入住
- `POST /api/rooms/{id}/check-out` - 办理退房
