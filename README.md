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
- 后端启动时自动初始化默认账号

### 房态看板
- 网格展示所有房间状态
- **绿色**表示空房，**蓝色**表示已入住
- 已入住房间显示住客姓名和离店日期
- 顶部统计空房数量和住房数量
- 点击空房办理入住
- 点击住房办理退房

### 入住功能
- 填写住客姓名、手机号、入住天数
- 自动计算离店日期和总费用
- 确认后房间状态变为已入住
- 自动生成订单记录

### 退房功能
- 显示房间信息、住客信息、入住天数、总费用
- 确认后房间状态变为空房
- 自动完成订单记录

### 历史订单查询（新增）
- 查看所有历史订单记录
- 支持按房间号或住客姓名搜索
- 显示订单状态（在住/已退房）
- 显示总费用和创建时间
- 管理员和前台都可访问

### 房间设置（管理员专属）
- 增删房间
- 修改房间基础房价
- 普通前台账号看不到此入口

## 默认账号

后端启动时会自动初始化以下账号到数据库：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 前台接待 | reception | 123456 |

## 运行步骤

### 1. 环境准备

确保已安装：
- **JDK 17+** (Spring Boot 3.2 需要 Java 17 或更高版本)
- **MySQL 8.0+**
- **Node.js 16+** (用于前端)

### 2. 准备数据库

在 MySQL 中创建数据库：

```sql
CREATE DATABASE hotel_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

如果数据库用户名或密码不是 `root/123456`，请修改 `backend/src/main/resources/application.properties` 文件中的数据库配置：

```properties
spring.datasource.username=你的用户名
spring.datasource.password=你的密码
```

### 3. 启动后端

**Windows 环境（推荐，无需安装 Maven）：**

```cmd
cd backend

# 使用 Maven Wrapper 启动（自动下载 Maven，无需全局安装）
mvnw.cmd spring-boot:run
```

**如果已安装 Maven：**

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

**首次启动时会自动：**
- 创建数据库表（users, rooms, orders）
- 初始化 2 个默认用户（admin 和 reception）
- 初始化 10 个示例房间（101-105, 201-205）

### 4. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:3000` 启动。

### 5. 访问系统

打开浏览器访问 `http://localhost:3000`，使用默认账号登录即可。

## 项目结构

```
0503-6/
├── backend/                         # 后端项目（Spring Boot）
│   ├── .mvn/wrapper/               # Maven Wrapper 配置
│   ├── src/main/java/com/hotel/management/
│   │   ├── config/                 # 配置类
│   │   │   ├── DataInitializer.java    # 数据初始化（自动创建默认用户和房间）
│   │   │   ├── GlobalExceptionHandler.java  # 全局异常处理
│   │   │   └── SecurityConfig.java     # 安全配置（CORS、权限控制）
│   │   ├── controller/             # 控制器
│   │   │   ├── AuthController.java     # 认证接口
│   │   │   ├── OrderController.java    # 订单接口（新增）
│   │   │   └── RoomController.java     # 房间接口
│   │   ├── dto/                    # 数据传输对象
│   │   ├── entity/                 # 实体类
│   │   │   ├── Order.java              # 订单实体（新增）
│   │   │   ├── Room.java
│   │   │   └── User.java
│   │   ├── repository/             # 数据访问层
│   │   ├── security/               # 安全相关
│   │   │   ├── JwtAuthenticationFilter.java  # JWT 认证过滤器
│   │   │   └── JwtService.java          # JWT 服务
│   │   └── service/                # 业务逻辑层
│   │       └── impl/
│   ├── src/main/resources/
│   │   └── application.properties  # 应用配置
│   ├── mvnw.cmd                    # Maven Wrapper Windows 脚本（新增）
│   └── pom.xml                     # Maven 配置
├── frontend/                        # 前端项目（Vue 3）
│   ├── src/
│   │   ├── router/                 # 路由配置
│   │   │   └── index.js
│   │   ├── utils/                  # 工具类
│   │   │   └── request.js          # Axios 封装（自动携带 Token，新增）
│   │   ├── views/                  # 页面组件
│   │   │   ├── Login.vue           # 登录页
│   │   │   ├── Dashboard.vue       # 房态看板
│   │   │   ├── Orders.vue          # 历史订单（新增）
│   │   │   └── Rooms.vue           # 房间设置
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js              # Vite 配置（含代理）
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

### 订单接口（新增）
- `GET /api/orders` - 获取所有订单（支持 keyword 参数搜索）
- `GET /api/orders/{id}` - 获取单个订单

## 修复记录（2026-05-03）

1. **添加 Maven Wrapper**
   - 新增 `mvnw.cmd` 脚本，Windows 环境无需全局安装 Maven 即可运行
   - 新增 `.mvn/wrapper/maven-wrapper.properties` 配置

2. **修复安全配置**
   - 添加 `@EnableMethodSecurity` 注解，启用方法级安全
   - 确保 `@PreAuthorize` 注解正常工作

3. **添加全局异常处理**
   - 新增 `GlobalExceptionHandler.java`
   - 统一处理运行时异常、认证异常、权限异常

4. **修复前端请求**
   - 新增 `utils/request.js` 封装 Axios
   - 自动携带 JWT Token
   - 统一处理响应和错误
   - 所有页面组件改用封装后的 request

5. **新增历史订单功能**
   - 后端：新增 `Order` 实体、`OrderRepository`、`OrderService`、`OrderController`
   - 入住时自动创建订单，退房时自动完成订单
   - 前端：新增 `Orders.vue` 订单列表页面
   - 支持按房间号或住客姓名搜索
   - 路由添加 `/orders` 路径

6. **跨域配置**
   - 后端 `SecurityConfig` 已配置 CORS，允许 `http://localhost:3000` 访问
   - 前端 Vite 配置代理，`/api` 请求自动转发到 `http://localhost:8080`

## 常见问题

### Q1: 后端启动报错 "java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver"
A: 确保 MySQL 驱动已在 `pom.xml` 中配置，首次运行会自动下载依赖。

### Q2: 前端访问后端接口跨域
A: 已配置两种方案：
1. 前端 Vite 代理（开发环境）：`/api` 自动转发到后端
2. 后端 CORS 配置：允许 `http://localhost:3000` 直接访问

### Q3: 登录提示 "用户名或密码错误"
A: 确保：
1. 数据库已创建 `hotel_management`
2. 后端已成功启动并完成数据初始化
3. 使用正确的账号密码：admin/admin123 或 reception/123456

### Q4: Maven Wrapper 下载慢
A: 可以手动下载 Maven 并配置环境变量，然后使用 `mvn` 命令代替 `mvnw.cmd`。
