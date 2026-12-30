# AI 使用说明与核心提示词

## 使用的 AI 工具

| AI 工具 | 使用的模块 |
| --- | --- |
| WorkBuddy（AI 编程助手） | 全部模块：后端分层架构、RBAC 实现、JWT 认证、业务逻辑、数据库脚本、前端页面、README 与报告 |

## 核心提示词原文

以下是生成核心代码时使用的提示词原文，并注明对应的代码文件与自己做的修改。

### 1. 后端项目骨架与依赖（对应 `pom.xml`）

```
创建一个 Spring Boot 3.x 后端项目，要求：
- 使用 Spring Security + JWT 做无状态认证
- 使用 Spring Data JPA + MySQL
- 引入 Lombok、jjwt、springdoc-openapi 依赖
- 分层：controller / service / repository / entity / dto / security / config / common / exception
- 统一返回格式 {code, message, data}，全局异常处理
```

**自己做的修改**：
- 将 Spring Boot 版本定为 3.2.5、Java 17
- 为适配本机 JDK 23，显式配置 maven-compiler-plugin 的 Lombok 注解处理器路径（1.18.34）
- 手动补齐各 DTO、实体、Service、Controller 的字段与业务规则

### 2. RBAC 五表模型（对应 `entity/*.java`、`db/schema.sql`）

```
设计 RBAC 权限模型，至少包含 用户、角色、权限、用户-角色、角色-权限 五张表，
支持一个用户多个角色，权限细分到接口/操作级别（如 lab:create、reservation:approve）。
密码用 BCrypt 加盐哈希存储，任何接口不返回密码字段。
```

**自己做的修改**：
- 权限编码按实验室预约业务定义 13 项（lab:*、device:*、reservation:*、user:*、role:*）
- 补充 created_at / updated_at 审计字段与外键约束
- 种子数据中为 3 个角色各配置 1 个演示账号

### 3. JWT 认证与权限实时生效（对应 `security/*.java`）

```
实现 JWT 认证：登录成功签发 Token，后续请求通过 Authorization: Bearer 携带。
权限每次从数据库实时加载，保证管理员修改角色权限后，用户重新登录/刷新即生效。
接口用 @PreAuthorize("hasAuthority('xxx')") 后端强制校验，无权限返回 403。
登录失败统一提示，不泄露"用户不存在"还是"密码错误"。
```

**自己做的修改**：
- 使用 jjwt 0.12.5 的新 API（parser().verifyWith()）
- 在 RoleService.update 中补充 flush()，修复角色权限重分配时的唯一键冲突

### 4. 预约状态流转与数据归属（对应 `service/ReservationService.java`）

```
设计预约业务：PENDING -> APPROVED/REJECTED -> COMPLETED 状态流转，
非法状态跳转由后端拒绝；普通用户只能修改/删除自己的数据（防水平越权）。
```

**自己做的修改**：
- 将"是否学生"的判断从硬编码用户名改为基于权限（是否拥有 reservation:approve）
- 补充开始/结束时间的先后校验

### 5. 前端页面（对应 `lab-reserve-frontend/src/**`）

```
用 Vue3 + Element Plus + Pinia + Vue Router 实现登录页、主页、用户/角色/实验室/设备/预约管理页，
axios 拦截器携带 JWT 并统一处理 401/403，侧边栏菜单按权限显示。
```

**自己做的修改**：
- 逐个页面手写表格、表单、弹窗与权限判断逻辑
- 配置 Vite 的 /api 代理指向后端 8080

## 声明

以上提示词用于生成基础骨架与示例代码，本项目在此基础上完成了业务规则细化、字段补充、数据库脚本编写、联调验证与问题修复。除上述框架/库外，未复制任何现成后台脚手架代码。
