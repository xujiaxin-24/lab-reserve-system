# 实验室预约审批系统（Lab Reserve）

基于 **Vue 3 + Spring Boot 3 + MySQL + RBAC + JWT** 的前后端分离 Web 系统。

> 温州理工学院《工业互联网应用系统后端技术》期末开放性考试（课程设计）

---

## 一、项目简介

**题目名称**：实验室预约审批系统

**解决问题**：高校实验室线下预约流程繁琐、审批不透明、资源利用率低。本系统将实验室/设备资源线上化，提供「学生提交预约 → 实验室管理员审批 → 完成」的完整流转，并通过 RBAC 权限模型对用户、角色、权限进行细粒度控制。

**目标用户**：
- 普通学生（提交预约、查看自己的预约）
- 实验室管理员（管理实验室与设备、审批预约）
- 超级管理员（用户管理、角色管理、权限分配）

---

## 二、信息表

| 姓名 | 学号 | 负责模块 | 主要文件/目录 |
| --- | --- | --- | --- |
| 徐佳鑫 | 24219111311 | 后端（认证/RBAC/业务/数据库） + 前端 | `lab-reserve-backend/src/main/java/com/lab/reserve/**`、`lab-reserve-frontend/src/**` |

---

## 三、技术栈

| 层级 | 技术 | 版本 |
| --- | --- | --- |
| 语言 | JDK | 17（本机 23 运行） |
| 后端框架 | Spring Boot | 3.2.5 |
| 安全框架 | Spring Security | 6.2（随 Boot） |
| 认证方式 | JWT (jjwt) | 0.12.5 |
| ORM | Spring Data JPA | 3.2.5 |
| 数据库 | MySQL | 8.4 |
| 接口文档 | SpringDoc OpenAPI (Swagger) | 2.5.0 |
| 前端框架 | Vue | 3.4 |
| 构建工具 | Vite | 5.2 |
| UI 库 | Element Plus | 2.7 |
| 状态管理 | Pinia | 2.1 |
| 路由 | Vue Router | 4.3 |
| 缓存 | 未使用（可选） | — |

---

## 四、系统架构

### 4.1 系统架构图

```mermaid
graph TB
    subgraph 浏览器
        FE[Vue3 前端<br/>Element Plus + Pinia + Router]
    end
    subgraph 后端 Spring Boot
        SEC[Spring Security<br/>JWT 过滤器 + 方法级权限]
        CTRL[Controller 接口层<br/>参数接收 + 返回]
        SVC[Service 业务层<br/>认证/RBAC/预约流转]
        REPO[Repository 数据层<br/>Spring Data JPA]
        GEX[全局异常处理<br/>统一返回 code/message/data]
    end
    subgraph 数据层
        DB[(MySQL 8.4<br/>9 张表)]
    end

    FE -->|HTTP + JWT| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> REPO
    REPO --> DB
    GEX -.-> CTRL
```

### 4.2 后端分层（包结构）

```
com.lab.reserve
├─ LabReserveApplication.java   启动类
├─ common/       ApiResponse（统一返回）、PageResult（分页）
├─ config/       SecurityConfig、OpenApiConfig、JacksonConfig
├─ controller/   AuthController、UserController、RoleController、
│                LabController、DeviceController、ReservationController
├─ dto/          LoginRequest、RegisterRequest、UserVO、LabRequest 等
├─ entity/       User、Role、Permission、UserRole、RolePermission、
│                Lab、Device、Reservation、ReservationDevice
├─ exception/    BusinessException、GlobalExceptionHandler
├─ repository/   各实体 JpaRepository
├─ security/     JwtUtil、JwtAuthFilter、CustomUserDetailsService、
│                PermissionService、CurrentUser、SecurityConfig
└─ service/      AuthService、UserService、RoleService、
                 LabService、DeviceService、ReservationService
```

**分层原则**：Controller 只做参数接收与返回；业务逻辑在 Service；数据访问在 Repository；对外只返回 DTO/VO，不直接返回数据库实体。

### 4.3 一次请求的完整流程（登录 → 携带 Token → 权限校验）

```mermaid
sequenceDiagram
    participant U as 浏览器(前端)
    participant S as Spring Security
    participant C as Controller
    participant DB as MySQL

    U->>C: POST /api/auth/login (用户名+密码)
    C->>DB: 按用户名查询用户
    DB-->>C: 用户(BCrypt密码哈希) + 角色 + 权限
    C->>C: BCrypt.matches 校验密码
    C-->>U: 返回 JWT Token + 角色/权限列表
    U->>U: 存储 Token 到 localStorage

    Note over U,S: 后续请求
    U->>S: GET /api/reservations (Header: Bearer Token)
    S->>S: JwtAuthFilter 解析并校验 Token
    S->>DB: 实时加载该用户角色/权限
    S->>S: @PreAuthorize 校验 hasAuthority
    alt 有权限
        S->>C: 放行到 Controller
        C-->>U: 200 {code,message,data}
    else 无权限
        S-->>U: 403 {code:403,message:无权限}
    end
```

