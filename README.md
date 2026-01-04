# 智能医院管理系统

基于Spring Boot + Vue.js的智能医院管理系统，集成了AI导诊、预约挂号、病历管理等功能。

## 项目特性

- 前后端分离架构
- Spring Boot + Vue.js 技术栈
- 集成AI导诊功能
- 用户角色管理（患者、医生、管理员）
- 完整的预约挂号系统
- 数据可视化分析
- 权限控制

## 技术栈

### 后端技术
- Spring Boot 3.3.7
- MyBatis
- MySQL
- Spring AI Ollama
- Lombok

### 前端技术
- Vue 3
- Vue Router
- Element Plus
- ECharts
- Axios

## 功能模块

### 用户角色
1. **患者用户**
   - AI智能导诊
   - 预约挂号
   - 查看个人预约记录
   - 查看个人病历

2. **医生用户**
   - 查看和处理预约
   - 为患者添加病历
   - 管理医生信息

3. **管理员用户**
   - 用户管理
   - 科室管理
   - 医生管理
   - 公告管理
   - 数据可视化分析

### 核心功能
- 登录/注册
- AI智能导诊
- 医生查询与预约
- 病历管理
- 公告管理
- 数据统计分析

## 项目结构

```
Hospital_AI/
├── src/                    # 后端源码
│   └── main/
│       ├── java/
│       │   └── org/lzr/hospital_ai/
│       │       ├── common/      # 通用类
│       │       ├── config/      # 配置类
│       │       ├── controller/  # 控制器层
│       │       ├── entity/      # 实体类
│       │       ├── interceptor/ # 拦截器
│       │       ├── mapper/      # 数据访问层
│       │       └── service/     # 服务层
│       └── resources/
│           └── application.yml
└── hospital_ui/            # 前端源码
    └── src/
        ├── components/     # 组件
        ├── views/         # 页面视图
        ├── router/        # 路由配置
        └── assets/        # 静态资源
```

## 环境要求

- Java 17+
- Node.js 20+
- MySQL 8.0+
- Ollama (用于AI功能)

## 快速开始

### 1. 数据库配置

确保MySQL数据库已创建并配置好，数据库名为`hospital_ai_db`。

数据库初始化脚本位于项目根目录的`init_db.sql`文件，包含必要的测试数据。

要初始化数据库，请执行以下操作：

1. 确保MySQL服务正在运行
2. 执行init_db.sql脚本以创建表结构和测试数据

### 2. 测试用户

数据库中包含以下测试用户：

- 管理员: admin / 123456
- 患者用户: patient1 / 123456, patient2 / 123456
- 医生用户: doctor1 / 123456, doctor2 / 123456

### 2. 后端启动

```bash
# 进入项目根目录
cd Hospital_AI

# 启动Spring Boot应用
mvn spring-boot:run
```

### 3. 前端启动

```bash
# 进入前端目录
cd hospital_ui

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 4. AI配置

确保Ollama已安装并运行，且已下载Qwen模型：

```bash
# 启动ollama服务
ollama serve

# 下载qwen2模型
ollama pull qwen2
```

## API接口

### 用户模块
- `POST /api/user/login` - 用户登录
- `POST /api/user/register` - 用户注册
- `GET /api/user/list` - 获取用户列表（管理员）
- `PUT /api/user/update` - 更新用户信息
- `DELETE /api/user/{id}` - 删除用户（管理员）

### AI模块
- `GET /api/ai/consult?message={message}` - AI导诊

### 医生模块
- `GET /api/doctor/depts` - 获取科室列表
- `GET /api/doctor/search` - 搜索医生
- `POST /api/doctor/add` - 添加医生（管理员）
- `PUT /api/doctor/update` - 更新医生（管理员）
- `DELETE /api/doctor/{id}` - 删除医生（管理员）

### 预约模块
- `POST /api/appt/add` - 添加预约
- `GET /api/appt/my/{userId}` - 获取用户预约记录
- `GET /api/appt/doctor/{doctorId}` - 获取医生预约记录
- `PUT /api/appt/cancel/{id}` - 取消预约
- `PUT /api/appt/complete/{id}` - 完成预约

### 病历模块
- `GET /api/record/my/{userId}` - 获取患者病历
- `POST /api/record/add` - 添加病历
- `PUT /api/record/update` - 更新病历
- `DELETE /api/record/{id}` - 删除病历

### 公告模块
- `GET /api/notice/list` - 获取公告列表
- `GET /api/notice/{id}` - 获取公告详情
- `POST /api/notice/add` - 添加公告（管理员）
- `PUT /api/notice/update` - 更新公告（管理员）
- `DELETE /api/notice/{id}` - 删除公告（管理员）

## 数据库表结构

- `sys_user` - 用户表
- `sys_department` - 科室表
- `sys_doctor` - 医生表
- `biz_appointment` - 预约表
- `biz_medical_record` - 病历表
- `sys_notice` - 公告表

## 项目亮点

1. **AI集成**：使用Spring AI集成Ollama模型，实现智能导诊功能
2. **权限控制**：基于用户角色的权限管理系统
3. **数据可视化**：使用ECharts展示数据统计图表
4. **多条件查询**：医生查询支持多条件筛选
5. **前后端分离**：清晰的前后端分离架构
6. **响应式设计**：使用Element Plus实现响应式界面
7. **完整业务流程**：从预约到病历的完整医疗流程

## 部署说明

### 生产环境部署

1. 构建后端JAR包：
```bash
mvn clean package -DskipTests
java -jar target/Hospital_AI-0.0.1-SNAPSHOT.jar
```

2. 构建前端：
```bash
npm run build
```

## 开发规范

- 代码风格：遵循Java和Vue的编码规范
- 注释：重要方法和复杂逻辑需要添加注释
- 提交信息：使用清晰的Git提交信息
- 代码审查：提交前进行自检

## 贡献指南

1. Fork项目
2. 创建功能分支
3. 提交更改
4. 发起Pull Request

## 许可证

MIT License