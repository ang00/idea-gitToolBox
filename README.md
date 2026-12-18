# GitToolBox Lite

语言：[简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

一个轻量级的本地 IntelliJ IDEA Git 辅助插件，参考 [GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox) 的核心体验实现，可离线安装使用。界面支持英文、简体中文、繁体中文、日文、韩文、俄文、西班牙文与葡萄牙文。

## 离线安装

安装包：`GitToolBoxLite-1.3.0.zip`（SHA-256：`c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`）

1. 打开 IntelliJ IDEA，进入 **Settings / Preferences → Plugins**（设置 → 插件）。
2. 点击插件列表右上角齿轮图标 → **Install Plugin from Disk...**（从磁盘安装插件）。
3. 选择 `GitToolBoxLite-1.3.0.zip`，点击 **OK**。
4. 按提示重启 IDEA。

环境要求：

- IntelliJ IDEA **2026.2 – 2026.3.x**（`since-build = 262`，`until-build = 263.*`；已在 IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 与 2026.3.1 / build 263.8311.190 + JDK 25 上构建、验证并实测）。
- IDEA 自带的 **Git** 插件已启用。
- 本机已安装 `git` 命令行（优先使用 IDEA 中配置的 Git 路径，找不到时回退到 PATH 中的 `git`）。

### 2026.3 首次安装后的提示（不是安装失败）

在 IntelliJ IDEA 2026.3 中，从磁盘离线安装插件后，IDE 右下角会弹出一次提示：

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

这是 2026.3 新增的「插件更新来源」提醒，**不代表插件安装失败**。插件此时已成功加载并可用。处理方式任选其一：

- 点击提示里的 **Choose where to get updates from** 并按向导选择更新来源（离线自用可忽略或关闭提示）；
- 或执行 **Help → Find Action → Registry...**，取消勾选 `platform.enable.plugin.update.source.feature`，然后重启 IDEA。

### 与官方 GitToolBox 共存

1.0.1 起已将本插件的动作组、设置页、状态栏组件、通知组 ID 全部改为 `LocalGitToolBox.*` 前缀，修复了旧版本与官方 GitToolBox 插件（`zielu.gittoolbox`）在 `GitToolBox.Menu` 动作组 ID 上的冲突（该冲突会在 2026.3 中触发 `PluginException`）。现在两者可以同时安装和启动；但功能有重叠（状态栏组件、行内 blame、Project 视图着色与分支显示），如不需要可禁用其中一个，避免重复显示。

## 功能

### 1. 编辑器行内 Blame（Inline Blame）

光标所在行行尾会以灰色斜体显示该行最后一次提交信息，例如：

```
Alice, 1 year ago • Initial commit
```

- 移动光标时实时切换；切换文件、编辑保存、切换分支 / 提交后自动刷新。
- 未提交的改动显示为 `You, just now • Uncommitted changes`（中文界面显示为 `你, 刚刚 • 未提交的更改`）。
- 支持在设置中分别开关作者、日期、提交信息，以及相对 / 绝对时间格式和消息最大长度。
- Windows 下已正确处理 VFS 事件路径（`/`）与本地路径（`\`）的分隔符及大小写差异。

### 2. 状态栏小组件（Status Bar Widget）

状态栏右侧显示当前仓库与当前行信息，例如：

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- 分支名、ahead ↑ / behind ↓ 数量、`●` 表示工作区有改动。
- 竖线后为当前光标行的 blame 摘要。
- 鼠标悬停显示详细信息：上游分支、ahead / behind、改动文件数、最近一次提交、当前行 blame。
- 点击状态栏组件弹出快捷面板，包含：
  - 分支、上游、ahead / behind、改动文件数、最近提交、当前行 blame
  - `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings` 按钮
  - `Show inline blame` 快捷开关

### 3. Tools 菜单

**Tools → GitToolBox** 下提供：

- **Fetch All Repositories**：对项目内所有仓库执行 `git fetch --all --prune`
- **Pull**：对当前仓库执行 `git pull`
- **Push**：对当前仓库执行 `git push`
- **Show File Blame**：以表格对话框展示当前文件逐行 blame（行号、作者、时间、提交、摘要、源码行）
- **Show Repository Log**：以图形化文本对话框展示最近提交拓扑（`git log --graph --decorate --oneline --all`）
- **Inline Blame**：开关行内 blame
- **Settings...**：打开插件设置

### 4. Project 视图分支与推送 / 拉取状态

在 Project 文件树的项目根节点（以及作为 Git 仓库根的目录节点）上显示当前分支、待推送数量、可拉取更新数量和工作区改动标记，例如：

```
sample-repo  main ↑1 ↓1 ●
```

- 橙色加粗为当前分支名（分离 HEAD 时显示短 commit 并标注 `(detached)`）。
- `↑N`：本地领先上游 N 个提交，即有 N 个提交待推送；为 0 时灰色显示。
- `↓N`：落后上游 N 个提交，即有 N 个更新待拉取；为 0 时灰色显示。
- `●`：工作区存在未提交改动时显示。
- 鼠标悬停显示完整信息：分支、上游分支、To push（待推送）、Updates to pull（待拉取）、改动文件数。
- fetch / pull / push / 切换分支 / 提交后自动刷新。
- 可在设置中单独开关。

### 5. Project 视图文件状态着色

Project 视图中按 Git 状态给文件名着色：

| 状态 | 颜色 |
| --- | --- |
| Modified | 蓝色 |
| Added | 绿色 |
| Untracked | 棕黄色 |
| Deleted | 灰色 |
| Renamed | 青绿色 |
| Conflict | 红色 |

### 6. 多语言支持（i18n）

- 插件界面文案集中在资源包中：
  - `src/main/resources/messages/GitToolBoxBundle.properties`（默认英文）
  - `GitToolBoxBundle_zh_CN.properties`（简体中文）
  - `GitToolBoxBundle_zh_TW.properties`（繁体中文）
  - `GitToolBoxBundle_ja.properties`（日文）
  - `GitToolBoxBundle_ko.properties`（韩文）
  - `GitToolBoxBundle_ru.properties`（俄文）
  - `GitToolBoxBundle_es.properties`（西班牙文）
  - `GitToolBoxBundle_pt.properties`（葡萄牙文）
- 覆盖范围：Tools 菜单动作及说明、设置页、状态栏组件与悬停提示、状态栏快捷弹窗、Blame / Log 对话框、通知消息、Project 视图提示、相对时间（just now / x minutes ago 等）以及 git 命令错误提示。
- 跟随 IDE 语言环境自动切换：英文 IDE 显示英文，简体中文 IDE（`zh-CN`）显示简体中文，繁体中文 IDE（`zh-TW`）显示繁体中文，日文（`ja`）、韩文（`ko`）、俄文（`ru`）、西班牙文（`es`）、葡萄牙文（`pt` / `pt-BR`）同理。新增语言只需增加对应的 `GitToolBoxBundle_<locale>.properties` 文件。

### 7. 设置页

路径：**Settings → Tools → GitToolBox Lite**（或 Tools → GitToolBox → Settings...）。每个项目独立保存。

- 启用 / 禁用行内 blame
- 显示作者 / 日期 / 提交信息
- 使用相对时间；以及绝对时间格式（`java.time` pattern，默认 `yyyy-MM-dd HH:mm`）
- 提交信息最大长度（0 = 不限制，默认 100）
- Project 视图按 Git 状态着色开关
- Project 视图显示分支与 ahead/behind 数量开关
- 后台自动 fetch 开关与间隔（分钟，默认关闭；开启后按间隔对每个仓库执行 `git fetch --all --prune`）

## 实现说明

- 插件 ID：`com.local.gittoolbox`
- 源码结构：
  - `core/`：git 命令执行与 porcelain 输出解析（blame、status、log、last commit）、缓存服务、自动 fetch 服务
  - `ui/`：行内 blame 渲染、状态栏组件、弹出面板、Blame/Log 对话框、Project 视图装饰器
  - `settings/`：持久化设置与设置页
  - `actions/`：菜单动作
  - `GitToolBoxBundle.java`：基于 IntelliJ `DynamicBundle` 的资源包访问入口
- 不依赖第三方库，只调用本机 `git`；所有 git 调用设置 `GIT_TERMINAL_PROMPT=0` 避免卡在交互式认证，Pull/Push 认证需由 credential helper 或 SSH key 提前配置好。
- Blame / 状态读取在后台线程执行并带缓存，仓库变更、文件保存、`.git` 目录变化时自动失效刷新。

## 构建与测试

需要 JDK 25（IDEA 2026.2/2026.3 平台字节码版本为 Java 25）、Gradle 9.5.1、IntelliJ Platform Gradle Plugin 2.20.1。

```bash
# 运行单元测试与真实 git 仓库集成测试（22 个用例，含资源包一致性/多语言测试）
gradle test

# 构建离线安装包 build/distributions/GitToolBoxLite-1.3.0.zip（目标平台 IU 2026.3.1）
gradle buildPlugin

# 使用 JetBrains Plugin Verifier 校验与 IU-2026.3.1 和 IU-2026.2.2 的兼容性
gradle verifyPlugin
```

测试与验证结果：

- 22 个单元 / 集成测试全部通过（blame 解析、时间格式化、status 解析、真实 git 仓库端到端、八种语言资源包 key 一致性与翻译等）。
- JetBrains Plugin Verifier：`IU-263.8311.190`（2026.3.1）与 `IU-262.10315.125`（2026.2.2）均为 **Compatible**，无 deprecated API 使用记录。
- 真实 IntelliJ IDEA 2026.3.1 沙盒实测：1.3.0 安装包在真实 IntelliJ IDEA 2026.3.1 沙盒中正常加载（与官方 GitToolBox 600.3.9 共存），无插件错误日志；简体中文界面下状态栏相对时间与 Project 视图分支信息显示正常（1.2.0 截图实测「1 小时前」与 `sample-repo main ↑1 ↓1 ●`），新增语系通过单元测试验证资源包加载。

## 已知限制

- 行内 blame 绘制在当前行文本末尾；当行内容很长、可视区域较窄时，末尾文字可能被编辑区右边界裁剪。
- 编辑器尚未保存的修改不会立即反映到 blame 行号（保存后自动刷新）。
- Pull / Push 为非交互式命令，不会弹出账号密码输入框。
- Project 视图分支信息显示在项目根节点（及仓库根目录节点），多仓库项目中的嵌套仓库会在其仓库根目录节点显示。
- 仅针对 IntelliJ IDEA 2026.2 / 2026.3（build 262 / 263）构建与验证；更早或更高版本未做验证。
