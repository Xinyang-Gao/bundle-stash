package bundlestash.core;

import java.util.ArrayList;
import java.util.List;

/**
 * 侧栏的完整几何布局。
 * <p>
 * 渲染、点击、滚动、拖拽全部复用同一批构造时算好的矩形，不重复推算坐标。
 * <p>
 * 与旧版相比，UI 元素收敛到两处，彻底避开原版界面：
 * <ul>
 *   <li>{@link #panel()} —— 贴在容器界面一侧的面板，自上而下依次为
 *       {@link #categoryButton()}（分类下拉入口）、{@link #searchBar()}、网格、{@link #footer()}；
 *       分类条不再悬在容器界面上方，因此不会遮挡创造模式的顶部标签栏与配方书标题。</li>
 *   <li>{@link #cornerButton()} —— 唯一的角落按钮（左键显隐、右键设置），
 *       放置时主动避让 {@code reserved} 中的原版占用区。</li>
 * </ul>
 */
public final class PanelLayout {

    /** 面板顶部分类按钮高度（原版 widget/button 原生高度 20）。 */
    public static final int CATEGORY_BUTTON_H = 20;
    /** 分类按钮与搜索框的间距。 */
    public static final int HEADER_GAP = 4;
    /** 窗口边缘安全边距。 */
    public static final int WINDOW_MARGIN = 2;
    /** 唯一角落按钮的边长。 */
    public static final int CORNER_BUTTON = 20;

    private final PanelMetrics metrics;

    private final Rect panel;
    private final Rect categoryButton;
    private final Rect searchBar;
    private final Rect scrollbar;
    private final Rect grid;
    private final Rect footer;
    private final Rect cornerButton;
    private final List<Rect> cells;
    private final List<Rect> reserved;

    public enum Side { LEFT, RIGHT }

