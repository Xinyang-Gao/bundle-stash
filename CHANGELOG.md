# 更新日志 / Changelog

本项目的所有重要变更都记录在此文件。
All notable changes to this project are documented in this file.

## [1.1.0] - 2027-01-01

### English

First stable release. Version number carries no prerelease suffix; GitHub Releases are no longer
marked as prereleases and Modrinth / CurseForge uploads use the `release` version type.

**Highlights**

- Supports Fabric and NeoForge across Minecraft 26.1, 26.2, 26.3, 26.4 and 26.4.1 (ten nodes).
- Fixed the 26.4 / 26.4.1 startup crash caused by scroll mixin targeting `AbstractContainerScreen`.
- Reworked the sidebar UI: a single dropdown category button inside the panel and a single corner
  button, vanilla container bevel styling, and layout that avoids the recipe book and creative
  mode tab bars by switching sides / shrinking columns.

### 中文

首个正式版。版本号不带预发布后缀；GitHub Release 不再标记 prerelease，
Modrinth / CurseForge 上传使用 `release` 版本类型。

**主要更新**

- 同时支持 Fabric 与 NeoForge × Minecraft 26.1 / 26.2 / 26.3 / 26.4 / 26.4.1（共 10 个节点）。
- 修复 26.4 / 26.4.1 因滚动 Mixin 注入 `AbstractContainerScreen` 导致的启动崩溃。
- 重构侧栏 UI：面板内单个分类下拉按钮 + 唯一角落按钮、原版容器斜面底板，
  并通过换边/缩减列数主动避让配方书与创造模式标签栏。

## [1.0.8-beta] - 2027-01-01

### English

**Changed**

- Removed mouse-wheel category switching on the category button; clicking the button and
  choosing from the menu is the only way to switch categories now.
- Category button and menu labels now use vanilla white button text with drop shadow.
- English translations updated to match the revised Chinese strings (empty hints, tooltips).
- Version bumped to `1.0.8-beta` with rebuilt jars for all ten nodes.

### 中文

**变更**

- 移除分类按钮上的滚轮切换分类功能，统一通过点击分类按钮在菜单中选择。
- 分类按钮与分类菜单中的分类名改为原版按钮的白色文字（带阴影）。
- 英文翻译同步更新为与中文文案一致的措辞（空状态提示、tooltip）。
- 版本提升为 `1.0.8-beta`，并重新构建全部 10 个节点的 jar。

## [1.0.7-beta] - 2027-01-01

### English

**Optimized**

- Consolidated the UI controls: the eight external category buttons are replaced by a single
  dropdown button in the panel header (`CategoryPopup`), and the two corner buttons are merged
  into one (left-click show/hide, right-click or Shift+left-click settings).
- The panel now matches vanilla container styling (`#C6C6C6` fill, 1px black border, 2px white /
  `#555555` bevel), drops the custom blue accent line, and removes all UI floating outside the
  panel except the single corner button.
- `PanelLayout` takes vanilla-occupied rectangles (recipe book, creative mode top/bottom tab bars)
  and picks a side + column count that avoids them instead of overlapping vanilla widgets; the
  corner button also picks a free slot around the screen. Settings popup is anchored on the panel.

**Changed**

- Version bumped to `1.0.7-beta` with rebuilt jars for all ten nodes.

### 中文

**优化**

- 合并精简按钮：外置的 8 个分类按钮收敛为面板顶部的单个下拉按钮（`CategoryPopup`），
  两个角落按钮合并为一个（左键显隐侧栏、右键或 Shift+左键打开设置）。
- 面板底板改为与原版 `container/inventory.png` 一致的配色与斜面（1px 黑边 + 2px 白色/深灰斜面），
  移除自定义蓝色强调线；除唯一角落按钮外不再有任何悬浮在容器界面外的 UI。
- `PanelLayout` 接收原版占用区（配方书、创造模式上下标签栏），自动选择不重叠的一侧并按需
  缩减列数，角落按钮也在空闲位置中挑选；设置弹窗改为以面板为中心。

