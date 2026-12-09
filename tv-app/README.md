# CloudSaver TV (海尔安卓电视适配 MVP)

本目录为独立 Android 客户端，不修改 CloudSaver 原有前后端。仅面向允许安装 APK 的安卓电视（Android 6/API 23 及以上，实际还受系统 WebView 版本影响）。非安卓海尔机型不适用。

## 使用
1. 在可信电脑/NAS 上按仓库根 README 部署 CloudSaver Docker 后端，先在电脑验证合法资源搜索、登录和网盘转存。
2. 下载 GitHub Actions 的 APK 构建产物（如工作流未启用，按下方本地构建）。
3. 通过 U 盘或设备官方允许的 ADB 安装方式安装 APK。打开 CloudSaver TV，填写实际服务 URL，例如 http://192.168.1.100:8008（示例），外网使用 HTTPS。
4. 方向键移动焦点；OK 激活控件/打开输入对话框；返回关闭弹窗或回退；菜单键打开服务设置。无菜单键时从首页按返回进入设置、刷新或退出菜单。
5. 使用原 CloudSaver 网页的搜索结果、文件选择、目标目录和转存确认操作；建议在电脑完成网盘账号绑定，勿在不可信站点输入 Cookie。

## 构建
JDK 17、Gradle 8.9、Android SDK platform 35 / build-tools 35.0.0：
```sh
cd tv-app
gradle :app:assembleDebug
```
输出 app/build/outputs/apk/debug/app-debug.apk。Debug 签名仅供测试；CI 构建之间签名可能不同，更新安装失败时需要卸载旧测试包（会清除客户端登录数据）。正式版应采用用户独立持有的签名密钥。

## 设计与安全
- 使用 WebView 复用自托管网页，避免硬编码不同后端版本的接口。
- 注入遥控器空间焦点脚本；支持网页按钮、链接、常见 Element Plus/Vant 控件与原页面弹窗。复杂控件和新镜像 DOM 仍需真机测试。
- 限制顶层导航到配置服务器同源，HTTPS 优先，HTTP 仅接受私有 IPv4/localhost。无 JavaScript 原生桥接，不关闭证书验证，不允许 file/content 访问。不代表可以信任任意自托管服务器；局域网 HTTP 不加密。
- 账号凭据不提交 GitHub，登录数据保存在 WebView 本地，可通过设置清理。仅搜索和转存有权访问及保存的内容。
- 本阶段是适配 MVP，尚未验证具体海尔电视机型、真实网盘登录或最新版镜像页面。不是独立原生影视搜索 UI。

原 CloudSaver 项目使用 MIT License，见根目录 LICENSE。电视端新增代码同样采用 MIT License。
