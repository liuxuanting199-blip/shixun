# 参与语镜开发 · Contributing

从 [本地运行](README.md#quick-start) 开始。请用模拟数据复现问题，不要提交真实学习记录、录音、访问令牌或含个人信息的截图。

## 报告问题

在 [Issues](https://github.com/liuxuanting199-blip/shixun/issues) 中写明页面路径、浏览器、操作步骤、预期结果和实际结果。例如，报告章节跳转问题时，请注明章节 ID，以及从故事中心点击进入还是直接刷新链接。

## 提交修改

1. 从最新的 `master` 创建分支，每次聚焦一个问题。
2. 应用代码位于 `frontend/lexical_spark/src`。修改界面时，请区分 Vue 组件与旁边的静态设计稿。修改模拟响应时，请同步检查调用方的类型和空数据状态。
3. 在 `frontend/lexical_spark` 运行 `npm ci` 和 `npm run build`，然后用 `npm run preview -- --host 127.0.0.1` 检查修改过的页面。测试站内导航和直接刷新。
4. 在 PR 中说明变更原因、测试路径和结果。界面修改请附前后截图。不要提交依赖目录或打包产物。

## English

Start with the [setup guide](README.md#quick-start). For bugs, include the route, browser, reproduction steps, and expected and actual behavior. Use mock data and remove personal information and credentials.

Branch from `master`. Change the Vue app in `frontend/lexical_spark/src`, keeping static design references separate. Run `npm ci`, then `npm run build` in the app directory. Use the preview server to test navigation and a direct reload. In your pull request, explain the change, list the routes tested, and include before/after screenshots for UI changes.
