# 语镜 · Lexical Spark Lite

从管理端发布故事，在学习端打开章节。两端通过同一个 Java 服务读写内容和学习进度。如果只想看看界面，可以先运行[独立前端演示](../README.md#quick-start)。

| 目录 | 职责 |
| --- | --- |
| [lexical-spark-c](frontend/lexical-spark-c/) | 学习端，提供阅读、听力、口语、写作与复习页面 |
| [lexical-spark-studio](frontend/lexical-spark-studio/) | 管理端，编辑故事和章节，管理用户 |
| [backend-spring](backend-spring/) | Spring Boot API、身份验证、学习记录和 Flyway 数据库迁移 |
| [rag-service](rag-service/) | Python 检索与语音服务适配，Lite 配置使用 Milvus Lite |

## 在本机启动

安装支持 Linux 容器的 Docker 和 Compose v2。从仓库根目录进入本目录，复制环境模板。

```sh
cd fullstack
cp docker/lite.env.example .env
```

Windows PowerShell 可将第二行改为 `Copy-Item docker/lite.env.example .env`。如果已有配置，请保留原文件。

编辑本地 `.env`。分别为 `DB_PASSWORD`、`DB_ROOT_PASSWORD`、`JWT_SECRET`、`RAG_SERVICE_TOKEN` 和 `ADMIN_PASSWORD` 生成独立随机值。可为每项单独执行一次 `openssl rand -hex 32`。填写自己的管理员邮箱。不要提交 .env 或把这些值贴进 Issue。

```sh
docker compose -f docker-compose.lite.yml config --quiet
docker compose -f docker-compose.lite.yml up -d --build
docker compose -f docker-compose.lite.yml ps
```

1. 等待 [后端健康检查](http://localhost:3000/actuator/health) 返回正常状态。首次初始化时，默认启用的种子配置会创建管理员。修改环境变量不会自动重置已有账号的密码。
2. 登录 [Studio](http://localhost:8080/admin/)，用自己的示例文本创建并发布故事和章节。
3. 在[学习端](http://localhost:8080/)查看故事。若刷新后无法加载内容，先用 `docker compose -f docker-compose.lite.yml logs --tail 50 backend` 查看后端启动情况，对外分享日志前请脱敏。

使用 `docker compose -f docker-compose.lite.yml down` 停止服务并保留命名数据卷。

## 可选服务

默认关闭模拟支付，聊天提供方为 `none`。真实的模型、语音和数字人服务需要另行配置。前端 `VITE_*` 变量会进入浏览器，请勿放入长期密钥或服务端凭据。Web 和后端端口默认仅绑定本机。本示例用于本地评估，未验证公网部署。

## English

This local stack pairs a learner app and an editorial studio with Spring Boot, MySQL and a Python retrieval service. From the repository root, enter `fullstack` and copy `docker/lite.env.example` to `.env`. Replace each of the five password and secret placeholders with a separate random value and set the admin email. Run the Compose commands above. Open Studio at `http://localhost:8080/admin/` and the learner app at `http://localhost:8080/`. Model and voice integrations require separate configuration. Never put private credentials in client-side build variables.
