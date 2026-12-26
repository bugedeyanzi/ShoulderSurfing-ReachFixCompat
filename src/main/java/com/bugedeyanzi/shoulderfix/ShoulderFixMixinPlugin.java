package com.bugedeyanzi.shoulderfix;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Refuses to apply this mod's mixins on loaders this build does not support.
 *
 * <p>Supported: Outlands (2026-11-11 and later) and Cleanroom 0.3.0 - 0.6.13.
 * Cleanroom 0.7.0 rewrote both the mixin loading path and the rendering stack,
 * so the injection this mod performs no longer lands; from the same release the
 * {@code module/cleanroom/} sources moved to a source-available licence. Rather
 * than failing loudly at runtime, the mixins are simply not applied there.
 *
 * <p>Detection is two probes, in this order:
 * <ol>
 *   <li>{@code net.minecraftforge.common.LoaderVersion} with {@code MOD_ID == "outlands"}.
 *       Only Outlands ships that class; it is generated from a template at build time.</li>
 *   <li>{@code com.cleanroommc.client.input.mouse.MouseTurnEvent}. Added in Cleanroom 0.7.0,
 *       absent from 0.6.13 and from Outlands.</li>
 * </ol>
 *
 * <p>Logging goes through {@code System.out} on purpose: this plugin runs before
 * the game's logging system is configured, so Log4j is not safe to touch here.
 */
public final class ShoulderFixMixinPlugin implements IMixinConfigPlugin {

    /**
     * Tri-state: null = this plugin was never instantiated (the mixin config was
     * never read), TRUE = supported, FALSE = an unsupported loader, all mixins
     * are skipped. Use {@link #wasPluginLoaded()} to tell null from TRUE.
     */
    private static Boolean supported = null;

    /** Dev escape hatch: run the dev client on a loader this build otherwise refuses. */
    private static boolean isDevOverride() {
        return Boolean.getBoolean("shoulderfix.dev.assumeSupported");
    }

    @Override
    public void onLoad(String mixinPackage) {
        supported = isDevOverride() || !isCleanroom07OrNewer();
        if (!supported) {
            System.out.println("[ShoulderFix] ========================================================");
            System.out.println("[ShoulderFix] Cleanroom 0.7.0+ detected.");
            System.out.println("[ShoulderFix] Supported: Outlands 2026-11-11+ / Cleanroom 0.3.0 - 0.6.13");
            System.out.println("[ShoulderFix] Mixins will NOT be applied. The game continues normally.");
            System.out.println("[ShoulderFix] ========================================================");
        }
    }

    /** @return true when the patch is allowed to inject on this loader. */
    public static boolean isSupported() {
        return supported == null || supported;
    }

    /** @return true when Mixin actually instantiated this plugin (onLoad ran). */
    public static boolean wasPluginLoaded() {
        return supported != null;
    }

    private static boolean isCleanroom07OrNewer() {
        if (isOutlands()) {
            return false;
        }
        try {
            Class.forName("com.cleanroommc.client.input.mouse.MouseTurnEvent");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isOutlands() {
        try {
            Class<?> loaderVersion = Class.forName("net.minecraftforge.common.LoaderVersion");
            Object modId = loaderVersion.getField("MOD_ID").get(null);
            return "outlands".equals(modId);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (supported != null && !supported) {
            return false;
        }
        // The STG compat mixin targets a class of SwingThroughGrass. Without
        // that mod the target does not exist, so skip the mixin entirely.
        if (mixinClassName.endsWith(".StgLeftClickMixin")) {
            return isStgPresent();
        }
        return true;
    }

    private static Boolean stgPresent;

    private static boolean isStgPresent() {
        if (stgPresent == null) {
            try {
                Class.forName("com.exidex.stg.LeftClickEventHandler", false,
                        ShoulderFixMixinPlugin.class.getClassLoader());
                stgPresent = Boolean.TRUE;
            } catch (Throwable ignored) {
                stgPresent = Boolean.FALSE;
            }
        }
        return stgPresent;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        // No cross-config target sharing.
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass,
                         String mixinClassName, IMixinInfo mixinInfo) {
        // Nothing to do before application.
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
                          String mixinClassName, IMixinInfo mixinInfo) {
        // Nothing to do after application.
    }
}