**变更**

- 版本提升为 `1.0.7-beta`，并重新构建全部 10 个节点的 jar。

## [1.0.6-beta] - 2027-01-01

### English

**Fixed**

- Startup crash on Minecraft 26.4 / 26.4.1: `AbstractContainerScreen` no longer declares
  `mouseScrolled` (it inherits the `ContainerEventHandler` interface default method), so the
  `@Inject` in `AbstractContainerScreenMixin` failed to resolve its target. Scroll interception
  now lives in `MouseHandlerMixin` as a `@Redirect` on the `Screen.mouseScrolled` call, which
  works uniformly on 26.1–26.4.1.

**Changed**

- Version bumped to `1.0.6-beta` with rebuilt jars for all ten nodes.

### 中文

**修复**

- 修复 Minecraft 26.4 / 26.4.1 启动崩溃：`AbstractContainerScreen` 不再声明 `mouseScrolled`，
  而是继承 `ContainerEventHandler` 的接口默认方法，原 `AbstractContainerScreenMixin` 中的
  `@Inject` 找不到目标。滚动拦截改到 `MouseHandlerMixin`，以 `@Redirect` 拦截对
  `Screen.mouseScrolled` 的调用，26.1–26.4.1 全部通用。

**变更**

- 版本提升为 `1.0.6-beta`，并重新构建全部 10 个节点的 jar。

## [1.0.5-beta] - 2026-12-26

### English

**Added**

- Minecraft 26.4.1 support on both loaders (`26.4.1-fabric`, `26.4.1-neoforge`), bringing the
  matrix to ten nodes. NeoForge 26.4.1 uses `26.4.1.5-beta`; Fabric Loader stays at `0.20.1`.
  Both 26.4 and 26.4.1 jars declare `~26.4` / `[26.4,26.5)` compatibility, so either one runs
  on both releases. The canonical Stonecutter node is now `26.4.1-fabric`.

**Optimized**

- Moved every version-dependent check (current screen, hovered slot, space key, inventory screen,
  recipe book visibility) into `bundlestash.platform.McAccess`; `gui` and `core` now contain no
  Stonecutter branches, matching the documented layering.
- `PanelLayout` now clamps the panel into the window horizontally and vertically, shrinks the
  category bar (gaps → icon size → selected label) on narrow windows, moves the category bar
  above/below the panel on short windows, reduces visible rows until the bar and panel no longer
  overlap, and clamps corner buttons to the window. `PanelLayout.fitting` centralizes this policy
  for both the controller and geometry tests.
- `SettingsPopup` centers relative to the container screen while clamping itself to the window;
  `BundlePanelController` drops redundant layout builders and intermediate state.

**Changed**

- Version bumped to `1.0.5-beta`; the auto-publish channel stays on beta and now publishes ten
  jars (including dedicated 26.4.1 Fabric / NeoForge entries).
- `build.gradle` derives compatibility ranges from the base `major.minor` version so patch
  releases (26.4.1) inherit the 26.4 metadata rules (`loader_min`, `icon_key`).

**Fixed**

- The 26.4 Stonecutter guards were only half-covered by metadata checks: `loader_min` and
  `icon_key` were keyed on the exact string `26.4`, which would have produced Fabric Loader
  `0.19.5` and `logoFile` on 26.4.1 builds. Both now apply to all `>=26.4` nodes.

### 中文

**新增**

- 两个加载器均支持 Minecraft 26.4.1（`26.4.1-fabric`、`26.4.1-neoforge`），矩阵扩展到 10 个节点。
  26.4.1 的 NeoForge 固定为 `26.4.1.5-beta`，Fabric Loader 仍为 `0.20.1`。
  26.4 与 26.4.1 的 jar 均声明 `~26.4` / `[26.4,26.5)` 兼容区间，任意一侧都能同时运行于两个版本；
  Stonecutter 当前/规范节点改为 `26.4.1-fabric`。

