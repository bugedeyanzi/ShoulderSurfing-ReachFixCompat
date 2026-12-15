package com.bugedeyanzi.shoulderfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import meldexun.reachfix.hook.client.EntityRendererHook;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import com.bugedeyanzi.shoulderfix.ShoulderFixCore;

/**
 * Target: meldexun.reachfix.hook.client.EntityRendererHook#pointedObject
 * Descriptor: (Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/player/EntityPlayer;
 *              Lnet/minecraft/util/EnumHand;Lnet/minecraft/world/World;F)
 *              Lnet/minecraft/util/math/RayTraceResult;
 *
 * remap = false  : Reach Fix is a third-party mod class, not in the MC mappings.
 * require = 0    : if a future Reach Fix changes the method, skip instead of crashing.
 *
 * The target is static, so this handler MUST be static as well.
 */
@Mixin(value = EntityRendererHook.class, remap = false)
public abstract class EntityRendererHookMixin {

    @Inject(method = "pointedObject", at = @At("HEAD"), cancellable = true, require = 0)
    private static void shoulderfix$pointedObject(Entity viewEntity, EntityPlayer player, EnumHand hand,
                                                  World world, float partialTicks,
                                                  CallbackInfoReturnable<RayTraceResult> cir) {
        RayTraceResult overridden = ShoulderFixCore.recompute(viewEntity, player, hand, world, partialTicks);
        if (overridden != null) {
            cir.setReturnValue(overridden);
        }
    }
}
