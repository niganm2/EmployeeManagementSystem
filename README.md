# 企业员工管理系统

基于 Spring Boot + Vue 3 的前后端分离企业员工管理平台。

## 技术栈

- **后端**：Spring Boot + MyBatis + MySQL + PageHelper + JWT + RestTemplate
- **前端**：Vue 3 + Element Plus + ECharts + Inspira UI 动画库
- **存储**：阿里云 OSS 头像上传

## 核心功能

- 员工/部门/学员/班级的增删改查、批量删除
- 操作日志记录与分页查询
- 员工/学员统计报表（ECharts 可视化）
- **AI 智能助手**：集成 DeepSeek 大模型，支持自然语言查询、增删改查、多轮对话上下文、NLP 实体抽取
- 头像上传到阿里云 OSS

## 架构亮点

- 三层 AI 架构（NLP 层 / 业务层 / 远程调用层）
- 输入安全过滤（XSS、SQL 注入防护）
- 自定义业务异常体系
- Spring Cache 部门数据缓存
- 配置文件多环境分离（敏感信息脱敏）