**优化**

- 把所有与版本相关的查询（当前界面、悬停槽位、空格键、背包界面、合成书可见性）收敛到
  `bundlestash.platform.McAccess`，`gui` 与 `core` 不再包含任何 Stonecutter 分支，与文档约定的分层一致。
- `PanelLayout` 对面板做横纵双向窗口夹取；窄窗口下自动压缩分类条（间距 → 图标 → 选中分类文字），
  矮窗口下把分类条改放到面板上方/下方并逐级减少可见行数直到互不重叠，角落按钮也夹到窗口内；
  布局收敛策略统一为 `PanelLayout.fitting`，控制器与几何验证共用。
- 设置弹窗相对容器界面居中并夹到窗口内；`BundlePanelController` 去掉冗余的布局构造包装与中间状态。

**变更**

- 版本提升为 `1.0.5-beta`；自动发布通道保持 beta 口径，发布 10 个 jar（新增 26.4.1 两个节点）。
- `build.gradle` 按「主.次」版本推导兼容区间，补丁版本（26.4.1）沿用 26.4 的元数据规则
  （`loader_min`、`icon_key`）。

**修复**

- 26.4 的部分适配只覆盖了源码分支，元数据仍按字符串 `26.4` 精确匹配：26.4.1 节点会错误拿到
  Fabric Loader `0.19.5` 与 `logoFile`。现改为所有 `>=26.4` 节点统一应用。

## [1.0.4-beta] - 2026-12-13

### English

**Added**

- An English README (`README.en.md`) covering features, build matrix, configuration, code
  structure, and porting conventions; the Chinese `README.md` links to it and vice versa.

**Changed**

- Version bumped to `1.0.4-beta`; the auto-publish channel stays on beta (GitHub prerelease
  plus `version-type: beta` for all eight Modrinth / CurseForge steps).

### 中文

**新增**

- 新增英文 README（`README.en.md`），覆盖功能、构建矩阵、配置、代码结构与多版本约定；
  中文 `README.md` 与英文版互相添加语言切换链接。

**变更**

- 版本提升为 `1.0.4-beta`；自动发布通道保持 beta 口径（GitHub prerelease +
  8 个 Modrinth / CurseForge 步骤的 `version-type: beta`）。

## [1.0.3-beta] - 2026-12-13

### English

**Optimized**

- Layout work is cached by a key of every geometry input (screen rect, window size, metrics,
  side, category tabs); cell rectangles are precomputed once, so rendering and hit-testing
  allocate nothing per frame. Category-label width is measured only when the selection or the
  `Font` object changes.
- Model freshness is re-checked right before any action packet is sent, so a click between two
  frames can no longer use a stale container slot id; the input path now reuses that snapshot
  instead of collecting bundles a second time.
- Category bar falls below the screen when there is no room above, and all panel / corner-button
  positions are clamped to the window; a vertical-fit fallback reduces visible rows on short windows.
- Scroll wheel moves multiple rows at once, the scrollbar track can be clicked and its thumb
  dragged, and hovering the category bar while scrolling switches categories.
- Right-click (or Shift+left-click) on a grid entry quick-takes it into a free slot; right-click
  is no longer silently swallowed. The settings popup is now consistently modal for drag events
  and unfocuses the search field while open.

**Changed**

- This release is a **beta** prerelease: jar versions carry the `-beta` suffix,
  GitHub Releases are marked as prereleases, and Modrinth / CurseForge uploads use
  the `beta` version type.

**Fixed**

- `pluginManagement.resolutionStrategy.eachPlugin` used `requested.version`, which is
  `null` when the version comes from `pluginManagement.plugins`; CI resolved the Loom
  artifact as `dev.architectury:architectury-loom:null`. A `loomVersion` constant inside
  the `pluginManagement` block now supplies the version to both the plugin declarations
  and `useModule`. Verified with a local Gradle 9.8.0 run that the resolved coordinate is
  `dev.architectury:architectury-loom:1.17-SNAPSHOT`.

