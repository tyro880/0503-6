# 小旅馆房态管理系统

一个简单的小旅馆房态管理系统，用于管理十几间客房的入住退房。

## ⚡ 快速启动（Windows 推荐）

直接双击以下两个脚本文件即可启动（无需记住命令）：

| 脚本 | 功能 | 端口 |
|------|------|------|
| `启动后端.bat` | 启动 Spring Boot 后端服务 | 8080 |
| `启动前端.bat` | 启动 Vue 3 前端开发服务器 | 3000 |

**启动顺序：先启动后端，再启动前端**

---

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

### 历史订单查询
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

## 项目结构

```
0503-6/
├── 启动后端.bat              # Windows 一键启动后端脚本
├── 启动前端.bat              # Windows 一键启动前端脚本
├── backend/                  # 后端项目（Spring Boot）
│   ├── .mvn/wrapper/        # Maven Wrapper 配置（无需安装 Maven）
│   ├── src/main/java/com/hotel/management/
│   │   ├── config/          # 配置类
│   │   ├── controller/      # 控制器
│   │   ├── dto/             # 数据传输对象
│   │   ├── entity/          # 实体类（User、Room、Order）
│   │   ├── repository/      # 数据访问层
│   │   ├── security/        # 安全相关（JWT）
│   │   └── service/         # 业务逻辑层
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── mvnw.cmd              # Maven Wrapper Windows 脚本
│   └── pom.xml
├── frontend/                 # 前端项目（Vue 3）
│   ├── src/
│   │   ├── router/          # 路由配置
│   │   ├── utils/           # 工具类（Axios 封装）
│   │   ├── views/           # 页面组件
│   │   │   ├── Login.vue    # 登录页
│   │   │   ├── Dashboard.vue # 房态看板
│   │   │   ├── Orders.vue   # 历史订单
│   │   │   └── Rooms.vue    # 房间设置
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js       # Vite 配置（含代理）
│   └── package.json
└── README.md
```

## 详细运行步骤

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

如果数据库用户名或密码不是 `root/123456`，请修改 `backend/src/main/resources/application.properties` 文件：

```properties
spring.datasource.username=你的用户名
spring.datasource.password=你的密码
```

### 3. 启动后端

**方式一：双击脚本（Windows 推荐）**
- 直接双击 `启动后端.bat` 文件

**方式二：命令行启动**

打开命令行，进入 **backend 目录** 执行：

```cmd
# Windows 命令行（无需安装 Maven）
cd backend
mvnw.cmd spring-boot:run
```

**首次启动时会自动：**
- 创建数据库表（users, rooms, orders）
- 初始化默认用户：admin/admin123 和 reception/123456
- 初始化 10 个示例房间（101-105, 201-205）

后端服务启动成功后，访问 `http://localhost:8080` 确认端口正常。

### 4. 启动前端

**方式一：双击脚本（Windows 推荐）**
- 直接双击 `启动前端.bat` 文件

**方式二：命令行启动**

打开命令行，进入 **frontend 目录** 执行：

```cmd
cd frontend

# 安装依赖（首次需要）
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:3000` 启动。

### 5. 访问系统

打开浏览器访问 `http://localhost:3000`，使用默认账号登录即可：

- **管理员账号**：admin / admin123（可看到"房间设置"入口）
- **前台账号**：reception / 123456（只能看房态和订单）

## API 接口

### 认证接口
- `POST /api/auth/login` - 用户登录

### 房间接口
- `GET /api/rooms` - 获取所有房间
- `POST /api/rooms` - 创建房间（管理员）
- `PUT /api/rooms/{id}` - 修改房间房价（管理员）
- `DELETE /api/rooms/{id}` - 删除房间（管理员）
- `POST /api/rooms/{id}/check-in` - 办理入住
- `POST /api/rooms/{id}/check-out` - 办理退房

### 订单接口
- `GET /api/orders` - 获取所有订单（支持 keyword 参数搜索）

## 配置说明

### 后端 CORS 跨域配置

`backend/src/main/java/com/hotel/management/config/SecurityConfig.java` 已配置：

```java
configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
configuration.setAllowCredentials(true);
```

### 前端代理配置

`frontend/vite.config.js` 已配置代理：

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

### 数据持久化

所有数据存储在 MySQL 数据库 `hotel_management` 中：
- `users` 表：存储用户账号
- `rooms` 表：存储房间信息和状态
- `orders` 表：存储历史订单

刷新页面或重启服务，数据不会丢失。

## 常见问题

### Q1: 后端启动报错 "JAVA_HOME not found"
A: 请确保已安装 JDK 17 或更高版本，并配置了 JAVA_HOME 环境变量。

### Q2: 后端启动报错 "无法连接到数据库"
A: 请确保：
1. MySQL 服务已启动
2. 已创建数据库 `hotel_management`
3. `application.properties` 中的数据库用户名密码正确

### Q3: 前端访问后端接口跨域
A: 已配置两种方案：
1. 前端 Vite 代理：`/api` 自动转发到 `http://localhost:8080`
2. 后端 CORS 配置：允许 `http://localhost:3000` 直接访问

### Q4: 登录提示 "用户名或密码错误"
A: 确保：
1. 数据库已创建 `hotel_management`
2. 后端已成功启动并完成数据初始化
3. 使用正确的账号密码：
   - admin / admin123（管理员）
   - reception / 123456（前台）

### Q5: Maven Wrapper 下载慢
A: 可以手动安装 Maven 并配置环境变量，然后使用 `mvn` 命令：

```cmd
cd backend
mvn spring-boot:run
```

### Q6: 前端 npm install 慢
A: 使用国内镜像源：

```cmd
npm config set registry https://registry.npmmirror.com
npm install
```

## 版本记录

### v1.0.0 (2026-05-03)
- ✅ 完整的登录功能（管理员/前台两种角色）
- ✅ 房态看板（绿色空房、蓝色住房）
- ✅ 入住/退房功能
- ✅ 历史订单查询（支持搜索）
- ✅ 房间设置（管理员专属）
- ✅ Maven Wrapper（无需安装 Maven）
- ✅ CORS 跨域配置
- ✅ 数据持久化到 MySQL
- ✅ Windows 一键启动脚本
