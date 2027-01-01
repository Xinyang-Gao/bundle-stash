package bundlestash.gui;

import bundlestash.BetterBundleMod;
import bundlestash.config.BundleConfig;
import bundlestash.core.BundleEntry;
import bundlestash.core.BundleModel;
import bundlestash.core.ItemCategory;
import bundlestash.core.PanelLayout;
import bundlestash.core.PanelMetrics;
import bundlestash.core.PanelState;
import bundlestash.core.Rect;
import bundlestash.core.Romanizer;
import bundlestash.platform.McAccess;
import bundlestash.platform.McGraphics;
import bundlestash.platform.SearchField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 侧栏控制器：把"数据模型 + 布局 + 状态"编排成一次完整的交互周期。
 * 渲染与输入都从这里取同一个 {@link PanelLayout}，两者永远不会算出不同的坐标。
 */
public final class BundlePanelController {

    private static final List<ItemCategory> CATEGORIES = List.of(ItemCategory.values());

    /** 快照刷新间隔：服务端每次同步都要上百毫秒，本地没必要每帧重算。 */
    private static final long MODEL_REFRESH_MS = 100L;

    private final PanelState state;
    private final BundlePanelRenderer<ItemStack> renderer = new BundlePanelRenderer<>(CATEGORIES);
    private final SearchField searchField;
    private final SettingsPopup<ItemStack> settingsPopup = new SettingsPopup<>();
    private final CategoryPopup<ItemStack> categoryPopup = new CategoryPopup<>();

    private final BundleConfig config;
    private BundleModel<ItemStack> model = BundleModel.empty();
    private List<BundleEntry<ItemStack>> view = List.of();
    private PanelLayout layout;
    private int hoveredBundleSlot = -1;
    private long lastModelUpdateMs = -1L;
    private int lastFingerprint;
    private boolean fingerprintValid;
    private boolean viewDirty = true;

    /** 布局缓存：只有影响几何的输入变了才重建，避免每帧造几十个矩形。 */
    private LayoutKey layoutKey;
    private PanelLayout cachedLayout;
    private boolean draggingScrollbar;

    /**
     * 决定 {@link PanelLayout} 结果的全部输入。record 的 equals 就是缓存键，
     * 配置字段通过 {@code baseMetrics()} 进 metrics，合成书/创造模式占用区通过 reserved 进键。
     */
    private record LayoutKey(Rect screen, int windowWidth, int windowHeight, PanelMetrics metrics,
                             List<Rect> reserved, PanelLayout.Side preferred) {
    }

    public BundlePanelController(Romanizer romanizer, BundleConfig config) {
        this.state = new PanelState(romanizer);
        this.config = config;
        this.state.setCategory(config.lastCategory);
        this.searchField = new SearchField(query -> {
            state.setQuery(query);
            viewDirty = true;
        });
    }

    public PanelState state() {
        return state;
    }

    public BundleConfig config() {
        return config;
    }

    public SearchField searchField() {
        return searchField;
    }

    // ------------------------------------------------------------ 布局

    private PanelLayout layoutFor(Rect screenRect) {
        int windowWidth = McAccess.windowWidth();
        int windowHeight = McAccess.windowHeight();
        List<Rect> reserved = McAccess.vanillaReserved(screenRect);
        PanelMetrics metrics = baseMetrics().withRowsFitting(windowHeight - Math.max(2, screenRect.y()) - 4);
        PanelLayout.Side preferred = preferredSide();
        LayoutKey key = new LayoutKey(screenRect, windowWidth, windowHeight, metrics, reserved, preferred);
        if (key.equals(layoutKey)) return cachedLayout;

        // 优先用配置列数放在首选侧；放不下就逐级减少列数，而不是压到配方书/界面上。
        // 首选侧实在放不下时才退到另一侧，两侧都放不下由 PanelLayout 夹取兜底。
        PanelLayout.Side side = null;
        PanelMetrics chosen = null;
        for (PanelLayout.Side candidate : new PanelLayout.Side[]{preferred, opposite(preferred)}) {
            for (int cols = metrics.columns(); cols >= 2; cols--) {
                PanelMetrics m = cols == metrics.columns() ? metrics : metrics.withColumns(cols);
                if (PanelLayout.fitsOnSide(screenRect, candidate, m, windowWidth, reserved)) {
                    side = candidate;
                    chosen = m;
                    break;
                }
            }
            if (side != null) break;
        }
        if (side == null) {
            side = preferred;
            chosen = metrics.withColumns(2);
        }
        PanelLayout built = PanelLayout.fitting(screenRect, side, chosen, windowWidth, windowHeight, reserved);
        cachedLayout = built;
        layoutKey = key;
        return built;
    }