### 中文

**优化**

- 布局按"影响几何的全部输入"（界面矩形、窗口尺寸、尺寸参数、侧别、分类条参数）缓存，
  格子矩形构造时一次算好，渲染循环与命中检测不再逐帧分配对象；分类名的翻译与字宽只在
  选中项或 `Font` 对象变化时重算。
- 发交互包前重新校验模型指纹，避免两帧之间背包变动后沿用旧槽位号；输入路径复用这份
  快照，不再重复采集一次收纳袋。
- 分类条在界面上方放不下时改放下方，面板与角落按钮统一做窗口边界夹取，
  极矮窗口下再自动减少可见行数。
- 滚轮按幅度一次滚动多行；滚动条轨道可点击、滑块可拖拽；在分类条上滚轮可切换分类。
- 右键（或 Shift+左键）点击格子 = 快速取出到空格子，右键不再被静默吞掉；
  设置弹窗在拖拽事件上也保持模态，打开时搜索框自动失焦。

**变更**

- 本版为 **beta 预发布**：jar 版本号带 `-beta` 后缀，GitHub Release 标记为
  prerelease，Modrinth / CurseForge 上传使用 `beta` 版本类型。

**修复**

- `pluginManagement.resolutionStrategy.eachPlugin` 原先使用 `requested.version`，
  但版本由 `pluginManagement.plugins` 集中声明时该值为 `null`，CI 上把 Loom 制品解析成
  `dev.architectury:architectury-loom:null`。现在由 `pluginManagement` 块内的
  `loomVersion` 常量同时供给插件声明与 `useModule`；已用本地 Gradle 9.8.0 实测，
  解析坐标为 `dev.architectury:architectury-loom:1.17-SNAPSHOT`。

## [1.0.2-alpha] - 2026-12-13

### English

**Added**

- Minecraft 26.4 support on both loaders (`26.4-fabric`, `26.4-neoforge`), bringing the
  matrix to eight nodes. Fabric Loader is pinned to 0.20.1 for 26.4 and NeoForge to
  `26.4.0.21-beta`; the Gradle wrapper moves to 9.8.0 (26.4 requires Gradle/JDK 25).
- Stonecutter guards for 26.4 API drift: screen render entry points now take only a
  `GuiGraphicsExtractor` (mouse coordinates come from `graphics.mouseX()/mouseY()`),
  GUI render pipelines move to `GuiPipeline.TEXTURED`, widgets are drawn through
  `EditBox#extractRenderState(graphics)`, container slots become `SlotWidget` reached via
  `getHoveredSlot()`, and NeoForge metadata uses `iconFile` instead of `logoFile`.
- `fabric.mod.json` now declares the per-node minimum Fabric Loader version, so 26.4
  jars require 0.20.1 while 26.1–26.3 keep requiring 0.19.5.

**Changed**

- Active/canonical Stonecutter node is now `26.4-fabric`; publish workflow releases
  eight jars including dedicated 26.4 Fabric / NeoForge entries.
- This release is an **alpha** prerelease: jar versions carry the `-alpha` suffix,
  GitHub Releases are marked as prereleases, and Modrinth / CurseForge uploads use
  the `alpha` version type.

**Fixed**

- CI plugin resolution: `dev.architectury.loom.gradle.plugin:1.17.493` could no longer
  be resolved on GitHub Actions. The Loom version is now `1.17-SNAPSHOT` (the 26.4-era
  `dev-1.17` line), and `pluginManagement.resolutionStrategy.eachPlugin` maps both Loom
  plugin ids straight to the `dev.architectury:architectury-loom` implementation jar,
  bypassing the plugin marker entirely.

### 中文

**新增**

- 两个加载器均支持 Minecraft 26.4（`26.4-fabric`、`26.4-neoforge`），矩阵扩展到 8 个节点。
  26.4 的 Fabric Loader 固定为 0.20.1、NeoForge 为 `26.4.0.21-beta`；
  Gradle wrapper 升到 9.8.0（26.4 要求 Gradle 与 JDK 25）。