---

## 五、RBAC 设计

### 5.1 角色列表

| 角色 | 角色编码 | 说明 |
| --- | --- | --- |
| 超级管理员 | ROLE_SUPER_ADMIN | 全部权限，用户/角色/权限管理 |
| 实验室管理员 | ROLE_LAB_ADMIN | 实验室/设备管理 + 预约审批 |
| 普通学生 | ROLE_STUDENT | 提交/查看/删除自己的预约 |

### 5.2 「角色 × 权限」矩阵

| 权限编码 | 超级管理员 | 实验室管理员 | 普通学生 |
| --- | :-: | :-: | :-: |
| user:list / user:manage | ✅ | — | — |
| role:list / role:manage | ✅ | — | — |
| perm:list | ✅ | — | — |
| lab:list | ✅ | ✅ | ✅ |
| lab:manage | ✅ | ✅ | — |
| device:list | ✅ | ✅ | ✅ |
| device:manage | ✅ | ✅ | — |
| reservation:create | ✅ | — | ✅ |
| reservation:list | ✅ | ✅ | ✅ |
| reservation:approve | ✅ | ✅ | — |
| reservation:delete | ✅ | — | ✅ |

### 5.3 权限校验在代码中的实现位置

| 位置 | 文件 | 说明 |
| --- | --- | --- |
| JWT 解析 | `security/JwtAuthFilter.java` | 从 `Authorization: Bearer` 解析并注入 SecurityContext |
| 用户加载 | `security/CustomUserDetailsService.java` | 查库组装角色编码 + 权限编码 |
| 权限查询 | `security/PermissionService.java` | 每次实时查库（权限修改后重新登录/刷新即生效） |
| 接口校验 | `controller/*.java` 的 `@PreAuthorize("hasAuthority('xxx')")` | 每个业务接口后端强制校验，无权限返回 403 |
| 数据归属 | `service/ReservationService.java` | 普通用户只能查看/删除自己的预约（防水平越权） |

---

## 六、数据库设计

### 6.1 ER 图

```mermaid
erDiagram
    sys_user ||--o{ sys_user_role : "拥有"
    sys_role ||--o{ sys_user_role : "被分配"
    sys_role ||--o{ sys_role_permission : "拥有"
    sys_permission ||--o{ sys_role_permission : "被分配"
    sys_user ||--o{ biz_reservation : "提交"
    biz_lab ||--o{ biz_reservation : "被预约"
    biz_lab ||--o{ biz_device : "包含"
    biz_reservation ||--o{ biz_reservation_device : "关联"
    biz_device ||--o{ biz_reservation_device : "被关联"

    sys_user {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar email
        varchar phone
        tinyint enabled
    }
    sys_role {
        bigint id PK
        varchar role_name
        varchar role_code UK
        varchar description
    }
    sys_permission {
        bigint id PK
        varchar perm_name
        varchar perm_code UK
        varchar perm_type
    }
    biz_lab {
        bigint id PK
        varchar lab_name UK
        varchar location
        int capacity
    }
    biz_device {
        bigint id PK
        bigint lab_id FK
        varchar device_name
        varchar status
    }
    biz_reservation {
        bigint id PK
        bigint user_id FK
        bigint lab_id FK
        varchar title
        datetime start_time
        datetime end_time
        varchar status
        bigint approver_id
    }
```

### 6.2 每张表用途说明（共 9 张）

| 表名 | 类型 | 用途 |
| --- | --- | --- |
| sys_user | RBAC | 系统用户（含 BCrypt 密码哈希） |
| sys_role | RBAC | 角色 |
| sys_permission | RBAC | 接口/操作级权限 |
| sys_user_role | RBAC | 用户-角色多对多关联 |
| sys_role_permission | RBAC | 角色-权限多对多关联 |
| biz_lab | 业务 | 实验室 |
| biz_device | 业务 | 设备（多对一关联实验室） |
| biz_reservation | 业务 | 预约单（含状态流转，多对一关联用户、实验室） |
| biz_reservation_device | 业务 | 预约-设备多对多关联 |

建表脚本：`lab-reserve-backend/src/main/resources/db/schema.sql`
种子数据：`lab-reserve-backend/src/main/resources/db/data.sql`

---

## 七、功能清单

| 角色 | 已实现功能 |
| --- | --- |
| 超级管理员 | 登录/退出、查看用户、用户增删改查、禁用启用、分配角色、角色增删改查、分配权限、实验室/设备管理、查看全部预约、审批预约 |
| 实验室管理员 | 登录/退出、实验室/设备管理、查看全部预约、审批预约（通过/驳回/完成） |
| 普通学生 | 注册/登录/退出、查看实验室与设备、提交预约、查看/删除自己的预约 |

**状态流转**：`PENDING(待审批) → APPROVED(已通过)/REJECTED(已驳回)`；`APPROVED → COMPLETED(已完成)`。非法跳转由后端拒绝（如对已通过的预约再次"通过"会返回 400）。

