# 语镜 · Lexical Spark

[English](#english) · [本地运行](#quick-start) · [参与开发](CONTRIBUTING.md) · [MIT](LICENSE)

## 选择版本 · Choose a version

- **[全栈版 · Full stack](fullstack/)** — Vue 用户端与管理端、Spring Boot、Python 检索服务及 MySQL。使用 Docker Compose 在本地运行。
- **[前端演示 · Frontend demo](#quick-start)** — 只需 Node.js，使用模拟数据体验以下页面。

## 前端演示

语镜把英语听、说、读、写练习放在同一个故事章节里。想试试这个思路？启动前端后，用下表中的链接打开第 1 章，先读一遍故事，再切换到听力、口语和写作页面，看看同一段情节如何变成四种练习。

**下方演示是可独立运行的 Vue 3 前端原型。** 演示使用模拟数据，无需配置 API 密钥。本演示不调用后端，不能用演示结果判断真实语音识别或 AI 评分效果。管理界面用于演示，请勿接入真实用户数据。

| 沉浸式阅读 · Reading | 角色扮演 · Speaking |
| --- | --- |
| ![章节阅读设计稿](frontend/lexical_spark_1/screen.png) | ![口语工作室设计稿](frontend/lexical_spark_6/screen.png) |

以上为仓库内的 UI 设计稿，实际界面以运行结果为准。

<a id="quick-start"></a>
## 本地运行 · Quick start

建议使用 Node.js 24 和 npm。在终端执行以下命令。如果已经克隆仓库，请直接从仓库根目录进入 `frontend/lexical_spark`。

```sh
git clone https://github.com/liuxuanting199-blip/shixun.git
cd shixun/frontend/lexical_spark
npm ci
npm run dev -- --host 127.0.0.1
```

打开终端显示的地址，默认是 [127.0.0.1:5173](http://127.0.0.1:5173/)。如果端口被占用，请用终端给出的端口替换下方链接中的 5173。

| 想体验什么 | 本地页面 · Local routes |
| --- | --- |
| 浏览学习内容 | [仪表盘](http://127.0.0.1:5173/) · [故事中心](http://127.0.0.1:5173/story-center) |
| 对照第 1 章练习 | [阅读](http://127.0.0.1:5173/learn/reading/1) · [听力](http://127.0.0.1:5173/learn/listening/1) · [口语](http://127.0.0.1:5173/learn/speaking/1) · [写作](http://127.0.0.1:5173/learn/writing/1) |
| 复习词汇 | [生词本](http://127.0.0.1:5173/notebook) |
| 查看内容管理界面 | [Studio 控制面板](http://127.0.0.1:5173/admin/dashboard) |

## 构建与部署

在应用目录中执行以下命令。构建包含 Vue 和 TypeScript 类型检查，成功后会生成 `dist/`。

```sh
npm run build
npm run preview -- --host 127.0.0.1
```

预览服务器仅用于本地检查。部署时将 `dist/` 内的文件发布到站点根目录。项目使用 HTML5 History 路由，静态服务器需要将未匹配文件的前端路径回退到 `/index.html`。发布后直接刷新 `/story-center` 检查配置。若接入后端，请把 `/api/v1` 单独转发给 API 服务，并在服务端校验权限。

## 从哪里读代码

- [页面路由](frontend/lexical_spark/src/router/index.ts) 定义了学习端和 Studio 的入口。章节页面共用路径参数 `chapterId`。
- [请求封装](frontend/lexical_spark/src/services/http.ts) 包含模拟数据开关和 API 基础路径。接入真实服务前，先对照 [services](frontend/lexical_spark/src/services) 检查请求与响应格式。
- [前端开发说明](frontend/lexical_spark/README.md) 和 [设计规范](frontend/lexical_spark/DESIGN.md) 介绍组件组织与视觉约定。
- [产品需求](选题/语镜需求分析文档.md) 描述规划范围，其中部分功能尚未实现。[设计资料](ui设计/) 包含静态参考稿。

## English

Lexical Spark is a story-based English learning prototype built with Vue 3, TypeScript, Pinia and Vite. Explore the same chapter through reading, listening, speaking and writing. The images above are design references.

Follow [Quick start](#quick-start) with Node.js 24 and npm. Open the URL printed by Vite, then try the four chapter links in the table. The demo uses mock data and requires no API key. For the Spring Boot backend, both Vue apps and the Python retrieval service, see [Full stack](fullstack/). Treat Studio as a demo, with no production access control.

Run `npm run build` in `frontend/lexical_spark` to check types and build the app. Serve the contents of `dist/` at the site root with an `index.html` fallback for client-side routes.

[Contribution guide](CONTRIBUTING.md) · [Report an issue](https://github.com/liuxuanting199-blip/shixun/issues) · [MIT License](LICENSE)