- 用 Stonecutter 分支处理 26.4 的 API 漂移：界面绘制入口只收
  `GuiGraphicsExtractor`（鼠标坐标改从 `graphics.mouseX()/mouseY()` 取），
  GUI 渲染管线迁到 `GuiPipeline.TEXTURED`，控件绘制改用
  `EditBox#extractRenderState(graphics)`，容器槽位变为由 `getHoveredSlot()` 取得的
  `SlotWidget`，NeoForge 元数据图标字段由 `logoFile` 改为 `iconFile`。
- `fabric.mod.json` 改为按节点声明 Fabric Loader 最低版本：26.4 要求 0.20.1，
  26.1–26.3 仍要求 0.19.5。

**变更**

- Stonecutter 当前/规范节点改为 `26.4-fabric`；发布流程改为发布 8 个 jar，
  并新增 26.4 Fabric / NeoForge 两条发布项。
- 本版为 **alpha 预发布**：jar 版本号带 `-alpha` 后缀，GitHub Release 标记为
  prerelease，Modrinth / CurseForge 上传使用 `alpha` 版本类型。

**修复**

- CI 插件解析：GitHub Actions 上已无法解析
  `dev.architectury.loom.gradle.plugin:1.17.493`。Loom 版本改为 `1.17-SNAPSHOT`
  （26.4 时期的 `dev-1.17` 线），并在 `pluginManagement.resolutionStrategy.eachPlugin`
  中把两个 Loom 插件 id 直接映射到实现 jar `dev.architectury:architectury-loom`，
  完全绕开插件标记。

## [1.0.1] - 2026-10-03

### English

**Added**

- Multi-version × multi-loader matrix: Minecraft 26.1 / 26.2 / 26.3 × Fabric / NeoForge
  (six nodes), driven by Stonecutter + Architectury Loom's `loom-no-remap` variant
  (26.x is unobfuscated, so no mappings or remapping are involved). Switch the edited
  node with `./gradlew "Set active project to <node>"`; `./gradlew build` builds the
  whole matrix and `./gradlew buildAndCollect` additionally collects jars into
  `build/libs/<mod version>+<mc>/`.
- NeoForge builds (modId `bundle_stash` — NeoForge disallows hyphens) with
  `META-INF/neoforge.mods.toml` and a client-only `@Mod(dist = CLIENT)` entry; both
  loaders share `BetterBundleMod.init(...)` and the same mixin config, and each jar
  only carries its own loader's metadata.
- Stonecutter version guards for API drift across 26.1–26.3: current-screen lookup
  (changed in 26.2), space-key down check, mouse-button numbering and the IME preedit
  callback rename `textEditing` ↔ `preeditCallback` (changed in 26.3), `BundleContents`
  materialisation / insertion API (changed in 26.3).

**Changed**

- Merged `src/client` into `src/main` — the flat multi-loader layout uses a single
  source set; client-only behaviour remains enforced by `environment`/`@Mod` metadata
  and the mixin config's `client` array.

### 中文

**新增**

- 多版本 × 多加载器矩阵：Minecraft 26.1 / 26.2 / 26.3 × Fabric / NeoForge（6 个节点），
  由 Stonecutter + Architectury Loom 的 `loom-no-remap` 变体驱动（26.x 不混淆，不涉及
  映射与重映射）。用 `./gradlew "Set active project to <节点>"` 切换编辑节点；
  `./gradlew build` 构建整个矩阵，`./gradlew buildAndCollect` 额外把 jar 汇总到
  `build/libs/<模组版本>+<mc>/`。
- NeoForge 构建（modId 为 `bundle_stash`——该加载器不允许连字符），元数据
  `META-INF/neoforge.mods.toml`，入口是仅客户端的 `@Mod(dist = CLIENT)`；两个加载器
  共用 `BetterBundleMod.init(...)` 与同一份 mixin 配置，每个 jar 只带自己加载器的元数据。
