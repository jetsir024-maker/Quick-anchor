package dev.cpvp.quickanchor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Priority above the default so this wins over Quick Place's 2 tick delay.
@Mixin(value = Minecraft.class, priority = 1100)
public class DelayMixin {
    @Shadow private int rightClickDelay;
    @Shadow public LocalPlayer player;

    // While use is held with an anchor or glowstone, repeat every tick (vanilla is 4).
    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void quickanchor$shortDelay(CallbackInfo ci) {
        if (player == null) return;
        ItemStack main = player.getMainHandItem();
        if (main.is(Items.RESPAWN_ANCHOR) || main.is(Items.GLOWSTONE)) {
            rightClickDelay = 1;
        }
    }
}
