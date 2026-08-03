# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Assemble the app (debug)
./gradlew :app:assembleDebug

# Run unit tests (all modules)
./gradlew test

# Run unit tests for a single module
./gradlew :skeleton:test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Clean build artifacts
./gradlew clean
```

## Architecture

This is an **Android demo/test framework** — a multi-module Kotlin project for **quickly registering Android test cases**. Each test case is abstracted as a "page" and declared with a single `@DemoPage` annotation; KSP (Kotlin Symbol Processing) auto-discovers these at compile time and registers them into a navigable **file-tree UI**, so no manual wiring is needed to add a case.

It **supports both Activity and Fragment scenarios**: a test page extends `BaseActivityPage` (launched as its own Activity) or `BaseFragmentPage` (hosted inside `PageHostActivity`), and the framework picks the right host automatically. Pages are organized into a file-system-style hierarchy of folders and files, browsed and launched from the tree on the home screen.

### 项目简介（中文）

这是一个 **Android 测试框架**，用于**快速注册 Android 测试用例**。每个测试用例被抽象成一个「页面（page）」，只需在类上加一个 `@DemoPage` 注解声明即可——编译期 KSP（Kotlin 符号处理）会自动扫描这些注解并把它们注册进一棵可导航的**文件树 UI**，新增用例无需任何手动接线。

框架**同时适配 Activity 与 Fragment 两种场景**：测试页继承 `BaseActivityPage`（作为独立 Activity 启动）或 `BaseFragmentPage`（由 `PageHostActivity` 承载），框架会自动选择正确的宿主。所有页面以**类文件系统的层级**（文件夹 + 文件）组织，在首页的文件树中浏览、点击即可跳转，跳转支持携带参数（Bundle）。`/` 为主页路径（预留给后续搜索直达功能）。

### Three modules

| Module | Type | Purpose |
|--------|------|---------|
| `:skeleton` | Android Library | Core framework: annotations, data models, router, navigator, UI (file tree, PageHostActivity) |
| `:plugin` | Android Library (KSP processor) | Compile-time KSP processor that scans `@DemoPage` annotations and generates `DemoRouteRegistry.kt` |
| `:app` | Android Application | Consumer — registers demo pages by annotating classes with `@DemoPage` |

### Flow

```
Compile time:
  @DemoPage annotation on classes  →  KSP (:plugin)  →  generates DemoRouteRegistry.kt

Runtime:
  DemoApplication.onCreate()  →  DemoRouteRegistry.init()  →  populates DemoRouter route map

User interaction:
  MainActivity file tree  →  tap item  →  DemoNavigator.navigate(path)  →  starts Activity or PageHostActivity(Fragment)
```

### Key concepts

- **Path-based routing tree**: Pages are organized in a hierarchy using path strings. Folders end with `/` (e.g. `/app/ui/`), files do not (e.g. `/app/ui/button`). The root is `/`.
- **PageType enum**: `FOLDER` (organizational node, no UI class) or `FILE` (actual test/demo page with a class).
- **HostType enum**: `ACTIVITY` (page extends `BaseActivityPage`) or `FRAGMENT` (page extends `BaseFragmentPage`, hosted in `PageHostActivity`).
- **DemoRouter** (`:skeleton`): Singleton route table (`MutableMap<String, PageNode>`). `getChildren(parentPath)` returns direct children for building the tree UI, with folders sorted before files.
- **DemoNavigator** (`:skeleton`): Handles navigation — starts Activities directly or wraps Fragments in `PageHostActivity`.
- **@DemoPage annotation** (`:skeleton`): Marker with `path`, `title`, `description`, `type`. Applied to classes in `:app`.
- **BasePage interface + BaseActivityPage / BaseFragmentPage** (`:skeleton`): Base classes test pages extend.
- **TreeAdapter** (`:skeleton`): RecyclerView adapter that renders the hierarchical file tree with expand/collapse.
- **Generated `DemoRouteRegistry.init()`**: Called once in `Application.onCreate()` to register all annotated pages.

### Dependencies

- AGP 9.2.1, Kotlin 2.0.21, KSP 2.0.21-1.0.28
- compileSdk 37, minSdk 24
- Gradle version catalog at `gradle/libs.versions.toml`

## Adding a new demo page

In `:app`, annotate a class that extends one of the base classes:

```kotlin
// Folder (organizational, no UI)
@DemoPage(path = "/app/network/", title = "Network", type = PageType.FOLDER)
class NetworkFolder

// Fragment-hosted test page
@DemoPage(path = "/app/network/http", title = "HTTP Tests")
class HttpFragment : BaseFragmentPage(path = "/app/network/http")

// Activity-hosted test page
@DemoPage(path = "/app/network/ws", title = "WebSocket Tests")
class WsActivity : BaseActivityPage(path = "/app/network/ws")
```

Rebuild — the KSP processor picks up the annotation and generates the registration code automatically. No manual router registration needed.

**Activity pages must also be declared in `:app`'s `AndroidManifest.xml`** (`android:exported="false"`). KSP only wires up routing — it does not touch the manifest. Fragment pages need no manifest entry; they run inside `skeleton`'s `PageHostActivity`. The launcher is `skeleton`'s `ui.MainActivity` (the file tree); `:app` declares no launcher activity of its own.

## Conventions & gotchas

- **Prefix all `:skeleton` resources with `skeleton_`** (layouts, and ideally ids/colors). In Android resource merging the `:app` module overrides library resources with the same name. A bare `activity_main.xml` in both modules means skeleton's Activity silently inflates app's layout → `findViewById` returns null → NPE. Skeleton layouts are `skeleton_activity_main.xml`, `skeleton_activity_page_host.xml`, `skeleton_item_tree_node.xml`.
- **KSP aggregating output requires originating source files.** `DemoRouteRegistry` aggregates every `@DemoPage` in the module, so `DemoPageProcessor` calls `createNewFile(Dependencies(aggregating = true, *sourceFiles))` where `sourceFiles` are the `containingFile`s of the annotated classes. Passing `Dependencies(false)` with no files makes incremental builds silently delete the generated file while marking the task up-to-date → `Unresolved reference 'DemoRouteRegistry'`. If you hit this, `./gradlew clean` and check the `Dependencies`.
- **KSP + AGP 9 built-in Kotlin** needs `android.disallowKotlinSourceSets=false` in `gradle.properties`.
- Only `:app` applies `ksp(project(":plugin"))`. Do not add it to `:skeleton` too, or two conflicting `DemoRouteRegistry` classes get generated.

## Testing a page on a device

```bash
ADB="$HOME/Library/Android/sdk/platform-tools/adb"
./gradlew :app:installDebug
# Launch the file tree (the only exported/launcher activity):
"$ADB" shell am start -n com.elyric.testdemo2/com.elyric.skeleton.ui.MainActivity
```

Demo Activities are `exported="false"`, so `am start` on them directly fails with a `SecurityException` — navigate to them through the file tree UI (expand folders, tap the leaf) instead. `adb`/`emulator` binaries live under `$HOME/Library/Android/sdk/`.

## Docs

Detailed Chinese-language tutorial in `docs/teach_cn/` covering project setup, annotations, router, KSP processor, navigator, file tree UI, and usage examples.
