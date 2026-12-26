package bundlestash.core;

import java.util.ArrayList;
import java.util.List;

/**
 * 侧栏的完整几何布局。
 * <p>
 * 旧版在渲染处与点击判定处各算一遍坐标（还夹杂 {@code +16}、{@code -10}、{@code +24}
 * 之类的魔数），结果就是"看着悬停在第 3 格、实际点到第 5 格"。这里改为一次算好所有矩形，
 * 渲染、点击、滚动、拖拽全部复用同一批矩形。
 * <p>
 * 结构上分三块，互相独立：
 * <ul>
 *   <li>{@link #categoryButtons()} —— 横向排在容器界面上方（放不下时改为下方）的分类按钮条</li>
 *   <li>{@link #panel()} —— 贴在容器界面一侧的面板（搜索框 + 网格 + 底部统计）</li>
 *   <li>{@link #toggleButton()} / {@link #settingsButton()} —— 界面角落的开关与设置按钮</li>
 * </ul>
 * <p>
 * 构造时把格子矩形也一并算好，渲染与命中检测直接读表，不再逐格造对象。
 * 分类条、角落按钮与面板都有窗口边界夹取；窄窗口下分类条会自动压缩图标间距并隐藏
 * 选中分类的文字，矮窗口下分类条改放下方并避开面板，不会画到窗口外或与面板重叠。
 */
public final class PanelLayout {

    /** 分类按钮里小图标的常规边长。 */
    public static final int CATEGORY_ICON = 16;
    /** 分类按钮高度（= 原版按钮贴图 {@code widget/button} 的原生高度 20，图标上下各留 2px）。 */
    public static final int CATEGORY_BUTTON_H = 20;
    /** 分类按钮内部的水平留白。 */
    public static final int CATEGORY_PAD = 3;
    /** 分类按钮之间的常规间距。 */
    public static final int CATEGORY_GAP = 2;
    /** 分类条与容器界面/面板边缘的间距。 */
    public static final int CATEGORY_BAR_GAP = 4;
    /** 窗口边缘安全边距。 */
    public static final int WINDOW_MARGIN = 2;
    /** 角落开关/设置按钮的边长与纵向间距。 */
    private static final int CORNER_BUTTON = 20;
    private static final int CORNER_GAP = 2;

    private final PanelMetrics metrics;

    private final Rect panel;
    private final List<Rect> categoryButtons;
    private final List<Rect> categoryIcons;
    private final List<Integer> categoryLabelStarts;
    private final List<Rect> cells;
    private final Rect searchBar;
    private final Rect scrollbar;
    private final Rect grid;
    private final Rect footer;
    private final Rect toggleButton;
    private final Rect settingsButton;

    public enum Side { LEFT, RIGHT }

    /**
     * 顶部分类条的布局参数。
     * 分类名的文字宽度由上层（拿得到字体）算好传进来，这一层保持纯几何、不依赖字体 API。
     * 只需要当前选中项的宽度——其余按钮只画小图标，不画文字。
     *
     * @param count              分类数量
     * @param selectedIndex      当前选中的下标（该按钮会展开显示分类名），-1 表示无
     * @param selectedLabelWidth 选中分类名的文字宽度（px）
     */
    public record CategoryTabs(int count, int selectedIndex, int selectedLabelWidth) {
    }