    private static int categoryIndexOf(ItemCategory category) {
        for (int i = 0; i < CATEGORIES.size(); i++) {
            if (CATEGORIES.get(i) == category) return i;
        }
        return -1;
    }

    /** 合成书打开时占用界面左侧，把面板让到右边去。 */
    private PanelLayout.Side preferredSide() {
        PanelLayout.Side side = config.side();
        if (config.avoidRecipeBook && side == PanelLayout.Side.LEFT && isRecipeBookOpen()) {
            return PanelLayout.Side.RIGHT;
        }
        return side;
    }

    private static PanelLayout.Side opposite(PanelLayout.Side side) {
        return side == PanelLayout.Side.LEFT ? PanelLayout.Side.RIGHT : PanelLayout.Side.LEFT;
    }

    private PanelMetrics baseMetrics() {
        // 更紧凑的边距/滚动条，尽量给原版界面留出空间；gap=1 保留经典槽位分隔线
        return new PanelMetrics(config.columns, config.rows, config.cellSize, 1, 4, config.screenGap,
                6, config.searchEnabled ? 16 : 0, 15);
    }

    // ------------------------------------------------------------ 显示状态

    private boolean panelActive() {
        return config.enabled && state.isVisible();
    }

    private boolean isRecipeBookOpen() {
        return McAccess.isRecipeBookOpen();
    }

    // ------------------------------------------------------------ 渲染

    public void render(Rect screenRect, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        if (now - lastModelUpdateMs >= MODEL_REFRESH_MS) {
            this.lastModelUpdateMs = now;
            refreshModelIfStale();
        }
        recomputeViewIfDirty();
        this.layout = layoutFor(screenRect);

        McGraphics mcGraphics = new McGraphics(graphics);
        if (config.toggleButton) {
            renderer.drawCornerButton(layout, mcGraphics, mouseX, mouseY, panelActive() || isModal());
        }

        if (panelActive()) {
            renderPanel(screenRect, graphics, mcGraphics, mouseX, mouseY, partialTick);
        } else {
            searchField.setVisible(false);
            hoveredBundleSlot = -1;
            draggingScrollbar = false;
        }
        if (isModal()) draggingScrollbar = false;

        int windowWidth = McAccess.windowWidth();
        int windowHeight = McAccess.windowHeight();
        if (categoryPopup.isOpen()) {
            categoryPopup.layout(layout.categoryButton(), windowWidth, windowHeight, CATEGORIES.size());
            categoryPopup.render(mcGraphics, CATEGORIES, state.category(), mouseX, mouseY);
        }
        // 设置弹窗以面板为中心，尽量少盖住原版容器；面板隐藏时以容器界面为中心
        if (settingsPopup.isOpen()) {
            settingsPopup.layout(panelActive() ? layout.panel() : screenRect, windowWidth, windowHeight);
            settingsPopup.render(mcGraphics, config, mouseX, mouseY);
        }
    }

    /**
     * 先用无分配的指纹问一句"背包动过吗"：没动就整份跳过快照重建与视图重算，
     * 动了才采集（含空收纳袋：bundleCount() 才能如实反映"背包里有没有收纳袋"）。
     */
    private void refreshModelIfStale() {
        int fingerprint = McAccess.snapshotFingerprint();
        if (!fingerprintValid || fingerprint != lastFingerprint) {
            this.fingerprintValid = true;
            this.lastFingerprint = fingerprint;
            this.model = McAccess.collectBundles(true);
            this.viewDirty = true;
        }
    }

    private void recomputeViewIfDirty() {
        if (!viewDirty) return;
        this.view = state.computeView(model, McAccess::nameOf);
        this.viewDirty = false;
    }

    /**
     * 交互前保证 model/view 是当下的，不受 100ms 渲染节流影响。
     * <p>
     * 点击事件发生在两帧之间：这期间玩家可能刚点过 vanilla 槽位，
     * 若沿用旧快照里的 containerSlot / groupIndex，会把交互包发到错误的槽位。
     */
    private void ensureFreshModel() {
        refreshModelIfStale();
        recomputeViewIfDirty();
    }

