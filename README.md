# 有理数 · 学习复习助手

> 桃理陪你学 · **AI 有理，复习有数**

北京理工大学《人工智能与计算科学 A》课程的离线学习复习站点。

🌐 **在线使用：<https://qwpzz2024.github.io/youlishu/>**

## 这是什么

「有理数」把复习方案、知识点、刷题、错题本和 AI 问答装进一个页面：

- 🗓️ **复习方案生成器**：选考试日期、章节范围和目标分数，自动排每天的任务并打卡
- 🧠 **知识库**：9 章 · 199 条知识点（必考 / 重点 / 了解三级）
- ✏️ **刷题**：330 道题——单选、判断、填空、成段回忆、主观题；全真模拟、按章、按题型、错题重练
- 📕 **错题本**：错题、收藏各自记录，同一题连续答对 2 次自动移出错题本
- 🤖 **AI 问答**：填自己的 DeepSeek API Key，即可问这道题、问知识点（Key 只存在本机浏览器）
- 🎨 **主题中心**：6 套主题 + 调色盘 + 双色渐变；切主题会同步换插画壁纸
- 🧭 **自定义导航**：底部横栏 / 左侧竖栏一键切换，栏目顺序可拖动排序
- 📱 **PWA 离线可用**：可安装到手机桌面，断网也能打开
- 🐱 **桃理 Momo**：蓝白校园三花猫娘，会出现在开屏、首页、错题本、AI 问答和「我的」里

## 桃理 · Momo

三花猫娘，奶油金橘棕三花发色，金蓝异色瞳，蓝白水手服，猫耳和猫尾。

> “别急，先理一理～” 今天也要闪闪发光呀 ✨

「我的」页里有桃理的角色档案和四景校园手账：教室写笔记 / 走廊放学 / 图书馆找书 / 庭院午餐。

## 目录

| 路径 | 说明 |
| --- | --- |
| `index.html` | 站点入口（单文件，内含全部数据、题库、图片） |
| `manifest.webmanifest` / `sw.js` | PWA 应用信息与 Service Worker |
| `version.json` | 版本号（页面据此提示更新） |
| `icon-192.png` / `icon-512.png` | 桃理头像应用图标 |
| `使用说明.txt` | 详细使用说明（电脑 / 手机 / 安装 / 更新） |
| `课件/` | 9 章课件 PDF（从知识页的「完整课件」打开） |
| `server.js` / `手机访问（同一WiFi）.bat` | 本地局域网访问小服务器 |

## 本地打开

1. 双击 `index.html` 用 Chrome / Edge 打开，不需要联网。
2. 或在目录里运行 `node server.js`（默认 8765 端口），手机同一 WiFi 下访问提示的地址。
3. 部署到网上时把整个目录上传即可；Service Worker 需要 HTTPS 或 localhost，GitHub Pages 已经满足。

## 素材与授权

角色「桃理 Momo」插画由本项目专门制作（含四景校园手账、Q 版、探头大头照）。

六套主题壁纸来自 Wikimedia Commons，已按竖屏裁切调色，作者与授权：

| 主题 | 作品 | 作者 | 授权 |
| --- | --- | --- | --- |
| 樱吹雪 | [Three pink cherry blossoms in Tuntorp](https://commons.wikimedia.org/wiki/File:Three_pink_cherry_blossoms_in_Tuntorp.jpg) | W.carter | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |
| 蝶恋花 | [Grey pansy butterfly on a pink Asteraceae flower (2010)](https://commons.wikimedia.org/wiki/File:Grey_pansy_butterfly_on_a_pink_Asteraceae_flower_(2010).jpg) | Ramesh NG | [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/) |
| 桃夭 | [Peach flower 2026](https://commons.wikimedia.org/wiki/File:Peach_flower_2026.jpg) | Lufe2514 | CC0 |
| 青玉案 | [Bamboo Grove, Arashiyama, Kyoto, Japan](https://commons.wikimedia.org/wiki/File:Bamboo_Grove,_Arashiyama,_Kyoto,_Japan.jpg) | Basile Morin | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |
| 星汉 | [Vertical panorama of the Milky Way during Perseids seen from Oeschinensee](https://commons.wikimedia.org/wiki/File:035_Vertical_panorama_of_the_Milky_Way_during_Perseids_seen_from_Oeschinensee_Photo_by_Giles_Laurent.jpg) | Giles Laurent | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |
| 夜阑 | [Moonlight in night (2024)](https://commons.wikimedia.org/wiki/File:Moonlight_in_night_(2024).jpg) | Gpkp | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |

站点内「我的 → 外观主题 → 主题中心」底部也附有授权链接。

## 说明

- 这是一个个人学习项目，不是北京理工大学官方产品。
- 课件与题目来自课程资料，仅供个人学习使用。
- 在线版不包含任何 API Key；AI 问答的 Key 由访客保存在自己的浏览器 localStorage 里。

## Android APK

- 下载：[有理数 Android v1.0.0](https://github.com/qwpzz2024/youlishu/releases/download/android-v1.0.0/youlishu-v1.0.0.apk)（12.4 MB）
- 源码：`android/`；由 GitHub Actions（`.github/workflows/android-apk.yml`）自动构建，每次推送自动生成。
- 安装包内置离线 `index.html`；需要联网的链接（如完整课件 PDF）会交给系统浏览器打开。

