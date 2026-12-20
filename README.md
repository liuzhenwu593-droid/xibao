# 析宝

多平台视频/图文链接解析 Android 客户端：粘贴分享链接或口令，解析无水印视频、图集、实况图，内置播放器与下载管理。

- 支持 22 个平台：抖音 / 快手 / TikTok / X / YouTube / B站 / 小红书 / Instagram / 微信视频号 / 微信公众号 / 微博 / 今日头条 / 西瓜视频 / AcFun / 好看视频 / 最右 / 皮皮虾 / 皮皮搞笑 / 微视 / 豆包 / 腾讯视频 / 磁力下载
- 全部在本机直连解析，不经过服务器；Cookie 只保存在本机
- 主题：跟随系统 / 浅色 / 深色

构建：`bash fetch_libs.sh && bash build.sh`（需要 aapt/zipalign/apksigner/javac 与 android.jar，签名 keystore 用 KS_FILE/KS_PASS 环境变量指定）。

本项目基于开源项目 DYParse（MIT License）二次开发，解析逻辑源自该项目，许可证见 LICENSE 文件。仅供个人学习与技术研究使用，内容版权归原作者所有。
