package com.bugedeyanzi.shoulderfix;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Compatibility patch between Shoulder Surfing Reloaded and Reach Fix.
 *
 * <p>Problem: Reach Fix replaces EntityRenderer#getMouseOver wholesale (ASM
 * inserts "call hook + unconditional return"), which kills Shoulder Surfing's
 * own crosshair adjustment injected into that method. Reach Fix then casts its
 * ray from the player's eye while the crosshair follows the shoulder camera.
 *
 * <p>Fix: hook Reach Fix's own {@code EntityRendererHook#pointedObject} and,
 * only while shoulder surfing is active, rebuild the trace from the
 * shoulder-surfing origin (eye + perpendicular head offset) to Shoulder
 * Surfing's own trace end. Everything else falls through untouched.
 *
 * <p>Client-only. The mixin is listed under {@code client} in the mixin config,
 * so a dedicated server never tries to load it.
 *
 * <p>{@code dependencies} stops FML from loading this mod when either target is
 * absent or not the exact version this patch was written against (ReachFix
 * 1.1.3, ShoulderSurfing 2.9.6), with a "missing mod" error naming the
 * culprit - instead of letting the first render tick die on a
 * NoClassDefFoundError or a mixin target that silently stopped matching.
 *
 * <p>Scope: supported on Outlands (2026-11-11 and later) and on Cleanroom
 * 0.3.0 - 0.6.13. On Cleanroom 0.7.0 and later
 * {@link ShoulderFixMixinPlugin} refuses to apply any mixin, so the mod loads
 * but does nothing.
 */
@Mod(
    modid = ShoulderFix.MOD_ID,
    name = "ShoulderSurfing ReachFix Compat",
    version = ShoulderFix.VERSION,
    clientSideOnly = true,
    dependencies = "required-after:reachfix@[1.1.3];required-after:shouldersurfing@[2.9.6]"
)
public class ShoulderFix {

    public static final String MOD_ID = "shoulderfix";
    public static final String VERSION = "@{MOD_VERSION}";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Loader.isModLoaded reads FML's already-resolved mod list and does not
        // touch class loading. The previous implementation used Class.forName on
        // the two target classes; at PreInit that forces those classes through
        // the coremod transformer chain, and any Throwable thrown there was
        // swallowed by a bare catch and misreported as "dependency missing".
        boolean reachFix = Loader.isModLoaded("reachfix");
        boolean shoulderSurfing = Loader.isModLoaded("shouldersurfing");

        if (reachFix && shoulderSurfing) {
            LOGGER.info("ShoulderFix loaded - Reach Fix and Shoulder Surfing both present");
            if (!ShoulderFixMixinPlugin.wasPluginLoaded()) {
                LOGGER.warn("ShoulderFix: the mixin plugin was never loaded -- the mixin config "
                    + "was not read, no mixins were applied. Check the loader's MIXIN log lines.");
            } else if (!ShoulderFixMixinPlugin.isSupported()) {
                LOGGER.warn("ShoulderFix: this build does not support Cleanroom 0.7.0+ -- "
                    + "no mixins were applied, the mod is inert. "
                    + "Supported: Outlands 2026-11-11+ / Cleanroom 0.3.0 - 0.6.13");
            }
        } else {
            LOGGER.error("ShoulderFix: missing dependency -- ReachFix={}, ShoulderSurfing={}. "
                + "This patch does nothing without both.", reachFix, shoulderSurfing);
        }
    }
}
