package com.bugedeyanzi.shoulderfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.bugedeyanzi.shoulderfix.ShoulderFixCore;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * SwingThroughGrass (stg) compatibility, part 2 (review G-01).
 *
 * <p>STG listens to {@code PlayerInteractEvent.LeftClickBlock} and, on both
 * sides, re-traces 4.5 blocks from the player's eye and attacks the first
 * EntityLivingBase it finds. In shoulder view that eye ray is parallel to but
 * offset from the crosshair ray, so STG's own trace can hit a mob the crosshair
 * is not on (e.g. when the mod's pick fell back to the grass block). While the
 * shoulder view is active the target is decided by {@code ShoulderFixCore.pick}
 * alone, so STG's handler is skipped.
 *
 * <p>Gated in {@code ShoulderFixMixinPlugin.shouldApplyMixin}: only applied when
 * the SwingThroughGrass class is present.
 */
@Mixin(targets = "com.exidex.stg.LeftClickEventHandler", remap = false)
public class StgLeftClickMixin {

    @Inject(method = "onLeftClick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shoulderfix$skipInShoulderView(PlayerInteractEvent.LeftClickBlock event, CallbackInfo ci) {
        if (ShoulderFixCore.shouldSuppressStg()) {
            ci.cancel();
        }
    }
}