- 用 Stonecutter 版本分支处理 26.1–26.3 的 API 漂移：取当前屏幕（26.2 起变化）、
  空格键检测、鼠标键编号与输入法预编辑回调改名 `textEditing` ↔ `preeditCallback`
  （26.3 起变化）、`BundleContents` 的物化 / 插入 API（26.3 起变化）。

**变更**

- `src/client` 并入 `src/main`——扁平多加载器布局使用单一源集；仅客户端行为仍由
  `environment`/`@Mod` 元数据与 mixin 配置的 `client` 数组保证。

## [1.0.0] - 2026-10-02

### English

**Fixed**

- The scrollbar thumb never moved while scrolling. `scrollbarThumb` clamped the current row
  against the maximum scroll amount instead of the total row count, so whenever the list fit
  within two screens (the common case) the upper bound collapsed to zero and the thumb stayed
  pinned to the top of the track. The content rows were scrolling all along; only the thumb
  was stuck. The thumb now maps `scrollRow / maxScroll` onto the track.

**Added**

- Witty empty-state hints in the grid, chosen by why it is empty:
  - bundles present but every bundle is empty: "Your bundles are 100% air" /
    "收纳袋里装的都是空气"
  - bundles have contents but the selected category (or search query) matches nothing:
    "The bundles checked. Twice." / "袋子们翻了个遍，啥也没找着"
  - no bundles at all keeps the existing "No bundle in inventory" / "背包里没有收纳袋"
- A code-generated mod icon (`assets/bundle-stash/icon.png`, referenced through the `icon`
  field in `fabric.mod.json`): vanilla textures composed by `.tools/icon/IconGen.java` —
  a 3x3 grid of `container/slot` holding item icons, an enlarged bundle at the center with a
  drop shadow, the container-style frame/bevel and the sidebar accent bar.

### 中文

**修复**

- 滚动时滚动条滑块纹丝不动。`scrollbarThumb` 把"当前滚动行"夹在了"最大滚动量"而不是
  "总行数"上，只要列表不超过两屏（最常见情况）上界就恒为 0，滑块永远停在轨道顶端。
  内容其实一直在滚，卡住的只有滑块。现在按 `scrollRow / maxScroll` 正确映射到轨道位置。

**新增**

- 网格空态的风趣提示，按"为什么空"分别取文案：
  - 有收纳袋但全是空的：「收纳袋里装的都是空气」 / "Your bundles are 100% air"
  - 有内容但当前分类或搜索没命中：「袋子们翻了个遍，啥也没找着」 /
    "The bundles checked. Twice."
  - 背包里没有收纳袋：沿用原文案
- 代码生成的模组图标（`assets/bundle-stash/icon.png`，由 `fabric.mod.json` 的 `icon`
  字段引用）：`.tools/icon/IconGen.java` 用原版贴图合成——3×3 的 `container/slot` 网格
  加物品图标、正中放大的收纳袋（带投影）、原版容器描边与内斜面，以及侧栏强调色横条。

## [0.2.1-beta] - 2026-10-02

### English

**Fixed**

- The settings button did nothing when clicked. Minecraft 26.3 moved mouse input to SDL
  numbering (1 = left, 2 = middle, 3 = right) while the sidebar still checked GLFW numbers,
  so the "left click" check (`button == 0`) could never match. Corner buttons, category tabs
  and popup controls now go through `McAccess.isLeftClick`, matching vanilla's own checks
  (`AbstractContainerScreen#getContainerClickButton` maps 1 and 3 the same way).
- The panel toggle was written for right click but effectively reacted to left click; all
  sidebar buttons now consistently respond to left clicks only.

**GUI**

