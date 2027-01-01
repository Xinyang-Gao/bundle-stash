package bundlestash.mixin;

import bundlestash.BetterBundleMod;
import bundlestash.gui.BundleInput;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 滚轮事件统一在 {@code MouseHandler.onScroll} 转发给当前 {@link Screen}：
 * <ul>
 *   <li>26.1–26.3：{@code AbstractContainerScreen} 自己覆盖了 {@code mouseScrolled}；</li>
 *   <li>26.4 起：该覆盖被移除，改为继承 {@code ContainerEventHandler} 的接口默认方法。</li>
 * </ul>
 * 因此把注入点放在调用方，而不是目标类上，既能跨版本统一，也绕开接口默认方法不能直接
 * {@code @Inject} 的限制；未消费时原样调用 vanilla，保持原有行为。
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Redirect(method = "onScroll",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
    private boolean betterBundle$onScreenScrolled(Screen screen, double mouseX, double mouseY,
                                                  double scrollX, double scrollY) {
        if (screen instanceof AbstractContainerScreen
                && BetterBundleMod.callGuarded("mouse-scrolled",
                        () -> BundleInput.onMouseScrolled(mouseX, mouseY, scrollY))) {
            return true;
        }
        return screen.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
