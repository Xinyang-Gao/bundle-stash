package bundlestash.mixin.accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
// 26.4 起槽位是普通控件：原版改用 getHoveredSlot() 返回 SlotWidget，不再有 hoveredSlot 字段
//? if >=26.4 {
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.gen.Invoker;
//?} else {
/*import net.minecraft.world.inventory.Slot;
*///?}

/**
 * 读取容器界面中受保护的字段。相比 access widener，accessor 不依赖构建期的访问加宽，
 * 也不需要在 {@code fabric.mod.json} 里声明额外文件。
 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccess {

    @Accessor("leftPos")
    int bundlestash$leftPos();

    @Accessor("topPos")
    int bundlestash$topPos();

    @Accessor("imageWidth")
    int bundlestash$imageWidth();

    @Accessor("imageHeight")
    int bundlestash$imageHeight();

    // 26.4：getHoveredSlot() 返回 SlotWidget（可能为 null），用 .slot() 取回容器槽位
    //? if >=26.4 {
    @Invoker("getHoveredSlot")
    SlotWidget bundlestash$hoveredSlot();
    //?} else {
    /*@Accessor("hoveredSlot")
    Slot bundlestash$hoveredSlot();
    *///?}

    @Accessor("menu")
    AbstractContainerMenu bundlestash$menu();
}