    /**
     * @param screen       容器屏幕的绘制区域
     * @param side         面板位于屏幕哪一侧
     * @param metrics      尺寸参数
     * @param windowWidth  窗口（GUI 缩放后）宽度
     * @param windowHeight 窗口（GUI 缩放后）高度
     * @param reserved     原版界面占用区（配方书、创造模式标签栏等），布局需主动避让
     */
    public PanelLayout(Rect screen, Side side, PanelMetrics metrics, int windowWidth, int windowHeight,
                       List<Rect> reserved) {
        this.metrics = metrics;
        this.reserved = reserved == null ? List.of() : List.copyOf(reserved);

        int gridW = metrics.gridWidth();
        int gridH = metrics.gridHeight();
        int searchBlock = metrics.searchHeight() > 0 ? metrics.searchHeight() + HEADER_GAP : 0;
        int contentTop = metrics.padding() + CATEGORY_BUTTON_H + HEADER_GAP + searchBlock;
        int panelWidth = panelWidth(metrics);
        int panelHeight = contentTop + gridH + metrics.gap() + metrics.footerHeight() + metrics.padding();

        int rawPanelX = side == Side.LEFT
                ? screen.x() - metrics.screenGap() - panelWidth
                : screen.right() + metrics.screenGap();
        int panelX = clamp(rawPanelX, WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowWidth - panelWidth - WINDOW_MARGIN));
        int panelY = clamp(screen.y(), WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowHeight - panelHeight - WINDOW_MARGIN));
        this.panel = new Rect(panelX, panelY, panelWidth, panelHeight);

        int contentX = panelX + metrics.padding();
        int contentWidth = panelWidth - metrics.padding() * 2;
        this.categoryButton = new Rect(contentX, panelY + metrics.padding(), contentWidth, CATEGORY_BUTTON_H);
        this.searchBar = new Rect(contentX,
                panelY + metrics.padding() + CATEGORY_BUTTON_H + HEADER_GAP,
                contentWidth, metrics.searchHeight());

        int contentY = panelY + contentTop;
        this.scrollbar = new Rect(contentX, contentY, metrics.scrollbarWidth(), gridH);
        this.grid = new Rect(contentX + metrics.scrollbarWidth() + metrics.gap(), contentY, gridW, gridH);
        this.footer = new Rect(grid.x(), panelY + contentTop + gridH + metrics.gap(),
                gridW, metrics.footerHeight());

        this.cornerButton = pickCornerButton(screen, side, windowWidth, windowHeight);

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

    /** 在面板周围挑一个不压面板、不压原版占用区、也不出窗口的位置放唯一角落按钮。 */
    private Rect pickCornerButton(Rect screen, Side side, int windowWidth, int windowHeight) {
        int leftX = screen.x() - metrics.screenGap() - CORNER_BUTTON;
        int rightX = screen.right() + metrics.screenGap();
        int topY = screen.y() + 2;
        int bottomY = screen.bottom() - CORNER_BUTTON - 2;
        int outerPanelX = side == Side.LEFT
                ? panel.x() - metrics.screenGap() - CORNER_BUTTON
                : panel.right() + metrics.screenGap();
        int abovePanelY = panel.y() - metrics.screenGap() - CORNER_BUTTON;
        int belowPanelY = panel.bottom() + metrics.screenGap();

        List<Rect> candidates = List.of(
                new Rect(side == Side.LEFT ? rightX : leftX, topY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(side == Side.LEFT ? rightX : leftX, bottomY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(outerPanelX, topY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(outerPanelX, bottomY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(leftX, topY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(rightX, topY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(screen.x() + (screen.width() - CORNER_BUTTON) / 2, abovePanelY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(screen.x() + (screen.width() - CORNER_BUTTON) / 2, belowPanelY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(outerPanelX, belowPanelY, CORNER_BUTTON, CORNER_BUTTON),
                new Rect(outerPanelX, abovePanelY, CORNER_BUTTON, CORNER_BUTTON)
        );
        Rect best = null;
        int bestOverlap = Integer.MAX_VALUE;
        for (Rect candidate : candidates) {
            Rect clamped = clampToWindow(candidate, windowWidth, windowHeight);
            if (clamped.intersects(panel) || clamped.intersects(screen)) continue;
            int overlap = reservedArea(clamped);
            if (overlap == 0) return clamped;
            if (overlap < bestOverlap) {
                bestOverlap = overlap;
                best = clamped;
            }
        }
        return best != null ? best : clampToWindow(candidates.get(0), windowWidth, windowHeight);
    }

    private int reservedArea(Rect rect) {
        int area = 0;
        for (Rect r : reserved) {
            if (!rect.intersects(r)) continue;
            area += Math.max(0, Math.min(rect.right(), r.right()) - Math.max(rect.x(), r.x()))
                    * Math.max(0, Math.min(rect.bottom(), r.bottom()) - Math.max(rect.y(), r.y()));
        }
        return area;
    }

    private static Rect clampToWindow(Rect rect, int windowWidth, int windowHeight) {
        int x = clamp(rect.x(), WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowWidth - rect.width() - WINDOW_MARGIN));
        int y = clamp(rect.y(), WINDOW_MARGIN, Math.max(WINDOW_MARGIN, windowHeight - rect.height() - WINDOW_MARGIN));
        return new Rect(x, y, rect.width(), rect.height());
    }

    /**
     * 构造一份完整的布局，必要时逐级减少可见行数，直到面板完整落在窗口内且不与原版占用区重叠。
     */
    public static PanelLayout fitting(Rect screen, Side side, PanelMetrics metrics,
                                      int windowWidth, int windowHeight, List<Rect> reserved) {
        PanelMetrics rows = metrics;
        PanelLayout built = new PanelLayout(screen, side, rows, windowWidth, windowHeight, reserved);
        while ((!built.fitsVertically(windowHeight) || built.overlapsReserved()) && rows.rows() > 1) {
            rows = rows.withRows(rows.rows() - 1);
            built = new PanelLayout(screen, side, rows, windowWidth, windowHeight, reserved);
        }
        return built;
    }

    /** 面板所需宽度。 */
    public static int panelWidth(PanelMetrics metrics) {
        return metrics.padding() * 2 + metrics.scrollbarWidth() + metrics.gap() + metrics.gridWidth();
    }

    /** 面板所需高度（按最大可见行数）。 */
    public static int panelHeight(PanelMetrics metrics) {
        int searchBlock = metrics.searchHeight() > 0 ? metrics.searchHeight() + HEADER_GAP : 0;
        return metrics.padding() * 2 + CATEGORY_BUTTON_H + HEADER_GAP + searchBlock
                + metrics.gap() + metrics.gridHeight() + metrics.footerHeight();
    }

    /** 面板按指定侧别摆放时，未经窗口夹取的原始位置是否完整落在窗口内且不压原版占用区。 */
    public static boolean fitsOnSide(Rect screen, Side side, PanelMetrics metrics, int windowWidth,
                                     List<Rect> reserved) {
        int panelWidth = panelWidth(metrics);
        int rawX = side == Side.LEFT
                ? screen.x() - metrics.screenGap() - panelWidth
                : screen.right() + metrics.screenGap();
        if (rawX < WINDOW_MARGIN || rawX + panelWidth > windowWidth - WINDOW_MARGIN) return false;
        return !overlapsAny(new Rect(rawX, screen.y(), panelWidth, panelHeight(metrics)), reserved);
    }

    private static boolean overlapsAny(Rect rect, List<Rect> others) {
        if (others == null) return false;
        for (Rect other : others) {
            if (rect.intersects(other)) return true;
        }
        return false;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    public Rect panel() { return panel; }
    public Rect categoryButton() { return categoryButton; }
    public Rect searchBar() { return searchBar; }
    public Rect scrollbar() { return scrollbar; }
    public Rect grid() { return grid; }
    public Rect footer() { return footer; }
    public Rect cornerButton() { return cornerButton; }
    public PanelMetrics metrics() { return metrics; }
    public List<Rect> reserved() { return reserved; }

    /** 某个格子（行、列）的矩形；正常范围直接读构造时算好的表，零分配。 */
    public Rect cellRect(int row, int col) {
        if (row < 0 || row >= metrics.rows() || col < 0 || col >= metrics.columns()) {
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

    /** 命中检测：返回鼠标所在格子的扁平下标，不在网格内返回 {@code -1}。 */
    public int cellIndexAt(double mouseX, double mouseY, int scrollRow) {
        if (!grid.contains(mouseX, mouseY)) return -1;
        int step = metrics.cell() + metrics.gap();
        int col = (int) ((mouseX - grid.x()) / step);
        int row = (int) ((mouseY - grid.y()) / step);
        if (col < 0 || col >= metrics.columns() || row < 0 || row >= metrics.rows()) return -1;
        double dx = mouseX - grid.x() - col * step;
        double dy = mouseY - grid.y() - row * step;
        if (dx >= metrics.cell() || dy >= metrics.cell()) return -1;
        return (scrollRow + row) * metrics.columns() + col;
    }

    public boolean isInsidePanel(double mouseX, double mouseY) {
        return panel.contains(mouseX, mouseY);
    }

    /**
     * 滚动条滑块矩形；不需要滚动时返回 {@code null}。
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

    public boolean fitsHorizontally(int windowWidth) {
        return panel.x() >= 0 && panel.right() <= windowWidth;
    }

    public boolean fitsVertically(int windowHeight) {
        return panel.y() >= 0 && panel.bottom() <= windowHeight;
    }

    /** 面板是否与原版占用区重叠。 */
    public boolean overlapsReserved() {
        return overlapsAny(panel, reserved) || overlapsAny(cornerButton, reserved);
    }

    /** 角落按钮是否完整落在窗口内。 */
    public boolean cornerButtonFits(int windowWidth, int windowHeight) {
        return cornerButton.x() >= 0 && cornerButton.right() <= windowWidth
                && cornerButton.y() >= 0 && cornerButton.bottom() <= windowHeight;
    }

    /** 由鼠标在滚动条轨道上的 y 反推目标滚动行，保证滑块中心跟随光标。 */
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
