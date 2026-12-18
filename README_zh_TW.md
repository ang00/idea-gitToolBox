# GitToolBox Lite

語言：[简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

一個輕量的本機 IntelliJ IDEA Git 輔助外掛，參考 [GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox) 的核心體驗實作，可離線安裝使用。介面支援英文、簡體中文、繁體中文、日文、韓文、俄文、西班牙文與葡萄牙文。

## 離線安裝

安裝包：`GitToolBoxLite-1.3.0.zip`（SHA-256：`c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`）

1. 開啟 IntelliJ IDEA，進入 **Settings / Preferences → Plugins**（設定 → 外掛）。
2. 點擊外掛清單右上角齒輪圖示 → **Install Plugin from Disk...**（從磁碟安裝外掛）。
3. 選擇 `GitToolBoxLite-1.3.0.zip`，點擊 **OK**。
4. 依提示重新啟動 IDEA。

環境需求：

- IntelliJ IDEA **2026.2 – 2026.3.x**（`since-build = 262`，`until-build = 263.*`；已在 IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 與 2026.3.1 / build 263.8311.190 + JDK 25 上建置、驗證並實測）。
- IDEA 內建的 **Git** 外掛已啟用。
- 本機已安裝 `git` 命令列工具（優先使用 IDEA 中設定的 Git 路徑，找不到時回退到 PATH 中的 `git`）。

### 2026.3 首次安裝後的提示（不是安裝失敗）

在 IntelliJ IDEA 2026.3 中，從磁碟離線安裝外掛後，IDE 右下角會跳出一次提示：

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

這是 2026.3 新增的「外掛更新來源」提醒，**不代表外掛安裝失敗**。外掛此時已成功載入並可使用。處理方式任選其一：

- 點擊提示裡的 **Choose where to get updates from** 並依精靈選擇更新來源（離線自用可忽略或關閉提示）；
- 或執行 **Help → Find Action → Registry...**，取消勾選 `platform.enable.plugin.update.source.feature`，然後重新啟動 IDEA。

### 與官方 GitToolBox 共存

1.0.1 起已將本外掛的動作群組、設定頁、狀態列元件、通知群組 ID 全部改為 `LocalGitToolBox.*` 前綴，修復了舊版本與官方 GitToolBox 外掛（`zielu.gittoolbox`）在 `GitToolBox.Menu` 動作群組 ID 上的衝突（該衝突會在 2026.3 中觸發 `PluginException`）。現在兩者可以同時安裝和啟動；但功能有重疊（狀態列元件、行內 blame、Project 檢視著色與分支顯示），如不需要可停用其中一個，避免重複顯示。

## 功能

### 1. 編輯器行內 Blame（Inline Blame）

游標所在行行尾會以灰色斜體顯示該行最後一次提交資訊，例如：

```
Alice, 1 year ago • Initial commit
```

- 移動游標時即時切換；切換檔案、編輯儲存、切換分支 / 提交後自動重新整理。
- 未提交的變更顯示為 `You, just now • Uncommitted changes`（繁體中文介面顯示為 `你, 剛剛 • 未提交的變更`）。
- 支援在設定中分別開關作者、日期、提交資訊，以及相對 / 絕對時間格式和訊息最大長度。
- Windows 下已正確處理 VFS 事件路徑（`/`）與本機路徑（`\\`）的分隔符及大小寫差異。

### 2. 狀態列元件（Status Bar Widget）

狀態列右側顯示目前儲存庫與目前行資訊，例如：

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- 分支名稱、ahead ↑ / behind ↓ 數量、`●` 表示工作區有變更。
- 分隔線後為目前游標行的 blame 摘要。
- 滑鼠移過顯示詳細資訊：上游分支、ahead / behind、變更檔案數、最近一次提交、目前行 blame。
- 點擊狀態列元件彈出快速面板，包含：
  - 分支、上游、ahead / behind、變更檔案數、最近提交、目前行 blame
  - `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings` 按鈕
  - `Show inline blame` 快速開關

### 3. Tools 選單

**Tools → GitToolBox** 下提供：

- **Fetch All Repositories**：對專案內所有儲存庫執行 `git fetch --all --prune`
- **Pull**：對目前儲存庫執行 `git pull`
- **Push**：對目前儲存庫執行 `git push`
- **Show File Blame**：以表格對話方塊展示目前檔案逐行 blame（行號、作者、時間、提交、摘要、原始碼行）
- **Show Repository Log**：以圖形化文字對話方塊展示最近提交拓撲（`git log --graph --decorate --oneline --all`）
- **Inline Blame**：開關行內 blame
- **Settings...**：開啟外掛設定

### 4. Project 檢視分支與推送 / 拉取狀態

在 Project 檔案樹的專案根節點（以及作為 Git 儲存庫根目錄的目錄節點）上顯示目前分支、待推送數量、可拉取更新數量和差距標記，例如：

```
sample-repo  main ↑1 ↓1 ●
```

- 橘色粗體為目前分支名稱（分離 HEAD 時顯示短 commit 並標註 `(detached)`）。
- `↑N`：本機領先上游 N 個提交，即有 N 個提交待推送；為 0 時以灰色顯示。
- `↓N`：落後上游 N 個提交，即有 N 個更新待拉取；為 0 時以灰色顯示。
- `●`：工作區存在未提交變更時顯示。
- 滑鼠移過顯示完整資訊：分支、上游分支、To push（待推送）、Updates to pull（待拉取）、變更檔案數。
- fetch / pull / push / 切換分支 / 提交後自動重新整理。
- 可在設定中單獨開關。

### 5. Project 檢視檔案狀態著色

Project 檢視中依 Git 狀態為檔案名稱著色：

| 狀態 | 顏色 |
| --- | --- |
| Modified | 藍色 |
| Added | 綠色 |
| Untracked | 棕黃色 |
| Deleted | 灰色 |
| Renamed | 青綠色 |
| Conflict | 紅色 |

### 6. 多語言支援（i18n）

- 外掛介面文字集中在資源包中：
  - `src/main/resources/messages/GitToolBoxBundle.properties`（預設英文）
  - `GitToolBoxBundle_zh_CN.properties`（簡體中文）
  - `GitToolBoxBundle_zh_TW.properties`（繁體中文）
  - `GitToolBoxBundle_ja.properties`（日文）
  - `GitToolBoxBundle_ko.properties`（韓文）
  - `GitToolBoxBundle_ru.properties`（俄文）
  - `GitToolBoxBundle_es.properties`（西班牙文）
  - `GitToolBoxBundle_pt.properties`（葡萄牙文）
- 涵蓋範圍：Tools 選單動作及說明、設定頁、狀態列元件與懸停提示、狀態列快速彈窗、Blame / Log 對話方塊、通知訊息、Project 檢視提示、相對時間（just now / x minutes ago 等）以及 git 命令錯誤提示。
- 跟隨 IDE 語言環境自動切換：英文 IDE 顯示英文，簡體中文 IDE（`zh-CN`）顯示簡體中文，繁體中文 IDE（`zh-TW`）顯示繁體中文，日文（`ja`）、韓文（`ko`）、俄文（`ru`）、西班牙文（`es`）、葡萄牙文（`pt` / `pt-BR`）亦同。新增語言只需增加對應的 `GitToolBoxBundle_<locale>.properties` 檔案。

### 7. 設定頁

路徑：**Settings → Tools → GitToolBox Lite**（或 Tools → GitToolBox → Settings...）。每個專案獨立儲存。

- 啟用 / 停用行內 blame
- 顯示作者 / 日期 / 提交訊息
- 使用相對時間；以及絕對時間格式（`java.time` pattern，預設 `yyyy-MM-dd HH:mm`）
- 提交訊息最大長度（0 = 不限制，預設 100）
- Project 檢視依 Git 狀態著色開關
- Project 檢視顯示分支與 ahead/behind 數量開關
- 背景自動 fetch 開關與間隔（分鐘，預設關閉；開啟後依間隔對每個儲存庫執行 `git fetch --all --prune`）

## 實作說明

- 外掛 ID：`com.local.gittoolbox`
- 原始碼結構：
  - `core/`：git 命令執行與 porcelain 輸出解析（blame、status、log、last commit）、快取服務、自動 fetch 服務
  - `ui/`：行內 blame 繪製、狀態列元件、彈出面板、Blame/Log 對話方塊、Project 檢視裝飾器
  - `settings/`：持久化設定與設定頁
  - `actions/`：選單動作
  - `GitToolBoxBundle.java`：基於 IntelliJ `DynamicBundle` 的資源包存取入口
- 不依賴第三方函式庫，只呼叫本機 `git`；所有 git 呼叫設定 `GIT_TERMINAL_PROMPT=0` 避免卡在互動式驗證，Pull/Push 驗證需由 credential helper 或 SSH key 提前設定好。
- Blame / 狀態讀取在背景執行緒執行並帶快取，儲存庫變更、檔案儲存、`.git` 目錄變更時自動失效重新整理。

## 建置與測試

需要 JDK 25（IDEA 2026.2/2026.3 平台位元組碼版本為 Java 25）、Gradle 9.5.1、IntelliJ Platform Gradle Plugin 2.20.1。

```bash
# 執行單元測試與真實 git 儲存庫整合測試（22 個用例，含資源包一致性/多語言測試）
gradle test

# 建置離線安裝包 build/distributions/GitToolBoxLite-1.3.0.zip（目標平台 IU 2026.3.1）
gradle buildPlugin

# 使用 JetBrains Plugin Verifier 校驗與 IU-2026.3.1 和 IU-2026.2.2 的相容性
gradle verifyPlugin
```

測試與驗證結果：

- 22 個單元 / 整合測試全部通過（blame 解析、時間格式化、status 解析、真實 git 儲存庫端對端、八種語系資源包 key 一致性與翻譯等）。
- JetBrains Plugin Verifier：`IU-263.8311.190`（2026.3.1）與 `IU-262.10315.125`（2026.2.2）均為 **Compatible**，無 deprecated API 使用記錄。
- 真實 IntelliJ IDEA 2026.3.1 沙盒實測：1.3.0 安裝包在真實 IntelliJ IDEA 2026.3.1 沙盒中正常載入（與官方 GitToolBox 600.3.9 共存），無外掛錯誤日誌；簡體中文介面下狀態列相對時間與 Project 檢視分支資訊顯示正常（1.2.0 截圖實測「1 小時前」與 `sample-repo main ↑1 ↓1 ●`），新增語系透過單元測試驗證資源包載入。

## 已知限制

- 行內 blame 繪製在目前行文字末尾；當行內容很長、可視區域較窄時，末尾文字可能被編輯區右邊界裁切。
- 編輯器尚未儲存的修改不會立即反映到 blame 行號（儲存後自動重新整理）。
- Pull / Push 為非互動式命令，不會彈出帳號密碼輸入框。
- Project 檢視分支資訊顯示在專案根節點（及儲存庫根目錄節點），多儲存庫專案中的巢狀儲存庫會在其儲存庫根目錄節點顯示。
- 僅針對 IntelliJ IDEA 2026.2 / 2026.3（build 262 / 263）建置與驗證；更早或更高版本未做驗證。
