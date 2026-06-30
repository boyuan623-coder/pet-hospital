# 🐾 宠物医院管理系统 (Pet Hospital Management System)

一个完整的宠物医院信息化管理系统，采用前后端分离架构，涵盖挂号、诊疗、药房、收费、住院、随访等全流程。

## 📸 功能概览

| 角色 | 功能 |
|------|------|
| **系统管理员** | 用户管理、宠物档案管理、药品管理、排班管理、数据统计 |
| **医生** | 诊疗记录、处方开具、预约查看、历史病历 |
| **护士** | 预约挂号、处方发药、住院管理、收费开票 |
| **宠主** | 我的宠物、预约挂号、诊疗记录查看、随访记录 |

### 核心功能模块

- **🔐 用户认证与权限** — JWT 登录、角色权限控制（ADMIN / DOCTOR / NURSE / OWNER）
- **🐶 宠物档案管理** — 宠主与宠物信息绑定、病历关联
- **📅 预约挂号** — 在线预约、时段选择、挂号费管理
- **🩺 诊疗记录** — 医生接诊、病历书写、处方开具
- **💊 药房管理** — 药品库存、入库/出库、库存流水
- **📋 处方管理** — 处方开具→审核→发药→完成全流程
- **🏥 住院管理** — 住院登记、出院结算
- **🧾 收费发票** — 处方收费、发票生成、支付记录
- **📊 数据统计** — 营收统计、药品消耗、诊疗量分析
- **📝 随访管理** — 治疗后随访跟踪

## 🛠 技术栈

### 后端 (pet-hospital)

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 运行环境 |
| Spring Boot | 3.2.5 | 核心框架 |
| MyBatis-Plus | 3.5.7 | ORM 框架 |
| Spring Security | 6.x | 安全认证 |
| JWT (jjwt) | 0.11.5 | 无状态鉴权 |
| MySQL | 8.0+ | 数据库 |
| Hutool | 5.8.25 | 工具类库 |
| Lombok | 1.18.30 | 代码简化 |

### 前端 (pet-hospital-admin)

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 2.6.10 | 前端框架 |
| Vue Router | 3.0.6 | 路由管理 |
| Vuex | 3.1.0 | 状态管理 |
| Element UI | 2.13.2 | UI 组件库 |
| Axios | 0.18.1 | HTTP 客户端 |
| ECharts | 5.6.0 | 图表可视化 |

## 📁 项目结构

```
pet-hospital/
├── pet-hospital/                    # 后端 Spring Boot 项目
│   ├── src/main/java/com/petclinic/
│   │   ├── PetHospitalApplication.java    # 启动入口
│   │   ├── common/                        # 公共模块
│   │   │   ├── exception/                 # 全局异常处理
│   │   │   ├── handler/                   # 异常处理器
│   │   │   └── result/                    # 统一返回结果 Result<T>
│   │   └── modules/
│   │       ├── config/                    # 配置类
│   │       │   ├── CorsConfig.java        # 跨域配置
│   │       │   ├── SecurityConfig.java    # Spring Security 配置
│   │       │   ├── MyBatisPlusConfig.java # MyBatis-Plus 配置
│   │       │   ├── security/              # JWT 鉴权过滤器
│   │       │   └── common/                # 枚举/状态常量
│   │       ├── controller/                # 控制器层
│   │       ├── service/                   # 服务接口
│   │       │   └── impl/                  # 服务实现
│   │       ├── mapper/                    # MyBatis Mapper
│   │       ├── entity/                    # 数据库实体
│   │       ├── dto/                       # 数据传输对象
│   │       ├── vo/                        # 视图对象
│   │       ├── form/                      # 表单对象
│   │       └── task/                      # 定时任务
│   ├── src/main/resources/
│   │   ├── application.yml                # 主配置文件
│   │   ├── application-dev.yml            # 开发环境配置
│   │   └── mapper/                        # MyBatis XML 映射文件
│   └── sql/                               # 数据库脚本
│
├── pet-hospital-admin/               # 前端 Vue 项目
│   ├── src/
│   │   ├── api/                           # API 接口封装
│   │   ├── views/                         # 页面组件
│   │   │   ├── admin/                     # 管理员页面
│   │   │   ├── doctor/                    # 医生页面
│   │   │   ├── nurse/                     # 护士页面
│   │   │   ├── owner/                     # 宠主页面
│   │   │   ├── login/                     # 登录页
│   │   │   └── dashboard/                 # 仪表盘
│   │   ├── router/                        # 路由配置
│   │   ├── store/                         # Vuex 状态管理
│   │   ├── layout/                        # 布局组件
│   │   ├── components/                    # 公共组件
│   │   └── utils/                         # 工具函数
│   ├── mock/                              # Mock 数据
│   └── vue.config.js                      # Vue CLI 配置
│
└── README.md
```

## 🚀 快速开始

### 环境要求

- **JDK** 17+
- **Maven** 3.6+
- **Node.js** 8.9+
- **MySQL** 8.0+

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd petHospital
```

### 2. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS VeterinaryHospital
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;
```

然后执行 `pet-hospital/sql/` 目录下的 SQL 脚本初始化表结构。

### 3. 配置后端

设置以下环境变量（**不要**在配置文件中写死密码）：

| 环境变量 | 说明 | 示例 |
|----------|------|------|
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | `your_password` |
| `JWT_SECRET` | JWT 签名密钥 | 至少 32 字符的随机字符串 |

或者在 IDE 的 Run Configuration 中设置：

```
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_SECRET=your-256-bit-secret-key-here-please-change
```

### 4. 启动后端

```bash
cd pet-hospital
./mvnw spring-boot:run
```

后端默认启动在 `http://localhost:8080`

### 5. 启动前端

```bash
cd pet-hospital-admin
npm install
npm run dev
```

前端默认启动在 `http://localhost:9528`，会自动代理 API 请求到后端 `8080` 端口。

### 6. 访问系统

打开浏览器访问 `http://localhost:9528`，使用默认管理员账号登录（如果数据库已初始化默认用户）。

## 🔧 生产环境部署

### 后端打包

```bash
cd pet-hospital
./mvnw clean package -DskipTests
java -jar target/pet-hospital-0.0.1-SNAPSHOT.jar
```

### 前端打包

```bash
cd pet-hospital-admin
npm run build:prod
```

前端打包产物在 `dist/` 目录，部署到 Nginx 或其他 Web 服务器。

### Nginx 配置参考

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    location / {
        root /path/to/pet-hospital-admin/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # API 代理到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 📊 数据模型

核心实体关系：

```
SysUser (用户) ──< SysUserRole >── SysRole (角色) ──< SysRolePermission >── SysPermission (权限)
    │
    ├── Pet (宠物) ──< Appointment (预约)
    │                   │
    │                   └── MedicalRecord (诊疗记录)
    │                           │
    │                           └── Prescription (处方) ──< PrescriptionItem (处方明细)
    │                                   │                       │
    │                                   └── Invoice (发票)      └── Drug (药品)
    │                                                             │
    ├── DoctorSchedule (医生排班)                                   ├── DrugStock (库存)
    │                                                              └── DrugStockLog (库存流水)
    ├── FollowUp (随访)
    │
    └── Hospitalization (住院)
```

## ⚠️ 安全提醒

- 部署前**务必修改** `JWT_SECRET` 为足够强度的随机字符串
- 数据库密码通过**环境变量**注入，不要在配置文件中硬编码
- 生产环境建议启用 HTTPS
- 定期备份数据库

## 📄 License

MIT License

---

> 💡 **提示**：本项目为宠物医院信息化管理参考实现，可根据实际业务需求进行二次开发。
