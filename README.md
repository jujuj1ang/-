# 简历-岗位智能匹配系统

基于 Spring Boot 的简历管理与智能岗位匹配系统，支持 OCR 识别简历、岗位 CRUD 管理、以及基于多维度打分的人岗匹配。

## 功能

- **OCR 简历识别** — 上传简历图片，自动识别姓名、电话、年龄、学历、技能、求职意向
- **岗位管理** — 岗位的增删改查，支持分页查询
- **简历管理** — 简历的增删改查，支持分页查询
- **人岗匹配** — 根据技能、学历、年龄、求职意向四维度计算匹配度（仅展示 ≥ 60 分的结果）

### 匹配评分规则

| 维度 | 权重 | 说明 |
|------|------|------|
| 技能匹配 | 0-60 分 | 简历技能与岗位关键词的交集占比 |
| 学历匹配 | 0-20 分 | 简历学历 ≥ 岗位要求学历即得分 |
| 年龄匹配 | 0-10 分 | 年龄在岗位要求的区间内即得分 |
| 求职意向 | 0-10 分 | 意向关键词与岗位名称有重合即得分 |

> 总分 ≥ 60 分视为有效匹配。

## 技术栈

| 组件 | 选型 |
|------|------|
| 框架 | Spring Boot 2.6.3 |
| ORM | MyBatis-Plus 3.5.3 |
| 数据库 | MySQL 8.x |
| OCR | 阿里云 OCR API / Tesseract |
| 构建 | Maven |
| Java | JDK 8+ |

## 快速开始

### 1. 数据库

```sql
CREATE DATABASE resume_job DEFAULT CHARACTER SET utf8mb4;
```

### 2. 修改配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    username: your_mysql_username
    password: your_mysql_password

aliyun:
  ocr:
    access-key-id: your_aliyun_access_key
    access-key-secret: your_aliyun_access_secret

custom:
  upload:
    path: /your/upload/path
```

### 3. 启动

```bash
mvn spring-boot:run
```

服务启动在 `http://localhost:8080`。

## API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/ocr` | 上传简历图片进行 OCR 识别 |
| POST | `/job/add` | 新增岗位 |
| DELETE | `/job/delete` | 删除岗位 |
| PUT | `/job/update` | 修改岗位 |
| GET | `/job/list` | 岗位列表（分页） |
| DELETE | `/resume/delete` | 删除简历 |
| PUT | `/resume/update` | 修改简历 |
| GET | `/resume/{id}` | 查询简历详情 |
| GET | `/resume/list` | 简历列表（分页） |
| GET | `/resume/matchJob?id=` | 简历匹配岗位 |

## 项目结构

```
src/main/java/com/resume
├── config/          # 配置类（MyBatis-Plus 分页插件）
├── controller/      # REST 控制器
│   ├── JobController
│   ├── ResumeController
│   ├── MatchController
│   └── OcrController
├── entity/          # 数据实体
│   ├── Job
│   ├── Resume
│   └── MatchResult
├── mapper/          # MyBatis Mapper
│   ├── JobMapper
│   └── ResumeMapper
└── service/         # 业务逻辑
    └── impl/
        ├── JobServiceImpl
        ├── ResumeServiceImpl
        ├── MatchServiceImpl
        └── OcrServiceImpl
```

## 数据库表

### resume

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| file_name | VARCHAR(255) | 文件名 |
| file_path | VARCHAR(1000) | 文件路径 |
| content | TEXT | OCR 识别全文 |
| name | VARCHAR(255) | 姓名 |
| phone | VARCHAR(50) | 电话 |
| age | INT | 年龄 |
| education | VARCHAR(50) | 学历 |
| skills | VARCHAR(1000) | 技能 |
| job_intention | VARCHAR(500) | 求职意向 |
| upload_time | DATETIME | 上传时间 |

### job

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| job_name | VARCHAR(255) | 岗位名称 |
| keywords | VARCHAR(500) | 关键词（逗号分隔） |
| education | VARCHAR(50) | 学历要求 |
| min_age | INT | 最小年龄 |
| max_age | INT | 最大年龄 |
| status | VARCHAR(10) | 状态（0=未发布，1=已发布） |
