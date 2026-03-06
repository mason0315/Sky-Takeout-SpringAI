# 苍穹外卖 (Sky Takeout) - 全栈外卖平台

[![Java](https://img.shields.io/badge/Java-8%7C11-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.3-brightgreen)](https://spring.io/projects/spring-boot)
[![MyBatis](https://img.shields.io/badge/MyBatis-Plus-blue)](https://baomidou.com/)
[![Redis](https://img.shields.io/badge/Redis-Latest-red)](https://redis.io/)

## 📖 项目简介
“苍穹外卖”是一个专门为餐饮企业（餐厅、饭店）定制的点餐平台。项目分为 **管理端 (Admin)** 和 **用户端 (User)** 两部分，涵盖了从菜品管理、员工管理、订单处理到数据统计的完整外卖业务流程。



---

## ✨ 核心模块与功能

### 1. 🛠️ 管理端 (后台管理系统)
* **员工管理**：实现员工的入职、禁用、信息修改及登录认证（基于 JWT）。
* **分类与菜品管理**：支持菜品分类配置，集成 **阿里云 OSS** 实现图片上传，支持复杂的套餐组合管理。
* **订单监控**：实时接单、派送、退款处理。
* **数据统计 (Apache POI/ECharts)**：导出营业额报表、用户活跃度统计及热销菜品排行榜。

### 2. 📱 用户端 (微信小程序/移动端)
* **微信登录**：集成微信小程序登录授权，获取 OpenID 实现静默登录。
* **在线点餐**：基于 **Redis 缓存** 提升菜品及套餐的查询性能。
* **购物车与下单**：支持动态计算价格、地址管理、在线支付模拟。
* **催单机制**：基于 WebSocket 实现用户与商家之间的实时通信。

---

## 🛠️ 技术架构

### 后端技术
* **核心框架**：Spring Boot 2.7, Spring MVC
* **权限校验**：JWT (JSON Web Token), Spring Interceptor (拦截器)
* **持久层**：MyBatis / MyBatis-Plus, MySQL 8.0
* **缓存机制**：Redis (用于菜品缓存、店铺营业状态存储)
* **工具类**：Lombok, Hutool, Swagger (Knife4j) 接口文档

### 前端/移动端
* **管理端**：Vue.js, ElementUI
* **用户端**：微信小程序, 原生 H5

### 其他组件
* **Apache POI**：实现业务数据的报表导出。
* **WebSocket**：处理实时订单提醒与催单。
* **Spring Task**：定时处理超时未支付订单。

---

## 📂 目录结构说明
```text
sky-takeout/
├── sky-common/      # 公共工具类、常量、异常处理
├── sky-pojo/        # 实体类 (Entity/DTO/VO)
└── sky-server/      # 核心业务代码
    ├── controller/  # API 接口
    ├── service/     # 业务逻辑
    ├── mapper/      # 数据库映射
    └── interceptor/ # JWT 权限拦截器
