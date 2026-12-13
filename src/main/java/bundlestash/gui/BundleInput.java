package bundlestash.gui;

import bundlestash.BetterBundleMod;
import bundlestash.core.Rect;
import bundlestash.mixin.accessor.AbstractContainerScreenAccess;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
//? if >=26.4 {
import net.minecraft.client.gui.components.inventory.SlotWidget;
//?} else {
/*// 26.3 及以下没有 SlotWidget，悬停槽位由 accessor 直接返回 Slot
*///?}
//? if >=26.3 {
// 26.3 起 isKeyDown 不再需要窗口参数
//?} else {
/*import net.minecraft.client.Minecraft;
*///?}

/**
 * 容器界面输入事件的统一处理入口。
 * <p>
 * 之所以抽出来：合成书类界面会覆盖 {@code mouseClicked}/{@code mouseDragged}，
 * 父类里的注入对它们不生效，必须由各自的 mixin 转发；共用同一份实现才能保证行为一致。
 */
public final class BundleInput {

    private static int lastDraggedSlot = -1;

    private BundleInput() {
    }

    public static boolean onMouseClicked(AbstractContainerScreenAccess access, MouseButtonEvent event,
                                        boolean doubleClick) {
        BundlePanelController controller = BetterBundleMod.instance().controller();

        // 弹窗是模态的：空格批量收纳不能绕过它，交给 controller 统一处理
        //? if >=26.3 {
        if (!controller.isModal() && InputConstants.isKeyDown(InputConstants.KEY_SPACE)) {
        //?} else {
        /*if (!controller.isModal() && InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_SPACE)) {
        *///?}
            // 26.4 起界面里悬停的是 SlotWidget，交互层要的仍是它背后的容器 Slot
            //? if >=26.4 {
            SlotWidget hovered = access.bundlestash$hoveredSlot();
            Slot slot = hovered == null ? null : hovered.slot();
            //?} else {
            /*Slot slot = access.bundlestash$hoveredSlot();
            *///?}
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
        //? if >=26.3 {
        if (!InputConstants.isKeyDown(InputConstants.KEY_SPACE)) return false;
        //?} else {
        /*if (!InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_SPACE)) return false;
        *///?}
        //? if >=26.4 {
        SlotWidget hovered = access.bundlestash$hoveredSlot();
        Slot slot = hovered == null ? null : hovered.slot();
        //?} else {
        /*Slot slot = access.bundlestash$hoveredSlot();
        *///?}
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