    /** 面板本体（搜索框、网格、底部统计）以及面板上方的浮动物品补画。 */
    private void renderPanel(Rect screenRect, GuiGraphicsExtractor graphics, McGraphics mcGraphics,
                             int mouseX, int mouseY, float partialTick) {
        PanelMetrics metrics = layout.metrics();
        state.clampScroll(rowsOf(view.size(), metrics.columns()), metrics);

        searchField.setVisible(config.searchEnabled);
        if (config.searchEnabled) searchField.applyRect(layout.searchBar());

        int hovered = renderer.render(new BundlePanelRenderer.Request<>(
                layout, view, model, state, mcGraphics, state.category(),
                searchField.isFocused(), mouseX, mouseY));

        // 输入框自己画，顺序可控（画在面板背景之上），不依赖界面的子控件列表
        if (config.searchEnabled) {
            searchField.render(graphics, mouseX, mouseY, partialTick);
        }

        // 把鼠标上正在拖动的物品画在面板之上，否则面板背景会把它挡住，
        // 导致往面板里放/从面板里取时看不清具体是什么
        drawCarriedOnTop(graphics, mouseX, mouseY);

        hoveredBundleSlot = hovered >= 0 && hovered < view.size()
                ? model.groups().get(view.get(hovered).groupIndex()).containerSlot()
                : -1;
    }

    /** 悬停条目所属收纳袋的容器槽位，用于高亮；无法交互时为 -1。 */
    public int hoveredBundleSlot() {
        return hoveredBundleSlot;
    }

    private static int rowsOf(int items, int columns) {
        return Math.max(1, (items + columns - 1) / columns);
    }

    /**
     * 把玩家手上正在拖动的物品画在面板之上。原版虽然也会画这个"浮动物品"，
     * 但它可能在面板之前被绘制而被面板背景盖住，这里在面板之后补画一次保证可见。
     */
    private void drawCarriedOnTop(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        ItemStack carried = client.player.containerMenu.getCarried();
        if (carried.isEmpty()) return;
        if (layout == null || !layout.panel().contains(mouseX, mouseY)) return;
        int x = mouseX - 8;
        int y = mouseY - 8;
        graphics.item(carried, x, y);
        graphics.itemDecorations(client.font, carried, x, y);
    }

    // ------------------------------------------------------------ 输入

    /**
     * @return {@code true} 表示点击已被侧栏消费
     */
    public boolean mouseClicked(MouseButtonEvent event, Rect screenRect, boolean doubleClick) {
        if (layout == null) return false;
        double mouseX = event.x();
        double mouseY = event.y();

        // 分类下拉菜单按模态处理：选中一行即切换并关闭，点外部关闭
        if (categoryPopup.isOpen()) {
            searchField.unfocus();
            categoryPopup.layout(layout.categoryButton(), McAccess.windowWidth(),
                    McAccess.windowHeight(), CATEGORIES.size());
            if (categoryPopup.bounds().contains(mouseX, mouseY)) {
                if (McAccess.isLeftClick(event)) {
                    int index = categoryPopup.handleClick(mouseX, mouseY);
                    if (index >= 0 && index < CATEGORIES.size()) {
                        state.setCategory(CATEGORIES.get(index));
                        viewDirty = true;
                        BetterBundleMod.instance().saveConfig();
                    }
                    categoryPopup.close();
                }
            } else {
                categoryPopup.close();
            }
            return true;
        }

        // 设置弹窗打开时按模态处理：点内部操作控件，点外部关闭，一律吞掉事件
        if (settingsPopup.isOpen()) {
            // 模态期间不该继续往搜索框里打字
            searchField.unfocus();
            settingsPopup.layout(panelActive() ? layout.panel() : screenRect,
                    McAccess.windowWidth(), McAccess.windowHeight());
            boolean leftClick = McAccess.isLeftClick(event);
            if (settingsPopup.bounds().contains(mouseX, mouseY)) {
                if (settingsPopup.closeButton().contains(mouseX, mouseY)) {
                    if (leftClick) settingsPopup.close();
                } else if (leftClick && settingsPopup.handleClick(mouseX, mouseY, config)) {
                    BetterBundleMod.instance().saveConfig();
                    viewDirty = true;
                }
            } else {
                settingsPopup.close();
            }
            return true;
        }

        // 唯一角落按钮：左键显隐侧栏，右键或 Shift+左键打开设置
        if (config.toggleButton && layout.cornerButton().contains(mouseX, mouseY)) {
            if (McAccess.isRightClick(event) || (McAccess.isLeftClick(event) && event.hasShiftDown())) {
                searchField.unfocus();
                settingsPopup.open();
            } else if (McAccess.isLeftClick(event)) {
                state.toggleVisible();
                BetterBundleMod.instance().saveConfig();
            }
            return true;
        }

        if (!panelActive()) return false;

        // 输入框自己接管焦点与光标（键盘事件由 KeyboardHandlerMixin 转发给它）
        if (config.searchEnabled && layout.searchBar().contains(mouseX, mouseY)) {
            searchField.onMouseClicked(event, doubleClick);
            return true;
        }

        if (layout.categoryButton().contains(mouseX, mouseY)) {
            if (McAccess.isLeftClick(event)) {
                searchField.unfocus();
                categoryPopup.open();
            }
            return true;
        }

        if (!layout.isInsidePanel(mouseX, mouseY)) return false;

        searchField.unfocus();

        // 滚动条优先于"放入手持物"：点轨道或拖滑块时不该顺手把鼠标上的物品塞进袋子
        if (layout.scrollbar().contains(mouseX, mouseY)) {
            if (McAccess.isLeftClick(event)) {
                ensureFreshModel();
                int rows = rowsOf(view.size(), layout.metrics().columns());
                state.scrollTo(layout.scrollRowAt(mouseY, rows), rows, layout.metrics());
                draggingScrollbar = true;
            }
            return true;
        }

        // 发动作前刷新快照：此处拿到的是"当下"的槽位号，而不是上一帧的
        ensureFreshModel();

        if (carriedIsNotEmpty()) {
            // 面板内点击一律吞掉事件，避免 vanilla 把鼠标上的物品丢到地上。
            // 没有可用收纳袋时 depositCarried 是空操作，物品会留在鼠标上。
            BundleActions.depositCarried(model);
            return true;
        }

        int pressed = layout.cellIndexAt(mouseX, mouseY, state.scrollRow());
        if (pressed < 0 || pressed >= view.size()) return true;

        BundleEntry<ItemStack> entry = view.get(pressed);
        boolean preferContainer = !McAccess.isInventoryScreen();
        // 右键与 Shift+左键同为"快速取出到空格子"；右键不再被静默吞掉
        boolean quickTake = event.hasShiftDown() || McAccess.isRightClick(event);
        if (quickTake) {
            if (!BundleActions.takeToSlot(model, entry, preferContainer)) {
                BundleActions.takeToCursor(model, entry);
            }
        } else {
            BundleActions.takeToCursor(model, entry);
        }
        return true;
    }

