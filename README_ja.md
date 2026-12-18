# GitToolBox Lite

言語：[简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

[GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox) の主要体験を参考にした、オフラインインストール対応の軽量なローカル IntelliJ IDEA 向け Git 補助プラグインです。UI は英語、簡体字中国語、繁体字中国語、日本語、韓国語、ロシア語、スペイン語、ポルトガル語に対応しています。

## オフラインインストール

パッケージ：`GitToolBoxLite-1.3.0.zip`（SHA-256：`c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`）

1. IntelliJ IDEA を開き、**Settings / Preferences → Plugins** に移動します。
2. プラグイン一覧右上の歯車アイコン → **Install Plugin from Disk...** をクリックします。
3. `GitToolBoxLite-1.3.0.zip` を選択し、**OK** をクリックします。
4. プロンプトに従って IDEA を再起動します。

動作要件：

- IntelliJ IDEA **2026.2 – 2026.3.x**（`since-build = 262`、`until-build = 263.*`；IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 と 2026.3.1 / build 263.8311.190 + JDK 25 でビルド・検証・実機テスト済み）。
- IDEA 同梱の **Git** プラグインが有効であること。
- ローカルに `git` コマンドラインツールがインストールされていること（IDEA で設定した Git パスを優先し、見つからない場合は PATH の `git` を使用します）。

### 2026.3 での初回インストール後に表示される通知（インストール失敗ではありません）

IntelliJ IDEA 2026.3 では、ディスクからオフラインでプラグインをインストールすると、右下に一度だけ通知が表示されます。

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

これは 2026.3 で追加された「プラグインの更新元」の通知であり、**インストール失敗ではありません**。プラグインは既に読み込まれて動作しています。次のいずれかで対応できます。

- 通知の **Choose where to get updates from** をクリックし、ウィザードで更新元を選択する（オフライン利用なら無視または閉じても可）。
- または **Help → Find Action → Registry...** を実行し、`platform.enable.plugin.update.source.feature` のチェックを外して IDEA を再起動する。

### 公式 GitToolBox との共存

1.0.1 以降、本プラグインのアクショングループ、設定ページ、ステータスバーウィジェット、通知グループの ID はすべて `LocalGitToolBox.*` プレフィックスに変更されています。これにより、公式 GitToolBox プラグイン（`zielu.gittoolbox`）との `GitToolBox.Menu` アクショングループ ID の競合（2026.3 で `PluginException` を引き起こす）を修正しました。両方を同時にインストール・起動できますが、機能が重複する（ステータスバーウィジェット、インライン blame、Project ビューの色分けとブランチ表示）ため、不要な場合は一方を無効化して重複表示を避けてください。

## 機能

### 1. エディターのインライン Blame

キャレット行の末尾に、その行の最後のコミット情報がグレーの斜体で表示されます。例：

```
Alice, 1 year ago • Initial commit
```

- キャレットを移動するとリアルタイムに切り替わります。ファイル切替、編集保存、ブランチ切替、コミット後に自動更新されます。
- 未コミットの変更は `You, just now • Uncommitted changes`（日本語 UI では `あなた, たった今 • 未コミットの変更`）と表示されます。
- 設定で作者、日付、コミットメッセージの表示を個別に切り替えられ、相対／絶対時刻の形式とメッセージの最大長も設定できます。
- Windows では VFS イベントパス（`/`）とローカルパス（`\\`）の区切り文字および大文字小文字の違いを正しく処理します。

### 2. ステータスバーウィジェット

ステータスバー右側に現在のリポジトリと現在行の情報を表示します。例：

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- ブランチ名、ahead ↑ / behind ↓ の件数、作業ツリーに変更がある場合は `●`。
- 縦線の右側はキャレット行の blame 概要。
- マウスを重ねると詳細（アップストリームブランチ、ahead / behind、変更ファイル数、最終コミット、現在行の blame）を表示。
- ウィジェットをクリックするとクイックパネルが開き、次を表示：
  - ブランチ、アップストリーム、ahead / behind、変更ファイル数、最終コミット、現在行の blame
  - `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings` ボタン
  - `Show inline blame` クイックトグル

### 3. Tools メニュー

**Tools → GitToolBox** に以下を提供します。

- **Fetch All Repositories**：プロジェクト内すべてのリポジトリで `git fetch --all --prune` を実行
- **Pull**：現在のリポジトリで `git pull` を実行
- **Push**：現在のリポジトリで `git push` を実行
- **Show File Blame**：現在のファイルの行単位 blame をテーブルダイアログで表示（行番号、作者、日時、コミット、概要、ソース行）
- **Show Repository Log**：最近のコミットグラフ（`git log --graph --decorate --oneline --all`）をテキストダイアログで表示
- **Inline Blame**：インライン blame の切替
- **Settings...**：プラグイン設定を開く

### 4. Project ビューのブランチとプッシュ／プル状態

Project ツリーのプロジェクトルートノード（および Git リポジトリのルートディレクトリノード）に、現在のブランチ、プッシュ待ち件数、プル待ち更新件数、作業ツリーの変更マークを表示します。例：

```
sample-repo  main ↑1 ↓1 ●
```

- 太字オレンジが現在のブランチ名（detached HEAD の場合は短縮コミットと `(detached)` を表示）。
- `↑N`：アップストリームより N コミット進んでいる（プッシュ待ち N 件）。0 の場合はグレー表示。
- `↓N`：アップストリームより N コミット遅れている（プル待ち更新 N 件）。0 の場合はグレー表示。
- `●`：作業ツリーに未コミットの変更がある場合に表示。
- マウスを重ねるとブランチ、アップストリーム、To push（プッシュ待ち）、Updates to pull（プル待ち更新）、変更ファイル数を表示。
- fetch / pull / push / ブランチ切替 / コミット後に自動更新。
- 設定で個別に切り替え可能。

### 5. Project ビューのファイル状態の色分け

Project ビューでは Git の作業ツリー状態に応じてファイル名を色分けします。

| 状態 | 色 |
| --- | --- |
| Modified | 青 |
| Added | 緑 |
| Untracked | 黄褐色 |
| Deleted | グレー |
| Renamed | 青緑 |
| Conflict | 赤 |

### 6. 多言語対応（i18n）

- UI 文字列はすべてリソースバンドルに集約されています：
  - `src/main/resources/messages/GitToolBoxBundle.properties`（デフォルト英語）
  - `GitToolBoxBundle_zh_CN.properties`（簡体字中国語）
  - `GitToolBoxBundle_zh_TW.properties`（繁体字中国語）
  - `GitToolBoxBundle_ja.properties`（日本語）
  - `GitToolBoxBundle_ko.properties`（韓国語）
  - `GitToolBoxBundle_ru.properties`（ロシア語）
  - `GitToolBoxBundle_es.properties`（スペイン語）
  - `GitToolBoxBundle_pt.properties`（ポルトガル語）
- 対象範囲：Tools メニューのアクションと説明、設定ページ、ステータスバーウィジェットとツールチップ、ステータスバーのクイックパネル、Blame / Log ダイアログ、通知メッセージ、Project ビューのツールチップ、相対時間（just now / x minutes ago など）、git コマンドのエラー表示。
- IDE のロケールに自動追従：英語 IDE は英語、簡体字中国語 IDE（`zh-CN`）は簡体字中国語、繁体字中国語 IDE（`zh-TW`）は繁体字中国語、日本語（`ja`）、韓国語（`ko`）、ロシア語（`ru`）、スペイン語（`es`）、ポルトガル語（`pt` / `pt-BR`）も同様。新しい言語は `GitToolBoxBundle_<locale>.properties` を追加するだけで対応できます。

### 7. 設定ページ

パス：**Settings → Tools → GitToolBox Lite**（または Tools → GitToolBox → Settings...）。プロジェクトごとに保存されます。

- インライン blame の有効／無効
- 作者／日付／コミットメッセージの表示
- 相対時間の使用、および絶対時刻の形式（`java.time` パターン、デフォルト `yyyy-MM-dd HH:mm`）
- コミットメッセージの最大長（0 = 無制限、デフォルト 100）
- Project ビューの状態別色分けの切替
- Project ビューのブランチと ahead/behind 件数表示の切替
- バックグラウンド自動 fetch の切替と間隔（分、デフォルト無効。有効にすると各間隔で全リポジトリに `git fetch --all --prune` を実行）

## 実装メモ

- プラグイン ID：`com.local.gittoolbox`
- ソース構成：
  - `core/`：git コマンド実行と porcelain 出力の解析（blame、status、log、last commit）、キャッシュサービス、自動 fetch サービス
  - `ui/`：インライン blame 描画、ステータスバーウィジェット、クイックパネル、Blame/Log ダイアログ、Project ビューデコレーター
  - `settings/`：永続化設定と設定ページ
  - `actions/`：メニューアクション
  - `GitToolBoxBundle.java`：IntelliJ `DynamicBundle` ベースのリソースバンドル入口
- サードパーティライブラリに依存せず、ローカルの `git` のみを呼び出します。すべての git 呼び出しに `GIT_TERMINAL_PROMPT=0` を設定し対話的な認証で止まらないようにしています。Pull/Push の認証は credential helper や SSH キーを事前に設定してください。
- Blame / 状態の読み込みはバックグラウンドスレッドで実行しキャッシュします。リポジトリの変更、ファイル保存、`.git` ディレクトリの変更で自動的に無効化して更新します。

## ビルドとテスト

JDK 25（IDEA 2026.2/2026.3 プラットフォームのバイトコードは Java 25）、Gradle 9.5.1、IntelliJ Platform Gradle Plugin 2.20.1 が必要です。

```bash
# 単体テストと実際の git リポジトリ統合テストを実行（22 件、リソースバンドル整合性／多言語テストを含む）
gradle test

# オフラインパッケージ build/distributions/GitToolBoxLite-1.3.0.zip をビルド（ターゲット IU 2026.3.1）
gradle buildPlugin

# JetBrains Plugin Verifier で IU-2026.3.1 と IU-2026.2.2 との互換性を検証
gradle verifyPlugin
```

テストと検証結果：

- 22 件の単体／統合テストがすべて成功（blame 解析、時刻フォーマット、status 解析、実際の git リポジトリのエンドツーエンド、8 言語のリソースバンドルのキー整合性と翻訳など）。
- JetBrains Plugin Verifier：`IU-263.8311.190`（2026.3.1）と `IU-262.10315.125`（2026.2.2）の両方で **Compatible**、deprecated API の使用はありません。
- 実際の IntelliJ IDEA 2026.3.1 サンドボックス：1.3.0 パッケージは実際の IntelliJ IDEA 2026.3.1 サンドボックスで正常に読み込まれ（公式 GitToolBox 600.3.9 と共存）、プラグインエラーはありません。簡体字中国語 UI の表示（ステータスバーの `1 小时前`、Project ビューの `sample-repo main ↑1 ↓1 ●`）は 1.2.0 のスクリーンショットで確認済みで、新しい言語のリソースバンドル読み込みは単体テストで検証しています。

## 既知の制限

- インライン blame は行末に描画されるため、行が長く表示領域が狭い場合、末尾の文字がエディターの右端でクリップされることがあります。
- エディターの未保存の変更は保存するまで blame の行番号に反映されません（保存後に自動更新）。
- Pull / Push は非対話コマンドであり、認証情報の入力ダイアログは表示されません。
- Project ビューのブランチ情報はプロジェクトルートノード（およびリポジトリルートのディレクトリノード）に表示されます。マルチリポジトリプロジェクトのネストしたリポジトリは、そのリポジトリルートのディレクトリノードに表示されます。
- IntelliJ IDEA 2026.2 / 2026.3（build 262 / 263）のみを対象にビルド・検証済みです。それ以前や新しいバージョンは未検証です。
