# Bundle Stash

[中文](README.md) · **English**

![Mod icon](src/main/resources/assets/bundle-stash/icon.png)

A client-side mod that shows the **contents of every bundle in your inventory** in a sidebar
on container screens (chests, inventory, furnaces, ...), with categories, search, and
one-click deposit / withdraw. Supports **Fabric / NeoForge × Minecraft 26.1–26.4.1**.

> Current version `1.0.7-beta` is a prerelease: jar versions carry the `-beta` suffix,
> GitHub Releases are marked as prereleases, and Modrinth / CurseForge uploads use the
> `beta` version type.

- Category browsing: All / Blocks / Plants / Food / Tools & Gear / Minerals / Misc, derived
  from item tags and properties so the category table never goes stale after a game update
- Search by item name, registry id, or Pinyin (including initials, via pinyin4j), ranked by relevance
- One-click transfer: left-click to take to cursor, Shift+left-click or right-click to quick-take
  into a free slot, click the panel to deposit the carried item
- Space + click / drag over a slot: stash the whole stack
- Scrolling: the wheel moves multiple rows at once, the scrollbar track is clickable and its thumb
  draggable; scrolling over the category button switches categories
- Highlights the source bundle in the inventory when hovering an entry
- Categories collapse into a single dropdown button at the top of the panel; only one corner button
  remains (left-click to show/hide, right-click or Shift+left-click for settings)
- The panel switches sides and adapts its column count to avoid vanilla UI (recipe book, creative
  mode tab bars), and can resize its grid or be hidden entirely
- All visuals use vanilla textures and colors

Client-only, with no dependency on Fabric API or extra NeoForge libraries.
The Fabric mod id is `bundle-stash` (`"environment": "client"`); the NeoForge mod id is
`bundle_stash` (that loader does not allow hyphens, `@Mod(dist = CLIENT)`).
The resource namespace `assets/bundle-stash` and the config file
`config/bundle-stash.json` are shared by both loaders.

## Building

Requires [JDK 25](https://adoptium.net/) or newer; Gradle comes with the wrapper, no separate
install needed (the 26.4 node uses Gradle 9.8.0, which must be launched on JDK 25).

The multi-version × multi-loader matrix is driven by **Stonecutter** (source preprocessing /
version switching) plus **Architectury Loom** (the `loom-no-remap` variant — 26.x is
unobfuscated, so no remapping is needed), with ten nodes:

| Loader \ Minecraft | 26.1 | 26.2 | 26.3 | 26.4 | 26.4.1 |
| --- | --- | --- | --- | --- | --- |
| Fabric | `26.1-fabric` | `26.2-fabric` | `26.3-fabric` | `26.4-fabric` | `26.4.1-fabric` |
| NeoForge | `26.1-neoforge` | `26.2-neoforge` | `26.3-neoforge` | `26.4-neoforge` | `26.4.1-neoforge` |

26.4 and 26.4.1 share the same API, and both declare `~26.4` / `[26.4,26.5)` compatibility,
so either jar works on both releases.

```bash
./gradlew build              # build all ten nodes (Windows: gradlew.bat build)
./gradlew buildAndCollect    # build every node and collect jars into build/libs/<version>/
./gradlew :26.4.1-fabric:build             # build a single node
./gradlew :26.4.1-neoforge:runClient       # launch the dev client for that node
```

Switch the active node (preprocesses the root `src/` into the target node's state):

```bash
./gradlew "Set active project to 26.1-neoforge"   # switch to any node
./gradlew "Refresh active project"                # re-apply the current node's comment state
./gradlew "Reset active project"                  # back to the canonical node 26.4.1-fabric
```

You can also use the IDE's Stonecutter run-configuration dropdown
(`./gradlew stonecutterIdea` generates it).

Artifacts:

- `build/libs/<mod-version>+<mc>/bundle-stash-<loader>-<mod-version>+<mc>.jar` — release jar
  (pinyin4j is bundled)
- `-sources.jar` in the same directory — sources jar
- Per-node artifacts live in `versions/<node>/build/libs/`

## Configuration

`config/bundle-stash.json` is created on first run; missing fields are filled with defaults,
so upgrading never invalidates an old config. Rows / columns can also be changed directly
from the settings button in the corner of the panel.

## Code structure

| Package | Responsibility |
| --- | --- |
| `bundlestash.core` | Pure logic: data snapshot, layout geometry, categories, search scoring. **Imports no Minecraft types** |
| `bundlestash.gui` | Rendering and interaction orchestration: controller (layout cache / model freshness), renderer, settings popup, actions, and the single input entry point. Depends only on `core` and the drawing interface, and contains **no Stonecutter version branches** |
| `bundlestash.platform` | Minecraft adapter: bundle snapshot collection, drawing primitives, search field, packet sending, and version-dependent queries (current screen, hovered slot, space key) |
| `bundlestash.mixin` | Injection points and accessors for container screens / keyboard events |
| `bundlestash.config` | JSON config reading, writing, and sanitizing |

When porting to a new Minecraft version, in principle only the `platform` and `mixin` layers
need changes; the geometry and rules in `core` / `gui` can be reused as-is.

### Multi-version / multi-loader conventions

- **Version differences** are expressed with Stonecutter comment branches whose conditions live
  in the shared sources, e.g. `//? if >=26.3 { ... } //? else { ... }` (current boundaries:
  screen lookup at 26.2; space-key detection, mouse button numbering, the IME callback rename
  `textEditing` / `preeditCallback`, and the mutable `BundleContents` API at 26.3;
  single-argument `extractRenderState`, `GuiPipeline.TEXTURED`,
  `SlotWidget` / `getHoveredSlot()`, and `EditBox#extractRenderState` at 26.4;
  26.4.1 reuses the 26.4 API with no extra branches).
- **Loader differences** work the same way: `//? if fabric { ... } //? elif neoforge { ... }`.
  The entry class `BetterBundleMod` serves as both Fabric's `ClientModInitializer` and
  NeoForge's `@Mod` entry, with initialization converging on a shared `init(Path)`.
- Per-node dependencies live in `versions/<node>/gradle.properties` (`loom.platform`, loader
  version); shared parameters live in the root `gradle.properties`.
- Metadata is packaged exclusively per loader: fabric nodes exclude `META-INF/neoforge.mods.toml`,
  neoforge nodes exclude `fabric.mod.json` (see `processResources` in `build.gradle`).

Four performance conventions (keep these when making changes):

1. The snapshot is rebuilt at most once every 100ms, and only after
   `McAccess.snapshotFingerprint()` says the inventory changed; the fingerprint is checked
   again right before sending an interaction packet, so a click between two frames cannot use
   a stale slot id.
2. Display names are resolved only for entries that actually take part in search scoring
   (the `nameOf` parameter of `PanelState.computeView`) and are not stored in the snapshot,
   avoiding a translation pass over every entry every 100ms.
3. `PanelLayout` is cached by every geometry input, so rendering reuses the layout while
   config / window / category are unchanged; cell rectangles are computed once at construction,
   and the render loop plus hit-testing allocate nothing.
4. Category label translation and width are recomputed only when the selection or the `Font`
   object changes (Minecraft replaces the font object when the language / resource pack changes,
   which invalidates the cache automatically).

One interaction convention: the settings popup is modal — clicks, drags, releases, and Esc are
handled by it first, and the search field is unfocused while it is open so typing cannot go
into an input that is no longer visible.

## Changelog

See [CHANGELOG.md](CHANGELOG.md) (bilingual).

## License

[MIT](LICENSE)
