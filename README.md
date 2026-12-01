# 校园活动与社团管理平台

项目按前后端分离组织，目录包括 `web` 和 `server` 两部分。

## 技术栈

- `web` 使用 React、TypeScript、Vite、Axios 和原生 CSS。
- `server` 使用 Spring Boot、Spring Data JPA、Spring Security 的密码编码器和 MySQL。
- 本地数据库使用 Docker Compose 启动 MySQL 8。

## 启动数据库

在项目根目录执行：

```bash
docker compose up -d mysql
```

如果本机没有 Docker，也可以准备一个名为 `campus_activities` 的 MySQL 8 数据库，执行 `database/init.sql`，再按 `server/src/main/resources/application.yml` 配置连接信息。项目不会把数据库密码写入前端。

## 启动后端

需要 Java 17+ 和 Maven。

```bash
cd server
mvn spring-boot:run
```

后端地址为 `http://localhost:8080`。

## 启动前端

需要 Node.js 18+。

```bash
cd web
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。

## 演示账号

统一密码为 `CampusDemo26!`。

| 角色 | 账号 |
|---|---|
| 团委管理员 | `committee` |
| 社团负责人 | `club` |
| 学生 | `student` |
| 场地管理员 | `venue` |
| 校领导 | `leader` |

首次启动后端时会自动写入演示数据。后端通过 MySQL 保存数据，重启后数据仍然保留。

## 当前实现范围

- 登录、退出和当前用户信息
- 工作台统计
- 社团档案和成员数量展示
- 活动列表、活动申报、立项审核、场地审核、活动发布
- 学生报名、候补、取消报名
- 活动签到码和签到
- 匿名反馈
- 场地列表和基础日历
- 活动推荐和报名咨询

经费报销、完整年审、换届、对象存储和大模型服务已经在技术方案中定义，当前版本先完成课程答辩最核心的活动闭环，后续可以沿用当前实体和接口继续扩展。
