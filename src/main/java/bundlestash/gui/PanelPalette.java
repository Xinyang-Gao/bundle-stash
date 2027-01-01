package bundlestash.gui;

/**
 * 侧栏用到的颜色，全部取自原版 {@code container/inventory.png} 的像素，
 * 集中一处避免各绘制类各写一份魔数。
 */
public final class PanelPalette {

    /** 原版容器面板底色 {@code #C6C6C6}。 */
    public static final int PANEL_BG = 0xFFC6C6C6;
    /** 面板/弹窗外描边。 */
    public static final int BORDER = 0xFF000000;
    /** 原版容器左上高光斜面。 */
    public static final int BEVEL_LIGHT = 0xFFFFFFFF;
    /** 原版容器右下阴影斜面。 */
    public static final int BEVEL_DARK = 0xFF555555;
    /** 浅色面板上用深色文字（和原版容器标题一致）。 */
    public static final int TEXT = 0xFF404040;
    /** 原版按钮上的白色文字（分类按钮与分类菜单项）。 */
    public static final int TEXT_LIGHT = 0xFFFFFFFF;
    /** 次要文字（占位提示等）。 */
    public static final int TEXT_DIM = 0xFF808080;
    /** 悬停条目时高亮其来源收纳袋的描边色（复用原版金色高亮）。 */
    public static final int SOURCE_HIGHLIGHT = 0xFFFFC864;

    private PanelPalette() {
    }
}