- Every button now uses the vanilla nine-sliced `widget/button` (with
  `widget/button_highlighted` for hover/selection) instead of the 18x18 `container/slot`
  texture stretched to 20x20, 22x18, 14x14 and 12x12. Buttons stay crisp at any size and
  gain vanilla hover feedback; grid cells keep the slot texture at its native 18x18.
- Category bar height changed from 18 to 20 px, the native height of vanilla buttons;
  icon and label paddings are unchanged.
- Settings popup: the +/- controls grew from 14x14 to 18x18 on proper button textures, and
  the hand-drawn "X" close button was replaced by the native 14x14 `widget/cross_button`
  with its highlighted hover variant.
- The settings button stays highlighted while its popup is open, and the panel toggle gained
  a hover tooltip.

### 中文

**修复**

- 设置按钮点击无效。26.3 起鼠标输入改用 SDL 编号（1 = 左键、2 = 中键、3 = 右键），
  而侧栏仍按 GLFW 编号判断，"左键 = 0"永远不成立。角落按钮、分类按钮与弹窗控件现在统一
  走 `McAccess.isLeftClick`，与 vanilla 的判断方式一致（`AbstractContainerScreen`
  的 `getContainerClickButton` 同样按 1/3 处理）。
- 开关按钮原代码本意是右键触发，实际却响应了左键；现在侧栏所有按钮统一只响应左键。

**界面**

- 所有按钮改用原版九宫格贴图 `widget/button`（悬停/选中用 `widget/button_highlighted`），
  不再把 18x18 的 `container/slot` 分别拉伸成 20x20、22x18、14x14、12x12——任意尺寸都
  清晰锐利，并获得原版悬停反馈；网格格子仍以原生 18x18 使用槽位贴图。
- 分类条高度 18 → 20（原版按钮的原生高度），图标与文字留白不变。
- 设置弹窗：加减控件 14x14 → 18x18 并使用真正的按钮贴图；手写的 "X" 关闭按钮换成原生
  14x14 的 `widget/cross_button`（带悬停高亮变体）。
- 弹窗打开时设置按钮保持高亮态；开关按钮补充悬停提示。

## [0.2.0-beta] - 2026-10-02

### English

**Performance**

- Inventory snapshots are now gated by a new zero-allocation fingerprint of the menu slot
  mapping plus bundle contents: if nothing changed, both the snapshot rebuild and the view
  re-filter/re-sort are skipped entirely (previously both ran every 100 ms unconditionally).
- Item display names are no longer resolved while building the snapshot. Translation lookups
  only happen for entries that actually take part in search scoring.
- Registry ids and classification traits are cached per item, and category classification
  results are memoized by `(item id, traits)`.
- Container slot ids are resolved through a one-time index per snapshot instead of scanning
  every menu slot once per inventory slot.
- Only the selected category label is measured per frame; previously all eight labels were
  measured and translated every frame.
- Hover detection in the grid is merged into the drawing loop, and the category button
  rectangles are no longer copied on every frame.

**Fixed**

- Panel row fitting mixed physical pixel height with GUI-scaled coordinates, which could push
  the panel off-screen on small windows or large GUI scales. It now uses the GUI-scaled
  window height.
- Classification rules referenced the `minecraft:mushrooms`, `minecraft:flowers` and
  `minecraft:crops` tags, but the platform layer never reported them, so those items never
  landed in the Plants category. Item traits now report the item's full tag set.
- A click sent while the world was unloading could throw a null pointer in `sendClick`; the
  failure would permanently disable the sidebar stage through the error guard. The null game
  mode is now handled gracefully.

**Changed**

- Item traits are built from the item's actual tag list instead of a hand-maintained list of
  17 tags, so new versions and modded items classify correctly without code changes.
- Panel colors and the vanilla-style container background are shared through a single palette
  and a `PanelGraphics` default method; the renderer and the settings popup previously
  duplicated both.
- Search scoring lowercases the query once per search instead of once per entry, and
  `ItemMatcher` is now a record that owns the normalized query.
- `BundlePanelController.render` no longer takes an unused `screen` parameter, which also
  removed the casts in both container mixins.

