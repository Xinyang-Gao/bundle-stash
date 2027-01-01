package bundlestash.gui;

import bundlestash.core.Rect;

/**
 * 侧栏绘制所需的全部基本操作。由平台层针对具体版本实现，
 * 这样侧栏的绘制流程本身不依赖任何 Minecraft 类。
 * <p>
 * 样式统一走原版精灵（sprite）：面板边框、槽位、滚动条、输入框全部用 vanilla 自己的贴图，
 * 因此视觉风格与游戏本体一致，也不会因为资源包更换贴图而显得突兀。
 *
 * @param <S> 物品类型
 */
public interface PanelGraphics<S> {

    /** 按九宫格规则绘制原版精灵（自动拉伸/切片）。 */
    void sprite(String spriteId, Rect rect);

    void fill(Rect rect, int argb);

    void drawItem(S stack, int x, int y);

    /** 带数量角标的物品绘制。 */
    void drawItemWithCount(S stack, int x, int y);

    void drawText(String text, int x, int y, int argb, boolean shadow);

    void centeredText(String text, int centerX, int y, int argb);

    void showTooltip(S stack, int mouseX, int mouseY);

    /** 用原版样式显示一段文本提示（用于分类名等）。 */
    void showTextTooltip(String text, int mouseX, int mouseY);

    /** 把 id（如 {@code minecraft:diamond}）解析成可用于绘制的物品。 */
    S iconOf(String itemId);

    /** 取多语言文本。 */
    String translate(String key);

    /**
     * 原版容器式底板：{@code #C6C6C6} 底 + 1px 黑描边 + 2px 左上高光/右下阴影斜面，
     * 与 {@code container/inventory.png} 的像素一致；面板与弹窗共用。
     */
    default void containerBackground(Rect rect) {
        if (rect.width() <= 2 || rect.height() <= 2) {
            fill(rect, PanelPalette.PANEL_BG);
            return;
        }
        fill(rect, PanelPalette.PANEL_BG);
        fill(new Rect(rect.x() + 1, rect.y() + 1, rect.width() - 2, 2), PanelPalette.BEVEL_LIGHT);
        fill(new Rect(rect.x() + 1, rect.y() + 1, 2, rect.height() - 2), PanelPalette.BEVEL_LIGHT);
        fill(new Rect(rect.x() + 1, rect.bottom() - 3, rect.width() - 2, 2), PanelPalette.BEVEL_DARK);
        fill(new Rect(rect.right() - 3, rect.y() + 1, 2, rect.height() - 2), PanelPalette.BEVEL_DARK);
        fill(new Rect(rect.x(), rect.y(), rect.width(), 1), PanelPalette.BORDER);
        fill(new Rect(rect.x(), rect.bottom() - 1, rect.width(), 1), PanelPalette.BORDER);
        fill(new Rect(rect.x(), rect.y(), 1, rect.height()), PanelPalette.BORDER);
        fill(new Rect(rect.right() - 1, rect.y(), 1, rect.height()), PanelPalette.BORDER);
    }

    /**
     * 原版按钮底：{@code widget/button} 自带九宫格（mcmeta border=3），
     * 拉到任意尺寸都是干净的圆角，不会像无九宫格贴图那样被拉糊。
     *
     * @param hovered 悬停/选中时改用高亮版
     */
    default void buttonBackground(Rect rect, boolean hovered) {
        sprite(hovered ? "minecraft:widget/button_highlighted" : "minecraft:widget/button", rect);
    }

    /**
     * 关闭按钮底：{@code widget/cross_button} 是 14×14 的原生贴图（没有九宫格定义），
     * 必须按原尺寸绘制，缩放会把它拉糊。
     */
    default void closeButtonBackground(Rect rect, boolean hovered) {
        sprite(hovered ? "minecraft:widget/cross_button_highlighted" : "minecraft:widget/cross_button", rect);
    }
}
