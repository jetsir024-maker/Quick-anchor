package dev.cpvp.quickanchor;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class AnchorMixin {
    @Unique private boolean quickanchor$willExplode;

    // Decide before the use, while the hands and block are still unchanged.
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void quickanchor$check(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                   CallbackInfoReturnable<InteractionResult> cir) {
        quickanchor$willExplode = false;
        Level level = player.level();
        if (player.isSpectator() || level.dimension() == Level.NETHER) return;

        BlockState state = level.getBlockState(hit.getBlockPos());
        if (!state.is(Blocks.RESPAWN_ANCHOR)) return;
        int charge = state.getValue(RespawnAnchorBlock.CHARGE);
        if (charge == 0) return;

        // Sneaking with an item uses the item, not the anchor.
        if (player.isSecondaryUseActive()
                && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())) return;

        // Glowstone in either hand adds a charge instead of detonating.
        if (charge < 4 && (player.getItemInHand(hand).is(Items.GLOWSTONE)
                || player.getOffhandItem().is(Items.GLOWSTONE))) return;

        quickanchor$willExplode = true;
    }

    // RETURN: the use packet has been sent. If the server refuses it, it resends the block.
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void quickanchor$clear(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                   CallbackInfoReturnable<InteractionResult> cir) {
        if (!quickanchor$willExplode || !cir.getReturnValue().consumesAction()) return;
        quickanchor$willExplode = false;
        BlockPos pos = hit.getBlockPos();
        player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
    }
}