    /**
     * @param screen       容器屏幕的绘制区域
     * @param side         面板位于屏幕哪一侧
     * @param metrics      尺寸参数
     * @param windowWidth  窗口宽度，用于保证分类条与角落按钮不会被挤出屏幕
     * @param windowHeight 窗口高度，用于给分类条选择上下位置、检查面板是否越界
     * @param tabs         顶部分类条参数
     */
    public PanelLayout(Rect screen, Side side, PanelMetrics metrics, int windowWidth, int windowHeight,
                       CategoryTabs tabs) {
        this.metrics = metrics;

        int gridW = metrics.gridWidth();
        int gridH = metrics.gridHeight();
        int searchBlock = metrics.searchHeight() > 0 ? metrics.searchHeight() + metrics.gap() : 0;
        int contentTop = metrics.padding() + searchBlock;
        int panelWidth = metrics.padding() * 2 + metrics.scrollbarWidth() + metrics.gap() + gridW;
        int panelHeight = contentTop + gridH + metrics.gap() + metrics.footerHeight() + metrics.padding();

        // ---------------------------------------------------------- 侧栏面板
        int rawPanelX = side == Side.LEFT
                ? screen.x() - metrics.screenGap() - panelWidth
                : screen.right() + metrics.screenGap();
        int panelX = clamp(rawPanelX, WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowWidth - panelWidth - WINDOW_MARGIN));
        int panelY = clamp(screen.y(), WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowHeight - panelHeight - WINDOW_MARGIN));
        this.panel = new Rect(panelX, panelY, panelWidth, panelHeight);

        int contentX = panelX + metrics.padding();
        int contentWidth = panelWidth - metrics.padding() * 2;
        this.searchBar = new Rect(contentX, panelY + metrics.padding(), contentWidth, metrics.searchHeight());

        int contentY = panelY + contentTop;
        this.scrollbar = new Rect(contentX, contentY, metrics.scrollbarWidth(), gridH);
        this.grid = new Rect(contentX + metrics.scrollbarWidth() + metrics.gap(), contentY, gridW, gridH);
        this.footer = new Rect(grid.x(), panelY + contentTop + gridH + metrics.gap(),
                gridW, metrics.footerHeight());

        // ---------------------------------------------------------- 顶部分类条
        int count = Math.max(0, tabs.count());
        int maxBarWidth = Math.max(0, windowWidth - WINDOW_MARGIN * 2);
        int iconSize = CATEGORY_ICON;
        int pad = CATEGORY_PAD;
        int barGap = CATEGORY_GAP;
        int baseWidth = count * (pad * 2 + iconSize) + Math.max(0, count - 1) * barGap;
        if (baseWidth > maxBarWidth) {
            // 窄窗口：先去掉按钮间距，再缩小图标，最后才裁掉选中分类的文字
            barGap = 0;
            baseWidth = count * (pad * 2 + iconSize);
        }
        if (baseWidth > maxBarWidth && count > 0) {
            pad = 1;
            iconSize = Math.max(0, (maxBarWidth - count * pad * 2) / count);
            baseWidth = count * (pad * 2 + iconSize);
        }

        int selected = count > 0 ? tabs.selectedIndex() : -1;
        int labelWidth = selected >= 0 && selected < count
                ? clamp(tabs.selectedLabelWidth(), 0, Math.max(0, maxBarWidth - baseWidth - pad))
                : 0;
        int[] widths = new int[count];
        int totalWidth = 0;
        for (int i = 0; i < count; i++) {
            int label = i == selected ? labelWidth : 0;
            widths[i] = pad + iconSize + pad + (label > 0 ? pad + label : 0);
            totalWidth += widths[i];
        }
        totalWidth += Math.max(0, count - 1) * barGap;

        int barX = clamp(screen.x() + (screen.width() - totalWidth) / 2,
                WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowWidth - totalWidth - WINDOW_MARGIN));

        // 优先放在界面与面板上方；放不下改放下方；两者都放不下时夹在窗口内并避开面板
        int above = Math.min(screen.y(), panel.y()) - CATEGORY_BAR_GAP - CATEGORY_BUTTON_H;
        int below = Math.max(screen.bottom(), panel.bottom()) + CATEGORY_BAR_GAP;
        int barY;
        if (above >= WINDOW_MARGIN) {
            barY = above;
        } else if (below + CATEGORY_BUTTON_H <= windowHeight - WINDOW_MARGIN) {
            barY = below;
        } else {
            barY = clamp(above, WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowHeight - CATEGORY_BUTTON_H - WINDOW_MARGIN));
        }
        if (new Rect(barX, barY, totalWidth, CATEGORY_BUTTON_H).intersects(panel)) {
            int panelAbove = panel.y() - CATEGORY_BAR_GAP - CATEGORY_BUTTON_H;
            int panelBelow = panel.bottom() + CATEGORY_BAR_GAP;
            if (panelAbove >= WINDOW_MARGIN) {
                barY = panelAbove;
            } else if (panelBelow + CATEGORY_BUTTON_H <= windowHeight - WINDOW_MARGIN) {
                barY = panelBelow;
            }
        }

        List<Rect> buttons = new ArrayList<>(count);
        List<Rect> icons = new ArrayList<>(count);
        List<Integer> labelStarts = new ArrayList<>(count);
        int cursor = barX;
        for (int i = 0; i < count; i++) {
            buttons.add(new Rect(cursor, barY, widths[i], CATEGORY_BUTTON_H));
            icons.add(new Rect(cursor + pad,
                    barY + (CATEGORY_BUTTON_H - iconSize) / 2, iconSize, iconSize));
            labelStarts.add(cursor + pad + iconSize + pad);
            cursor += widths[i] + barGap;
        }
        this.categoryButtons = List.copyOf(buttons);
        this.categoryIcons = List.copyOf(icons);
        this.categoryLabelStarts = List.copyOf(labelStarts);

        // ---------------------------------------------------------- 角落按钮
        // 放在面板的**另一侧**，避免面板挪到右边时按钮被压在面板下面
        int buttonX = side == Side.LEFT
                ? screen.right() + metrics.screenGap()
                : screen.x() - metrics.screenGap() - CORNER_BUTTON;
        buttonX = clamp(buttonX, WINDOW_MARGIN,
                Math.max(WINDOW_MARGIN, windowWidth - CORNER_BUTTON - WINDOW_MARGIN));
        int buttonY = clamp(screen.y() + 2, WINDOW_MARGIN,
                Math.max(WINDOW_MARGIN, windowHeight - (CORNER_BUTTON * 2 + CORNER_GAP) - WINDOW_MARGIN));
        this.toggleButton = new Rect(buttonX, buttonY, CORNER_BUTTON, CORNER_BUTTON);
        this.settingsButton = new Rect(buttonX, buttonY + CORNER_BUTTON + CORNER_GAP,
                CORNER_BUTTON, CORNER_BUTTON);

        // 格子矩形一次算好：渲染循环与命中检测都直接读，不再每格/每次点击 new Rect
        int step = metrics.cell() + metrics.gap();
        List<Rect> cells = new ArrayList<>(metrics.rows() * metrics.columns());
        for (int row = 0; row < metrics.rows(); row++) {
            for (int col = 0; col < metrics.columns(); col++) {
                cells.add(new Rect(grid.x() + col * step, grid.y() + row * step,
                        metrics.cell(), metrics.cell()));
            }
        }
        this.cells = List.copyOf(cells);
    }

    /**
     * 构造一份完整的布局，必要时逐级减少可见行数，直到面板与分类条都能完整落在窗口内且互不重叠。
     * 供控制器和测试共用，避免"布局策略"在两层各写一份。
     */
    public static PanelLayout fitting(Rect screen, Side side, PanelMetrics metrics,
                                      int windowWidth, int windowHeight, CategoryTabs tabs) {
        PanelMetrics rows = metrics;
        PanelLayout built = new PanelLayout(screen, side, rows, windowWidth, windowHeight, tabs);
        while ((!built.fitsVertically(windowHeight) || !built.categoryBarAvoidsPanel()) && rows.rows() > 1) {
            rows = rows.withRows(rows.rows() - 1);
            built = new PanelLayout(screen, side, rows, windowWidth, windowHeight, tabs);
        }
        return built;
    }

    /** 面板按指定侧别摆放时，未经窗口夹取的原始位置是否完整落在窗口内。 */
    public static boolean fitsOnSide(Rect screen, Side side, PanelMetrics metrics, int windowWidth) {
        int panelWidth = metrics.padding() * 2 + metrics.scrollbarWidth() + metrics.gap() + metrics.gridWidth();
        int rawX = side == Side.LEFT
                ? screen.x() - metrics.screenGap() - panelWidth
                : screen.right() + metrics.screenGap();
        return rawX >= WINDOW_MARGIN && rawX + panelWidth <= windowWidth - WINDOW_MARGIN;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    public Rect panel() { return panel; }
    public Rect searchBar() { return searchBar; }
    public Rect scrollbar() { return scrollbar; }
    public Rect grid() { return grid; }
    public Rect footer() { return footer; }
    public Rect toggleButton() { return toggleButton; }
    public Rect settingsButton() { return settingsButton; }
    public PanelMetrics metrics() { return metrics; }

    /** 顶部分类按钮的矩形列表（构造时已定型，可直接读）。 */
    public List<Rect> categoryButtons() {
        return categoryButtons;
    }

    /** 分类按钮里小图标的矩形（窄窗口下会等比缩小）。 */
    public Rect categoryIconRect(int index) {
        return index < 0 || index >= categoryIcons.size() ? null : categoryIcons.get(index);
    }

    /** 分类名文字的起始 x（紧跟在小图标右侧）。 */
    public int categoryLabelStart(int index) {
        return index < 0 || index >= categoryLabelStarts.size() ? 0 : categoryLabelStarts.get(index);
    }

    /** 某个格子（行、列）的矩形；正常范围直接读构造时算好的表，零分配。 */
    public Rect cellRect(int row, int col) {
        if (row < 0 || row >= metrics.rows() || col < 0 || col >= metrics.columns()) {
            // 越界属于异常调用，保持返回非 null 的旧契约，就地算一次
            int step = metrics.cell() + metrics.gap();
            return new Rect(grid.x() + col * step, grid.y() + row * step, metrics.cell(), metrics.cell());
        }
        return cells.get(row * metrics.columns() + col);
    }

    /** 第 {@code flatIndex} 个格子（考虑滚动偏移后）在屏幕上的矩形。 */
    public Rect cellRectByIndex(int flatIndex, int scrollRow) {
        int row = flatIndex / metrics.columns() - scrollRow;
        int col = flatIndex % metrics.columns();
        return cellRect(row, col);
    }

    /**
     * 命中检测：返回鼠标所在格子的扁平下标。
     *
     * @return 命中的扁平下标；不在网格内返回 {@code -1}
     */
    public int cellIndexAt(double mouseX, double mouseY, int scrollRow) {
        if (!grid.contains(mouseX, mouseY)) return -1;
        int step = metrics.cell() + metrics.gap();
        int col = (int) ((mouseX - grid.x()) / step);
        int row = (int) ((mouseY - grid.y()) / step);
        if (col < 0 || col >= metrics.columns() || row < 0 || row >= metrics.rows()) return -1;
        // 等价于 cellRect(row, col).contains(...)，但不用为每次点击临时造矩形：
        // 落点在格间距里时 dx/dy 会 >= cell，直接判为未命中
        double dx = mouseX - grid.x() - col * step;
        double dy = mouseY - grid.y() - row * step;
        if (dx >= metrics.cell() || dy >= metrics.cell()) return -1;
        return (scrollRow + row) * metrics.columns() + col;
    }

    /** 命中检测：返回鼠标所在的分类按钮下标，未命中返回 {@code -1}。 */
    public int categoryIndexAt(double mouseX, double mouseY) {
        for (int i = 0; i < categoryButtons.size(); i++) {
            if (categoryButtons.get(i).contains(mouseX, mouseY)) return i;
        }
        return -1;
    }

    public boolean isInsidePanel(double mouseX, double mouseY) {
        return panel.contains(mouseX, mouseY);
    }

    /**
     * 滚动条滑块矩形；不需要滚动时返回 {@code null}。
     * <p>
     * 滑块位置 = 轨道行程 ×（当前滚动行 / 最大滚动量）。当前行必须夹到
     * {@code [0, maxScroll]}——历史上这里错把 {@code maxScroll} 当"总行数"传给了
     * 另一个夹取函数，导致总行数不足两屏时上界恒为 0、滑块永远钉在顶端。
     */
    public Rect scrollbarThumb(int scrollRow, int totalRows) {
        int maxScroll = Math.max(0, totalRows - metrics.rows());
        if (maxScroll <= 0) return null;
        int trackHeight = scrollbar.height();
        int thumb = Math.max(12, trackHeight * metrics.rows() / totalRows);
        int clamped = Math.max(0, Math.min(scrollRow, maxScroll));
        int y = scrollbar.y() + (trackHeight - thumb) * clamped / maxScroll;
        return new Rect(scrollbar.x(), y, scrollbar.width(), thumb);
    }

    /** 面板水平方向是否完整落在屏幕内（窗口过窄时应换边）。 */
    public boolean fitsHorizontally(int windowWidth) {
        return panel.x() >= 0 && panel.right() <= windowWidth;
    }

    /** 面板竖直方向是否完整落在屏幕内（窗口过矮时应减少可见行数）。 */
    public boolean fitsVertically(int windowHeight) {
        return panel.y() >= 0 && panel.bottom() <= windowHeight;
    }

    /** 整条分类按钮的外接矩形，用于滚轮切分类等命中判断。 */
    public Rect categoryBar() {
        if (categoryButtons.isEmpty()) return new Rect(0, 0, 0, 0);
        Rect first = categoryButtons.get(0);
        Rect last = categoryButtons.get(categoryButtons.size() - 1);
        return new Rect(first.x(), first.y(), last.right() - first.x(), CATEGORY_BUTTON_H);
    }

    /** 分类条与面板是否没有重叠（极窄/极矮窗口下的布局检查）。 */
    public boolean categoryBarAvoidsPanel() {
        return !categoryBar().intersects(panel);
    }

    /** 角落按钮是否完整落在窗口内。 */
    public boolean cornerButtonsFit(int windowWidth, int windowHeight) {
        return toggleButton.x() >= 0 && settingsButton.right() <= windowWidth
                && toggleButton.y() >= 0 && settingsButton.bottom() <= windowHeight;
    }

    /**
     * 由鼠标在滚动条轨道上的 y 反推目标滚动行：让滑块中心跟随光标。
     * <p>
     * 与 {@link #scrollbarThumb(int, int)} 用同一套 trackHeight / thumb / maxScroll，
     * 保证"画出来的滑块"和"点上去跳到的行"不会错位（拖拽时尤其明显）。
     */
    public int scrollRowAt(double mouseY, int totalRows) {
        int maxScroll = Math.max(0, totalRows - metrics.rows());
        if (maxScroll <= 0) return 0;
        int trackHeight = scrollbar.height();
        int thumb = Math.max(12, trackHeight * metrics.rows() / totalRows);
        int travel = Math.max(1, trackHeight - thumb);
        double ratio = (mouseY - scrollbar.y() - thumb / 2.0) / travel;
        return Math.max(0, Math.min(maxScroll, (int) Math.round(ratio * maxScroll)));
    }
}
