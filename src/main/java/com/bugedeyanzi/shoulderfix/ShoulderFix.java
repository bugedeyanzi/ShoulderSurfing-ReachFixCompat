package com.bugedeyanzi.shoulderfix;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Compatibility patch between Shoulder Surfing Reloaded and Reach Fix.
 *
 * Problem: Reach Fix replaces EntityRenderer#getMouseOver wholesale (ASM inserts
 * "call hook + unconditional return"), which kills Shoulder Surfing's own
 * crosshair adjustment injected into that method. Reach Fix then casts its ray
 * from the player's eye while the crosshair follows the shoulder camera.
 *
 * Fix: hook Reach Fix's own {@code EntityRendererHook#pointedObject} and, only
 * while shoulder surfing is active, rebuild the trace from the shoulder-
 * surfacing origin (eye + longitudinal head offset) to Shoulder Surfing's own
 * trace end. Everything else falls through to the original implementation.
 */
@Mod(
    modid = ShoulderFix.MOD_ID,
    name = "ShoulderSurfing ReachFix Compat",
    version = ShoulderFix.VERSION,
    clientSideOnly = true,
    acceptableRemoteVersions = "*"
)
public class ShoulderFix {

    public static final String MOD_ID = "shoulderfix";
    public static final String VERSION = "@{MOD_VERSION}";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("ShoulderSurfing x ReachFix compatibility patch loaded");
    }
}
