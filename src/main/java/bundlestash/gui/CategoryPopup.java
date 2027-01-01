package bundlestash.gui;

import bundlestash.core.ItemCategory;
import bundlestash.core.PanelLayout;
import bundlestash.core.Rect;

import java.util.List;

/**
 * 面板顶部分类按钮的下拉菜单：把原先悬在容器界面上方的 8 个按钮合并成一个入口，
 * 既保留直接选择任意分类的能力，又不会遮挡原版标签栏或配方书。
 *
 * @param <S> 物品类型
 */
public final class CategoryPopup<S> {

    private static final int ROW_H = 20;
    private static final int PAD = 2;
    private static final int MIN_WIDTH = 108;

    private boolean open;
    private Rect bounds = new Rect(0, 0, MIN_WIDTH, 0);
    private final List<Rect> rows = new java.util.ArrayList<>();
    private Rect lastAnchor = new Rect(0, 0, 0, 0);
    private int lastWindowWidth = -1;
    private int lastWindowHeight = -1;

    public boolean isOpen() {
        return open;
    }

    public void open() {
        this.open = true;
    }

    public void close() {
        this.open = false;
    }

    public Rect bounds() {
        return bounds;
    }

    /** 相对分类按钮摆放并夹到窗口内；只有锚点或窗口尺寸变化时才重算。 */
    public void layout(Rect anchor, int windowWidth, int windowHeight, int rowCount) {
        if (anchor.equals(lastAnchor) && windowWidth == lastWindowWidth
                && windowHeight == lastWindowHeight && rows.size() == rowCount) return;
        lastAnchor = anchor;
        lastWindowWidth = windowWidth;
        lastWindowHeight = windowHeight;

        int width = Math.max(MIN_WIDTH, anchor.width());
        int height = rowCount * ROW_H + PAD * 2;
        int x = clamp(anchor.x(), PanelLayout.WINDOW_MARGIN,
                Math.max(PanelLayout.WINDOW_MARGIN, windowWidth - width - PanelLayout.WINDOW_MARGIN));
        int below = anchor.bottom() + 2;
        int y = below + height <= windowHeight - PanelLayout.WINDOW_MARGIN
                ? below
                : Math.max(PanelLayout.WINDOW_MARGIN, anchor.y() - height - 2);
        y = clamp(y, PanelLayout.WINDOW_MARGIN,
                Math.max(PanelLayout.WINDOW_MARGIN, windowHeight - height - PanelLayout.WINDOW_MARGIN));
        this.bounds = new Rect(x, y, width, height);

        rows.clear();
        for (int i = 0; i < rowCount; i++) {
            rows.add(new Rect(x + PAD, y + PAD + i * ROW_H, width - PAD * 2, ROW_H));
        }
    }

    public void render(PanelGraphics<S> graphics, List<ItemCategory> categories,
                       ItemCategory selected, double mouseX, double mouseY) {
        graphics.containerBackground(bounds);
        for (int i = 0; i < rows.size() && i < categories.size(); i++) {
            Rect row = rows.get(i);
            ItemCategory category = categories.get(i);
            boolean active = category == selected || row.contains(mouseX, mouseY);
            graphics.buttonBackground(row, active);
            graphics.drawItem(graphics.iconOf(category.iconItemId()), row.x() + 2, row.y() + 2);
            graphics.drawText(graphics.translate(category.translationKey()),
                    row.x() + 22, row.y() + (ROW_H - 8) / 2, PanelPalette.TEXT_LIGHT, true);
        }
    }

    /** @return 点中的分类下标；未点中任何行返回 {@code -1} */
    public int handleClick(double mouseX, double mouseY) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).contains(mouseX, mouseY)) return i;
        }
        return -1;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }
}