**已知问题/未完成**：前端未按权限动态隐藏已实现的细粒度按钮（后端已强制校验，前端仅做入口隐藏）；未引入 Redis 缓存（任务书标注为可选）。

---

## 八、接口文档

启动后端后访问 Swagger UI：<http://localhost:8080/swagger-ui.html>

### 接口列表（摘要）

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | /api/auth/login | 公开 | 登录 |
| POST | /api/auth/register | 公开 | 注册（默认 ROLE_STUDENT） |
| GET | /api/auth/me | 登录 | 当前用户角色/权限 |
| GET | /api/users | user:list | 用户分页查询 |
| POST | /api/users | user:manage | 新增用户 |
| PUT | /api/users/{id} | user:manage | 修改用户 |
| DELETE | /api/users/{id} | user:manage | 删除用户 |
| PUT | /api/users/{id}/enabled | user:manage | 禁用/启用 |
| GET | /api/roles | role:list | 角色列表 |
| POST | /api/roles | role:manage | 新增角色 |
| PUT | /api/roles/{id} | role:manage | 修改角色/分配权限 |
| DELETE | /api/roles/{id} | role:manage | 删除角色 |
| GET | /api/labs | lab:list | 实验室分页 |
| POST | /api/labs | lab:manage | 新增实验室 |
| PUT | /api/labs/{id} | lab:manage | 修改实验室 |
| DELETE | /api/labs/{id} | lab:manage | 删除实验室 |
| GET | /api/devices | device:list | 设备分页 |
| POST | /api/devices | device:manage | 新增设备 |
| PUT | /api/devices/{id} | device:manage | 修改设备 |
| DELETE | /api/devices/{id} | device:manage | 删除设备 |
| GET | /api/reservations | reservation:list | 预约分页 |
| POST | /api/reservations | reservation:create | 提交预约 |
| POST | /api/reservations/{id}/approve | reservation:approve | 审批（通过/驳回/完成） |
| DELETE | /api/reservations/{id} | reservation:delete | 删除预约 |

---

## 九、本地运行步骤

### 环境要求

- JDK 17+（本机为 23）
- Maven 3.6+（或 IDEA 内置 Maven）
- Node.js 18+
- MySQL 8.x

### 步骤

```bash
# 1. 建库（导入 schema 与种子数据）
mysql -u root -p --default-character-set=utf8mb4 < lab-reserve-backend/src/main/resources/db/schema.sql
mysql -u root -p --default-character-set=utf8mb4 lab_reserve < lab-reserve-backend/src/main/resources/db/data.sql
# 说明：schema.sql 内含 CREATE DATABASE lab_reserve

# 2. 修改数据库连接（如用户名密码不同）
#    编辑 lab-reserve-backend/src/main/resources/application.properties
#    spring.datasource.username / password

# 3. 启动后端（端口 8080）
cd lab-reserve-backend
mvn spring-boot:run
# 或：mvn package && java -jar target/lab-reserve-backend-1.0.0.jar

# 4. 启动前端（端口 5173，已配置 /api 代理到 8080）
cd lab-reserve-frontend
npm install
npm run dev

# 5. 访问 http://localhost:5173
```

> 15 分钟内可完成：建库 2 分钟 + 后端启动 1 分钟 + 前端 install/dev 3 分钟。

---

## 十、演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 超级管理员 | admin | admin123 |
| 实验室管理员 | teacher | teacher123 |
| 普通学生 | student | student123 |

> 密码在数据库中均为 BCrypt 加盐哈希存储，不存明文。

---

## 十一、第三方代码声明

| 第三方 | 用途 | 说明 |
| --- | --- | --- |
| Spring Boot / Spring Security / Spring Data JPA | 后端框架 | 官方框架 |
| jjwt | JWT 生成与解析 | io.jsonwebtoken 0.12.5 |
| MySQL Connector/J | 数据库驱动 | |
| Vue 3 / Vite / Element Plus / Pinia / Vue Router | 前端框架与 UI | 官方框架与组件库 |
| SpringDoc OpenAPI | 接口文档 | |
| Lombok | 简化样板代码 | |

本项目**未使用**任何现成全栈后台脚手架（如 RuoYi、JeecgBoot），登录、权限、业务代码均为自行编写。

---

## 十二、AI 使用说明与核心提示词

详见 [docs/prompts.md](docs/prompts.md)。

---

## 附：项目目录结构

```
期末大作业/
├─ 开放性考试（非卷面考试）命题任务书后端.pdf   # 任务书
├─ 期末报告模板.docx
├─ lab-reserve-backend/    # 后端（Spring Boot 3）
│  ├─ pom.xml
│  └─ src/main/
│     ├─ java/com/lab/reserve/**   # 源码
│     └─ resources/
│        ├─ application.properties
│        └─ db/schema.sql, data.sql
├─ lab-reserve-frontend/   # 前端（Vue 3 + Vite）
│  ├─ package.json
│  ├─ vite.config.js
│  └─ src/**
└─ 期末报告_实验室预约审批系统_徐佳鑫_24219111311.docx
```
