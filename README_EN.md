# GitToolBox Lite

Language: [简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

A lightweight local Git assistant plugin for IntelliJ IDEA, inspired by the core features of [GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox), designed for offline installation. The UI supports English, Simplified Chinese, Traditional Chinese, Japanese, Korean, Russian, Spanish and Portuguese.

## Offline Installation

Package: `GitToolBoxLite-1.3.0.zip` (SHA-256: `c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`)

1. Open IntelliJ IDEA and go to **Settings / Preferences → Plugins**.
2. Click the gear icon in the Plugins toolbar → **Install Plugin from Disk...**.
3. Select `GitToolBoxLite-1.3.0.zip` and click **OK**.
4. Restart the IDE when prompted.

Requirements:

- IntelliJ IDEA **2026.2 – 2026.3.x** (`since-build = 262`, `until-build = 263.*`; built and verified against IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 and 2026.3.1 / build 263.8311.190 with JDK 25).
- The bundled **Git** plugin must be enabled.
- The `git` command line client must be installed (the Git path configured in IDEA is used first, otherwise `git` from PATH).

### Notice after first installation on 2026.3 (not an installation failure)

On IntelliJ IDEA 2026.3, after installing a plugin from disk, the IDE shows a one-time notification:

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

This is the new "plugin update source" notice introduced in 2026.3 — **it does not mean the installation failed**. The plugin is already loaded and working. You can handle it in either way:

- Click **Choose where to get updates from** in the notification and complete the wizard;
- Or run **Help → Find Action → Registry...**, uncheck `platform.enable.plugin.update.source.feature`, and restart the IDE.

### Coexistence with the official GitToolBox

Since 1.0.1, all action group, settings page, status bar widget and notification group IDs use the `LocalGitToolBox.*` prefix, fixing the `GitToolBox.Menu` action group ID conflict with the official GitToolBox plugin (`zielu.gittoolbox`) that triggered a `PluginException` on 2026.3. Both plugins can now be installed and started together, but their features overlap (status bar, inline blame, Project view coloring and branch decoration). Disable one of them if you do not need both to avoid duplicate UI.

## Features

### 1. Inline Blame in the Editor

The end of the caret line shows the last commit information for that line in grey italics, for example:

```
Alice, 1 year ago • Initial commit
```

- Updates as the caret moves; refreshes after switching files, saving edits, switching branches or committing.
- Uncommitted changes show as `You, just now • Uncommitted changes`.
- Author, date and commit message visibility, relative/absolute time format and maximum message length are configurable.

### 2. Status Bar Widget

The status bar shows the active repository and current line information, for example:

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- Branch name, ahead ↑ / behind ↓ counts, and `●` when the working tree has changes.
- After the vertical bar: blame summary of the caret line.
- Tooltip shows detailed info: upstream branch, ahead/behind, changed files, last commit, current line blame.
- Clicking the widget opens a quick popup with:
  - Branch, upstream, ahead/behind, changed files, last commit, current line blame
  - `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings` buttons
  - `Show inline blame` toggle

### 3. Tools Menu

Under **Tools → GitToolBox**:

- **Fetch All Repositories**: runs `git fetch --all --prune` for every repository in the project
- **Pull**: runs `git pull` for the current repository
- **Push**: runs `git push` for the current repository
- **Show File Blame**: table dialog with per-line blame of the current file (line, author, date, commit, summary, source line)
- **Show Repository Log**: dialog with recent commit graph (`git log --graph --decorate --oneline --all`)
- **Inline Blame**: toggle inline blame
- **Settings...**: open plugin settings

### 4. Project View Branch and Push / Pull Status

The project root node (and any directory node that is a Git repository root) in the Project tree shows the current branch, commits to push, updates to pull and working tree marker, for example:

```
sample-repo  main ↑1 ↓1 ●
```

- Bold orange branch name (detached HEAD shows the short commit with `(detached)`).
- `↑N`: commits ahead of upstream (to push); shown in grey when 0.
- `↓N`: commits behind upstream (updates to pull); shown in grey when 0.
- `●`: shown when the working tree has uncommitted changes.
- Tooltip shows branch, upstream, To push, Updates to pull and changed files.
- Refreshes automatically after fetch / pull / push / branch switch / commit.
- Can be toggled independently in settings.

### 5. Project View File Status Coloring

File names in the Project view are colored by Git working tree status:

| Status | Color |
| --- | --- |
| Modified | Blue |
| Added | Green |
| Untracked | Brown-yellow |
| Deleted | Grey |
| Renamed | Teal |
| Conflict | Red |

### 6. Internationalization (i18n)

- All UI strings live in resource bundles:
  - `src/main/resources/messages/GitToolBoxBundle.properties` (default English)
  - `GitToolBoxBundle_zh_CN.properties` (Simplified Chinese)
  - `GitToolBoxBundle_zh_TW.properties` (Traditional Chinese)
  - `GitToolBoxBundle_ja.properties` (Japanese)
  - `GitToolBoxBundle_ko.properties` (Korean)
  - `GitToolBoxBundle_ru.properties` (Russian)
  - `GitToolBoxBundle_es.properties` (Spanish)
  - `GitToolBoxBundle_pt.properties` (Portuguese)
- Covered: Tools menu actions and descriptions, settings page, status bar widget and tooltip, popup, Blame / Log dialogs, notifications, Project view tooltips, relative time (just now / x minutes ago etc.) and git command errors.
- Follows the IDE locale automatically: English IDE shows English, Simplified Chinese IDE (`zh-CN`) shows Simplified Chinese, Traditional Chinese IDE (`zh-TW`) shows Traditional Chinese, and likewise for Japanese (`ja`), Korean (`ko`), Russian (`ru`), Spanish (`es`) and Portuguese (`pt` / `pt-BR`). Additional languages can be added by providing a `GitToolBoxBundle_<locale>.properties` file.

### 7. Settings Page

Path: **Settings → Tools → GitToolBox Lite** (or Tools → GitToolBox → Settings...). Stored per project.

- Enable / disable inline blame
- Show author / date / commit message
- Use relative time; and absolute time pattern (`java.time` pattern, default `yyyy-MM-dd HH:mm`)
- Max commit message length (0 = unlimited, default 100)
- Project view status coloring toggle
- Project view branch / ahead / behind toggle
- Background auto-fetch toggle and interval in minutes (disabled by default; runs `git fetch --all --prune` for every repository at each interval)

## Implementation Notes

- Plugin ID: `com.local.gittoolbox`
- Source layout:
  - `core/`: git invocation and porcelain parsing (blame, status, log, last commit), cache services, auto-fetch service
  - `ui/`: inline blame renderer, status bar widget, popup, Blame/Log dialogs, Project view decorator
  - `settings/`: persistent settings and settings page
  - `actions/`: menu actions
  - `GitToolBoxBundle.java`: IntelliJ `DynamicBundle` entry point for the resource bundles
- No third-party dependencies; only local `git` is invoked. Every git call sets `GIT_TERMINAL_PROMPT=0` to avoid interactive authentication prompts; Pull/Push authentication must be configured beforehand via credential helper or SSH keys.
- Blame / status loading runs on background threads with caching and invalidates automatically on repository changes, file saves and `.git` directory changes.

## Build and Test

Requires JDK 25 (IntelliJ 2026.2/2026.3 platform bytecode targets Java 25), Gradle 9.5.1 and IntelliJ Platform Gradle Plugin 2.20.1.

```bash
# Run unit tests and real git repository integration tests (22 tests, including bundle consistency / i18n tests)
gradle test

# Build offline package build/distributions/GitToolBoxLite-1.3.0.zip (target platform IU 2026.3.1)
gradle buildPlugin

# Verify compatibility with IU-2026.3.1 and IU-2026.2.2 using JetBrains Plugin Verifier
gradle verifyPlugin
```

Test and verification results:

- All 22 unit / integration tests pass (blame parsing, date formatting, status parsing, real git repository end-to-end tests, key parity and translations for the eight language bundles).
- JetBrains Plugin Verifier: **Compatible** on both `IU-263.8311.190` (2026.3.1) and `IU-262.10315.125` (2026.2.2), with no deprecated API usages.
- Real IntelliJ IDEA 2026.3.1 sandbox: the 1.3.0 package loads cleanly in a real IntelliJ IDEA 2026.3.1 sandbox (alongside official GitToolBox 600.3.9) with no plugin errors; the Simplified Chinese UI was screenshot-verified on 1.2.0 (status bar `1 小时前`, Project view `sample-repo main ↑1 ↓1 ●`), and bundle loading for the new locales is covered by unit tests.

## Known Limitations

- Inline blame is painted at the end of the line; on long lines with a narrow editor, the tail text may be clipped by the editor boundary.
- Unsaved editor changes are not reflected in line numbers for blame until saved (it refreshes after saving).
- Pull / Push are non-interactive commands and do not show credential prompts.
- Project view branch info is shown on the project root node (and repository root directory nodes); nested repositories in multi-repo projects are shown at their repository root directory.
- Built and verified only for IntelliJ IDEA 2026.2 / 2026.3 (build 262 / 263); earlier or newer versions are untested.
