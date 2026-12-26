package bundlestash.gui;

import bundlestash.BetterBundleMod;
import bundlestash.core.Rect;
import bundlestash.mixin.accessor.AbstractContainerScreenAccess;
import bundlestash.platform.McAccess;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;

/**
 * 容器界面输入事件的统一处理入口。
 * <p>
 * 之所以抽出来：合成书类界面会覆盖 {@code mouseClicked}/{@code mouseDragged}，
 * 父类里的注入对它们不生效，必须由各自的 mixin 转发；共用同一份实现才能保证行为一致。
 * 与 Minecraft 版本相关的差异全部封装在 {@link McAccess} 中，本类保持零条件分支。
 */
public final class BundleInput {

    private static int lastDraggedSlot = -1;

    private BundleInput() {
    }

    public static boolean onMouseClicked(AbstractContainerScreenAccess access, MouseButtonEvent event,
                                        boolean doubleClick) {
        BundlePanelController controller = BetterBundleMod.instance().controller();

        // 弹窗是模态的：空格批量收纳不能绕过它，交给 controller 统一处理
        if (!controller.isModal() && McAccess.isSpaceDown()) {
            Slot slot = McAccess.hoveredMenuSlot(access);
            if (slot != null && slot.hasItem() && controller.handleBulkInsert(slot)) {
                lastDraggedSlot = slot.index;
                return true;
            }
        }

        return controller.mouseClicked(event, screenRect(access), doubleClick);
    }

    public static boolean onMouseDragged(AbstractContainerScreenAccess access, MouseButtonEvent event) {
        BundlePanelController controller = BetterBundleMod.instance().controller();
        // 弹窗打开时按模态吞掉，和 mouseClicked / mouseReleased 保持一致
        if (controller.isModal()) return true;
        // 拖滚动条优先于空格批量收纳，且不受空格是否按下影响
        if (controller.mouseDragged(event.x(), event.y())) return true;
        if (!McAccess.isSpaceDown()) return false;

        Slot slot = McAccess.hoveredMenuSlot(access);
        if (slot == null || !slot.hasItem() || slot.index == lastDraggedSlot) return false;

        lastDraggedSlot = slot.index;
        return controller.handleBulkInsert(slot);
    }

    public static boolean onMouseReleased(MouseButtonEvent event) {
        lastDraggedSlot = -1;
        return BetterBundleMod.instance().controller().mouseReleased(event);
    }

    public static boolean onMouseScrolled(double mouseX, double mouseY, double scrollY) {
        return BetterBundleMod.instance().controller().mouseScrolled(mouseX, mouseY, scrollY);
    }

    /** 界面绘制区域的屏幕坐标，是面板布局的锚点。 */
    public static Rect screenRect(AbstractContainerScreenAccess access) {
        return new Rect(access.bundlestash$leftPos(), access.bundlestash$topPos(),
                access.bundlestash$imageWidth(), access.bundlestash$imageHeight());
    }
}
