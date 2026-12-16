package dev.sukhdeep.allinone.mixin;

import dev.sukhdeep.allinone.Config;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Crystal optimizer: remove an end crystal on the client the moment you hit it, instead of waiting for the server.
 * Anchor optimizer: remove a charged respawn anchor on the client the moment your click explodes it.
 */
@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void sukh$crystal(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (!Config.CRYSTAL_OPTIMIZER) return;
        if (!(target instanceof EndCrystalEntity crystal) || !crystal.isAlive()) return;
        if (player.hasStatusEffect(StatusEffects.WEAKNESS)) return; // hit might not kill it
        crystal.discard();
    }

    @Inject(method = "interactBlock", at = @At("RETURN"))
    private void sukh$anchor(ClientPlayerEntity player, Hand hand, BlockHitResult hit,
                             CallbackInfoReturnable<ActionResult> cir) {
        if (!Config.ANCHOR_OPTIMIZER) return;
        if (!cir.getReturnValue().isAccepted()) return;
        ClientWorld world = this.client.world;
        if (world == null) return;

        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(Blocks.RESPAWN_ANCHOR)) return;
        if (world.getRegistryKey() == World.NETHER) return; // anchors work in the Nether, no explosion

        int charges = state.get(RespawnAnchorBlock.CHARGES);
        if (charges <= 0) return;

        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(Items.GLOWSTONE) && charges < 4) return; // that click only charges it

        world.removeBlock(pos, false);
    }
}