    /** 侧栏区域内的抬起事件一律吞掉，避免 vanilla 把鼠标上的东西丢到地上。 */
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingScrollbar) {
            draggingScrollbar = false;
            return true;
        }
        if (isModal()) return true;
        return layout != null && panelActive() && layout.panel().contains(event.x(), event.y());
    }

    /** 弹窗是否按模态拦截输入；{@link BundleInput} 用它保证各类事件表现一致。 */
    public boolean isModal() {
        return settingsPopup.isOpen() || categoryPopup.isOpen();
    }

    /** 滚动条拖拽；返回 true 表示这次拖拽已被侧栏消费。 */
    public boolean mouseDragged(double mouseX, double mouseY) {
        if (!draggingScrollbar || layout == null || !panelActive()) return false;
        int rows = rowsOf(view.size(), layout.metrics().columns());
        state.scrollTo(layout.scrollRowAt(mouseY, rows), rows, layout.metrics());
        return true;
    }

    /**
     * Esc 键：弹窗打开时先关弹窗，避免这一下直接关掉容器界面。
     *
     * @return 是否已消费这次按键
     */
    public boolean onEscape() {
        if (categoryPopup.isOpen()) {
            categoryPopup.close();
            return true;
        }
        if (settingsPopup.isOpen()) {
            settingsPopup.close();
            return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta) {
        if (layout == null || !panelActive() || scrollDelta == 0 || isModal()) return false;
        // 大滚动量一次多行，触控板/高分辨率滚轮不再逐行爬
        int steps = Math.max(1, Math.min(4, (int) Math.abs(scrollDelta)));
        int delta = scrollDelta > 0 ? -steps : steps;

        // 分类按钮上滚轮直接切换分类，省得点开菜单
        if (layout.categoryButton().contains(mouseX, mouseY)) {
            int current = categoryIndexOf(state.category());
            if (current >= 0) {
                state.setCategory(CATEGORIES.get(Math.floorMod(current + delta, CATEGORIES.size())));
                viewDirty = true;
                BetterBundleMod.instance().saveConfig();
            }
            return true;
        }

        if (!layout.isInsidePanel(mouseX, mouseY)) return false;
        int rows = rowsOf(view.size(), layout.metrics().columns());
        state.scrollBy(delta, rows, layout.metrics());
        return true;
    }

    /** 空格 + 点击/拖拽：把槽位里的东西收进袋子。 */
    public boolean handleBulkInsert(Slot slot) {
        if (!panelActive()) return false;
        ensureFreshModel();
        return BundleActions.stashSlot(model, slot);
    }

    private boolean carriedIsNotEmpty() {
        return McAccess.menu().map(menu -> !menu.getCarried().isEmpty()).orElse(false);
    }
}
