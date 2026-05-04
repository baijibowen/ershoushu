# 校园二手书交易与捐献平台

基于 Spring Boot + Vue 3 的全栈校园二手书交易与捐献平台。

## 技术栈

### 后端
- Java 11 + Spring Boot 2.7.18
- Spring Security + JWT 认证
- Spring Data JPA / Hibernate
- MySQL 8.0
- Maven

### 前端
- Vue 3 + TypeScript
- Vite 4
- Element Plus
- Pinia 状态管理
- Vue Router 4
- Axios

## 项目结构

```
ershoushu/
├── backend/                    # 后端 Spring Boot 项目
│   ├── db/init.sql             # 数据库初始化脚本
│   ├── pom.xml                 # Maven 配置
│   └── src/main/
│       ├── java/com/campus/booktrade/
│       │   ├── CampusBookTradeApplication.java
│       │   ├── config/         # 配置类（Security, JWT, WebMvc）
│       │   ├── controller/     # REST 控制器
│       │   ├── dto/            # 数据传输对象
│       │   ├── entity/         # JPA 实体类
│       │   ├── exception/      # 全局异常处理
│       │   ├── repository/     # 数据访问层
│       │   ├── service/        # 业务逻辑层
│       │   └── utils/          # 工具类（JWT）
│       └── resources/
│           └── application.yml # 应用配置
├── frontend/                   # 前端 Vue 3 项目
│   ├── index.html
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── src/
│       ├── api/                # API 接口封装
│       ├── layouts/            # 布局组件
│       ├── router/             # 路由配置
│       ├── stores/             # Pinia Store
│       ├── styles/             # 全局样式
│       ├── utils/              # 工具函数
│       └── views/              # 页面组件
│           ├── admin/          # 管理员后台页面
│           └── profile/        # 个人中心页面
└── README.md
```

## 快速开始

### 环境要求
- Java 11+
- Node.js 16+
- MySQL 8.0+
- Maven 3.6+

### 1. 初始化数据库

```sql
-- 登录 MySQL 后执行
source backend/db/init.sql;
```

或手动创建数据库并执行 `backend/db/init.sql` 脚本。

### 2. 启动后端

```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库连接信息
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，已配置代理自动转发 `/api` 请求到后端。

### 4. 默认账号

| 角色 | 学号 | 密码 |
|------|------|------|
| 管理员 | admin | 123456 |
| 普通用户 | 2021001 | 123456 |
| 普通用户 | 2021002 | 123456 |

> 注意：init.sql 中的密码为 BCrypt 加密后的 `123456`。如果 JPA ddl-auto=update 自动建表，需手动注册管理员账号或执行 init.sql 插入数据。

## 功能模块

### 用户端
- **注册与登录**：学号注册登录，JWT Token 认证
- **书籍发布**：发布售卖/捐献书籍，支持多图上传
- **书籍搜索**：按书名/作者/ISBN 模糊搜索，价格区间/新旧程度筛选
- **书籍详情**：查看详情、卖家信息、留言沟通
- **购买流程**：下单 → 模拟支付 → 确认收货/取消
- **捐献流程**：发布捐献 → 管理员审核 → 审核通过奖励5元余额
- **余额管理**：查看余额/交易明细，模拟充值

### 管理员端
- **仪表盘**：用户数、书籍数、订单数、平台余额统计
- **用户管理**：查看/搜索用户，禁用/启用账号
- **书籍管理**：查看所有书籍，删除违规书籍
- **捐献审核**：审核捐献申请（通过/拒绝）
- **订单管理**：查看所有订单，强制退款/完成
- **平台余额**：查看平台总余额和收支记录

## API 概览

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/me` | GET | 获取当前用户 |
| `/api/books` | GET | 搜索书籍列表 |
| `/api/books` | POST | 发布书籍 |
| `/api/books/{id}` | GET | 书籍详情 |
| `/api/books/my` | GET | 我的书籍 |
| `/api/orders` | POST | 创建订单 |
| `/api/orders/buyer` | GET | 买家订单 |
| `/api/orders/seller` | GET | 卖家订单 |
| `/api/messages` | POST | 发送留言 |
| `/api/donations/audit` | POST | 审核捐献 |
| `/api/transactions/recharge` | POST | 余额充值 |
| `/api/upload` | POST | 文件上传 |

## 配置说明

### 后端配置 (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_book_trade?useSSL=false&serverTimezone=Asia/Shanghai
    username: root          # 修改为你的数据库用户名
    password: root          # 修改为你的数据库密码
jwt:
  secret: your-secret-key   # 建议修改为更安全的密钥
  expiration: 86400000      # Token 有效期（毫秒），默认24小时
upload:
  path: ./static/upload/    # 文件上传目录
```

### 前端代理配置 (vite.config.ts)

前端已配置开发代理，将 `/api` 和 `/upload` 请求转发到后端 `http://localhost:8080`。