**Removed**

- About 25 unused members were deleted: dead accessors and fields across `PanelLayout`,
  `PanelState`, `BundleModel`, `BundleGroup`, `ItemTraits`, `ItemCategory`, `SearchField`,
  `PanelGraphics`, `PanelMetrics`, `Rect` and `McAccess`, plus the renderer's unused sprite
  constant.

**Build**

- Gradle: Java compilation now relies on `options.release` alone (redundant source/target
  compatibility removed), `-Xlint:deprecation` and `-Xlint:unchecked` are enabled (zero
  warnings), and the pinyin4j version moved to `gradle.properties`.
- The jar's `META-INF` exclusion now applies only to the embedded dependency instead of the
  whole archive, so mod resources are no longer at risk of being stripped.
- Added `README.md` and `.editorconfig`.
- The Gradle configuration cache is intentionally left disabled: storing it forces
  `:test` runtime classpath resolution, which fails for offline builds.

### 中文

**性能**

- 新增零分配的背包指纹（菜单槽位映射 + 收纳袋内容的摘要）。指纹没变时，整份跳过快照
  重建与视图的重过滤/重排序；此前两者每 100ms 都会无条件执行。
- 快照阶段不再解析物品显示名，只有真正参与搜索打分的条目才会走一次翻译。
- 物品注册 id 与分类特征按物品缓存，分类结果按 `(物品 id, 特征)` 记忆化。
- 容器槽位号改为每个快照建一次索引，不再"每个背包格扫一遍全部槽位"。
- 每帧只量选中分类的一个字符串宽度；此前每帧要量并翻译全部 8 个分类名。
- 网格悬停检测并入绘制循环，分类按钮矩形不再每帧复制一份。

**修复**

- 面板行数计算把物理像素高度和 GUI 缩放坐标混在一起用，小窗口或大 GUI 缩放下面板会
  画出屏幕外；现改用 GUI 缩放后的窗口高度。
- 分类规则声明了 `minecraft:mushrooms`、`minecraft:flowers`、`minecraft:crops` 三个标签，
  但平台层从未上报过，这些物品一直进不了"植物"分类；物品特征现在上报完整标签集。
- 世界卸载瞬间发点击包可能在 `sendClick` 抛出空指针，并因错误兜底把整个侧栏永久停用；
  现对空 game mode 做了防护。

**变更**

- 物品特征改从物品的真实标签列表生成，替换掉手维护的 17 条标签清单——版本更新或模组
  物品无需改代码即可正确分类。
- 面板配色与原版风格底板绘制统一到一份调色板和 `PanelGraphics` 默认方法中，渲染器与
  设置弹窗原先各写一份。
- 搜索打分把查询串小写化从"每条一次"降为"每次搜索一次"，`ItemMatcher` 改为持有规范化
  查询的 record。
- `BundlePanelController.render` 移除无用的 `screen` 参数，两个容器 mixin 里的强制类型
  转换随之消失。

**移除**

- 清理约 25 处无引用成员：`PanelLayout`、`PanelState`、`BundleModel`、`BundleGroup`、
  `ItemTraits`、`ItemCategory`、`SearchField`、`PanelGraphics`、`PanelMetrics`、`Rect`、
  `McAccess` 中的死访问器与死字段，以及渲染器里未使用的贴图常量。

**构建与开发**

- Gradle：Java 编译只保留 `options.release`（删掉冗余的 source/target 兼容性设置），启用
  `-Xlint:deprecation` 与 `-Xlint:unchecked`（当前 0 警告），pinyin4j 版本移入
  `gradle.properties`。
- jar 的 `META-INF` 排除只作用于嵌入依赖，不再作用于整个归档，避免误伤模组自身资源。
- 新增 `README.md` 与 `.editorconfig`。
- 有意不启用 Gradle configuration cache：存储缓存会强制解析 `:test` 的运行时类路径，
  离线构建会因此失败。
