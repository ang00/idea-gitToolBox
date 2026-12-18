# GitToolBox Lite

언어: [简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

[GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox)의 핵심 경험을 참고하여 오프라인 설치를 지원하도록 만든 가벼운 로컬 IntelliJ IDEA Git 보조 플러그인입니다. UI는 영어, 중국어 간체, 중국어 번체, 일본어, 한국어, 러시아어, 스페인어, 포르투갈어를 지원합니다.

## 오프라인 설치

패키지: `GitToolBoxLite-1.3.0.zip` (SHA-256: `c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`)

1. IntelliJ IDEA를 열고 **Settings / Preferences → Plugins**로 이동합니다.
2. 플러그인 목록 오른쪽 위의 톱니바퀴 아이콘 → **Install Plugin from Disk...**를 클릭합니다.
3. `GitToolBoxLite-1.3.0.zip`을 선택하고 **OK**를 클릭합니다.
4. 안내에 따라 IDEA를 다시 시작합니다.

환경 요구 사항:

- IntelliJ IDEA **2026.2 – 2026.3.x** (`since-build = 262`, `until-build = 263.*`; IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 및 2026.3.1 / build 263.8311.190 + JDK 25에서 빌드·검증·실측 완료).
- IDEA에 포함된 **Git** 플러그인이 활성화되어 있어야 합니다.
- 로컬에 `git` 명령줄 도구가 설치되어 있어야 합니다(IDEA에 설정된 Git 경로를 우선 사용하고, 없으면 PATH의 `git`을 사용).

### 2026.3 첫 설치 후 알림(설치 실패 아님)

IntelliJ IDEA 2026.3에서 디스크에서 오프라인으로 플러그인을 설치하면 IDE 오른쪽 아래에 한 번 알림이 표시됩니다.

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

이는 2026.3에 새로 추가된 "플러그인 업데이트 소스" 알림이며 **설치 실패가 아닙니다**. 플러그인은 이미 정상적으로 로드되어 동작합니다. 다음 중 하나로 처리하세요.

- 알림의 **Choose where to get updates from**을 클릭하고 마법사에서 업데이트 소스를 선택합니다(오프라인 전용이라면 무시하거나 닫아도 됩니다).
- 또는 **Help → Find Action → Registry...**를 실행하고 `platform.enable.plugin.update.source.feature`를 선택 해제한 뒤 IDEA를 다시 시작합니다.

### 공식 GitToolBox와 공존

1.0.1부터 이 플러그인의 액션 그룹, 설정 페이지, 상태 표시줄 위젯, 알림 그룹 ID를 모두 `LocalGitToolBox.*` 접두사로 변경하여, 공식 GitToolBox 플러그인(`zielu.gittoolbox`)과 `GitToolBox.Menu` 액션 그룹 ID가 충돌하던 문제(2026.3에서 `PluginException` 발생)를 수정했습니다. 이제 두 플러그인을 함께 설치하고 시작할 수 있지만, 기능이 겹치므로(상태 표시줄 위젯, 인라인 blame, Project 뷰 색상 및 브랜치 표시) 필요하지 않다면 하나를 비활성화하여 중복 표시를 피하세요.

## 기능

### 1. 편집기 인라인 Blame

커서가 있는 줄 끝에 해당 줄의 마지막 커밋 정보를 회색 기울임꼴로 표시합니다. 예:

```
Alice, 1 year ago • Initial commit
```

- 커서를 이동하면 실시간으로 전환되며, 파일 전환, 편집 저장, 브랜치 전환, 커밋 후 자동으로 새로 고쳐집니다.
- 커밋되지 않은 변경 사항은 `You, just now • Uncommitted changes`(한국어 UI에서는 `나, 방금 전 • 커밋되지 않은 변경 사항`)로 표시됩니다.
- 설정에서 작성자, 날짜, 커밋 메시지 표시를 각각 켜거나 끌 수 있으며, 상대/절대 시간 형식과 메시지 최대 길이도 설정할 수 있습니다.
- Windows에서 VFS 이벤트 경로(`/`)와 로컬 경로(`\\`)의 구분자 및 대소문자 차이를 올바르게 처리합니다.

### 2. 상태 표시줄 위젯

상태 표시줄 오른쪽에 현재 저장소와 현재 줄 정보를 표시합니다. 예:

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- 브랜치 이름, ahead ↑ / behind ↓ 수, 작업 트리에 변경 사항이 있으면 `●`.
- 세로 구분선 뒤에는 커서 줄의 blame 요약.
- 마우스를 올리면 자세한 정보 표시: 업스트림 브랜치, ahead / behind, 변경된 파일 수, 최근 커밋, 현재 줄 blame.
- 위젯을 클릭하면 빠른 패널이 열리며 다음을 포함합니다:
  - 브랜치, 업스트림, ahead / behind, 변경된 파일 수, 최근 커밋, 현재 줄 blame
  - `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings` 버튼
  - `Show inline blame` 빠른 전환

### 3. Tools 메뉴

**Tools → GitToolBox** 아래에 다음을 제공합니다.

- **Fetch All Repositories**: 프로젝트의 모든 저장소에서 `git fetch --all --prune` 실행
- **Pull**: 현재 저장소에서 `git pull` 실행
- **Push**: 현재 저장소에서 `git push` 실행
- **Show File Blame**: 현재 파일의 줄별 blame을 표 형식 대화상자로 표시(줄 번호, 작성자, 시간, 커밋, 요약, 소스 줄)
- **Show Repository Log**: 최근 커밋 그래프(`git log --graph --decorate --oneline --all`)를 텍스트 대화상자로 표시
- **Inline Blame**: 인라인 blame 전환
- **Settings...**: 플러그인 설정 열기

### 4. Project 뷰 브랜치 및 푸시/풀 상태

Project 트리의 프로젝트 루트 노드(및 Git 저장소 루트 디렉터리 노드)에 현재 브랜치, 푸시 대기 수, 풀 대기 업데이트 수, 작업 트리 변경 표시를 보여줍니다. 예:

```
sample-repo  main ↑1 ↓1 ●
```

- 주황색 굵은 글씨가 현재 브랜치 이름(detached HEAD이면 짧은 커밋과 `(detached)` 표시).
- `↑N`: 업스트림보다 N개 앞선 커밋(푸시 대기 N개). 0이면 회색 표시.
- `↓N`: 업스트림보다 N개 뒤처진 커밋(풀 대기 업데이트 N개). 0이면 회색 표시.
- `●`: 작업 트리에 커밋되지 않은 변경이 있을 때 표시.
- 마우스를 올리면 브랜치, 업스트림, To push(푸시 대기), Updates to pull(풀 대기 업데이트), 변경된 파일 수 표시.
- fetch / pull / push / 브랜치 전환 / 커밋 후 자동으로 새로 고쳐집니다.
- 설정에서 각각 켜거나 끌 수 있습니다.

### 5. Project 뷰 파일 상태 색상

Project 뷰에서 Git 작업 트리 상태에 따라 파일 이름에 색상을 입힙니다.

| 상태 | 색상 |
| --- | --- |
| Modified | 파랑 |
| Added | 초록 |
| Untracked | 갈색-노랑 |
| Deleted | 회색 |
| Renamed | 청록 |
| Conflict | 빨강 |

### 6. 다국어 지원(i18n)

- 모든 UI 문자열은 리소스 번들에 모여 있습니다:
  - `src/main/resources/messages/GitToolBoxBundle.properties`(기본 영어)
  - `GitToolBoxBundle_zh_CN.properties`(중국어 간체)
  - `GitToolBoxBundle_zh_TW.properties`(중국어 번체)
  - `GitToolBoxBundle_ja.properties`(일본어)
  - `GitToolBoxBundle_ko.properties`(한국어)
  - `GitToolBoxBundle_ru.properties`(러시아어)
  - `GitToolBoxBundle_es.properties`(스페인어)
  - `GitToolBoxBundle_pt.properties`(포르투갈어)
- 지원 범위: Tools 메뉴 작업 및 설명, 설정 페이지, 상태 표시줄 위젯과 툴팁, 상태 표시줄 빠른 패널, Blame / Log 대화상자, 알림 메시지, Project 뷰 툴팁, 상대 시간(just now / x minutes ago 등), git 명령 오류 메시지.
- IDE 언어 환경을 자동으로 따릅니다. 영어 IDE는 영어, 중국어 간체 IDE(`zh-CN`)는 중국어 간체, 중국어 번체 IDE(`zh-TW`)는 중국어 번체, 일본어(`ja`), 한국어(`ko`), 러시아어(`ru`), 스페인어(`es`), 포르투갈어(`pt` / `pt-BR`)도 동일합니다. 새 언어는 `GitToolBoxBundle_<locale>.properties` 파일만 추가하면 됩니다.

### 7. 설정 페이지

경로: **Settings → Tools → GitToolBox Lite**(또는 Tools → GitToolBox → Settings...). 프로젝트별로 저장됩니다.

- 인라인 blame 사용/사용 안 함
- 작성자 / 날짜 / 커밋 메시지 표시
- 상대 시간 사용, 절대 시간 형식(`java.time` 패턴, 기본값 `yyyy-MM-dd HH:mm`)
- 커밋 메시지 최대 길이(0 = 제한 없음, 기본값 100)
- Project 뷰 상태별 색상 표시 전환
- Project 뷰 브랜치 및 ahead/behind 수 표시 전환
- 백그라운드 자동 fetch 전환 및 간격(분, 기본 비활성화; 활성화하면 간격마다 모든 저장소에서 `git fetch --all --prune` 실행)

## 구현 메모

- 플러그인 ID: `com.local.gittoolbox`
- 소스 구조:
  - `core/`: git 명령 실행 및 porcelain 출력 파싱(blame, status, log, last commit), 캐시 서비스, 자동 fetch 서비스
  - `ui/`: 인라인 blame 렌더링, 상태 표시줄 위젯, 팝업 패널, Blame/Log 대화상자, Project 뷰 데코레이터
  - `settings/`: 영속 설정 및 설정 페이지
  - `actions/`: 메뉴 작업
  - `GitToolBoxBundle.java`: IntelliJ `DynamicBundle` 기반 리소스 번들 진입점
- 서드파티 라이브러리 없이 로컬 `git`만 호출합니다. 모든 git 호출에 `GIT_TERMINAL_PROMPT=0`을 설정하여 대화형 인증에서 멈추지 않도록 했습니다. Pull/Push 인증은 credential helper 또는 SSH 키를 미리 설정해야 합니다.
- Blame / 상태 읽기는 백그라운드 스레드에서 캐시와 함께 실행되며, 저장소 변경, 파일 저장, `.git` 디렉터리 변경 시 자동으로 무효화되어 새로 고쳐집니다.

## 빌드 및 테스트

JDK 25(IDEA 2026.2/2026.3 플랫폼 바이트코드가 Java 25), Gradle 9.5.1, IntelliJ Platform Gradle Plugin 2.20.1이 필요합니다.

```bash
# 단위 테스트 및 실제 git 저장소 통합 테스트 실행(22개, 리소스 번들 일관성/다국어 테스트 포함)
gradle test

# 오프라인 패키지 build/distributions/GitToolBoxLite-1.3.0.zip 빌드(대상 IU 2026.3.1)
gradle buildPlugin

# JetBrains Plugin Verifier로 IU-2026.3.1 및 IU-2026.2.2와의 호환성 검증
gradle verifyPlugin
```

테스트 및 검증 결과:

- 22개 단위/통합 테스트 모두 통과(blame 파싱, 시간 포맷, status 파싱, 실제 git 저장소 종단 간 테스트, 8개 언어 리소스 번들 키 일관성 및 번역 등).
- JetBrains Plugin Verifier: `IU-263.8311.190`(2026.3.1) 및 `IU-262.10315.125`(2026.2.2) 모두 **Compatible**이며 deprecated API 사용 기록이 없습니다.
- 실제 IntelliJ IDEA 2026.3.1 샌드박스: 1.3.0 패키지가 실제 IntelliJ IDEA 2026.3.1 샌드박스에서 정상 로드되었으며(공식 GitToolBox 600.3.9와 공존), 플러그인 오류 로그가 없습니다. 중국어 간체 UI 표시(상태 표시줄 `1 小时前`, Project 뷰 `sample-repo main ↑1 ↓1 ●`)는 1.2.0 스크린샷으로 확인했고, 새 언어의 리소스 번들 로딩은 단위 테스트로 검증했습니다.

## 알려진 제한 사항

- 인라인 blame은 현재 줄 끝에 그려지므로, 줄이 길고 편집 영역이 좁으면 끝부분이 편집기 오른쪽 경계에서 잘릴 수 있습니다.
- 편집기의 저장하지 않은 변경 사항은 저장하기 전까지 blame 줄 번호에 반영되지 않습니다(저장 후 자동 새로 고침).
- Pull / Push는 비대화형 명령이므로 계정/비밀번호 입력창을 표시하지 않습니다.
- Project 뷰 브랜치 정보는 프로젝트 루트 노드(및 저장소 루트 디렉터리 노드)에 표시되며, 멀티 저장소 프로젝트의 중첩 저장소는 해당 저장소 루트 디렉터리 노드에 표시됩니다.
- IntelliJ IDEA 2026.2 / 2026.3(build 262 / 263)만 대상으로 빌드 및 검증했으며, 이전 또는 이후 버전은 검증하지 않았습니다.
