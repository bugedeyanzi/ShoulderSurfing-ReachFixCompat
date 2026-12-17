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
 * <p>This mixin is registered under {@code client} in
 * {@code mixins.shoulderfix.json}, not under {@code mixins}. The target class
 * lives in Reach Fix's {@code hook.client} package and links against
 * {@code net.minecraft.client.renderer.EntityRenderer}, which does not exist on
 * a dedicated server. Reach Fix is a both-sides mod (it ships
 * {@code NetHandlerPlayServerHook} and {@code PlayerInteractionManagerHook}),
 * so a server does load it -- and would then fail on this mixin if it sat in the
 * shared list. {@code @Mod(clientSideOnly = true)} cannot prevent that, because
 * the mixin config is read from {@code MANIFEST.MF}'s {@code MixinConfigs} long
 * before FML processes the annotation.
 *
 * <p>{@code remap = false}: Reach Fix is a third-party mod class, not part of
 * the Minecraft mappings.
 *
 * <p>{@code require = 0}: if a future Reach Fix renames or reshapes the method,
 * skip the injection instead of crashing. The cost is that a failed injection
 * is silent. Three cases, told apart by latest.log:
 * <ul>
 *   <li>{@code ShoulderFix active - ...} logged: injection applied and ran.</li>
 *   <li>{@code ShoulderFix: ... error ...} logged: applied, then threw. The
 *       stack trace names the culprit.</li>
 *   <li>neither line: the injection never ran (target not found / mod absent).</li>
 * </ul>
 *
 * <p>The target is static, so this handler MUST be static as well.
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
