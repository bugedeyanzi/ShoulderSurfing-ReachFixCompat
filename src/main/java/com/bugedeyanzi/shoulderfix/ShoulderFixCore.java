package com.bugedeyanzi.shoulderfix;

import javax.annotation.Nullable;

import meldexun.reachfix.util.ReachFixUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraftforge.fml.common.Loader;

import com.teamderpy.shouldersurfing.client.ShoulderHelper;
import com.teamderpy.shouldersurfing.client.ShoulderHelper.ShoulderLook;
import com.teamderpy.shouldersurfing.client.ShoulderInstance;
import com.teamderpy.shouldersurfing.config.Config;

/**
 * Rebuilds Reach Fix's trace from the shoulder-surfing origin.
 *
 * <p>Reach Fix casts from {@code viewEntity.getPositionEyes()} (player eye) and
 * ends at {@code start + look * maxReach}. Shoulder Surfing's crosshair follows
 * the camera instead, and its own reference origin is {@code eye + headOffset}
 * (only the component of the camera offset perpendicular to the view direction
 * is kept). We reproduce that so the crosshair and the interactable block agree.
 *
 * <p>This mirrors {@code ShoulderHelper.traceEntities} exactly: same origin, same
 * endpoint, and the reach budget passed as a squared distance.
 *
 * <p>Distance is NOT decremented by the offset here: Shoulder Surfing's
 * {@code shoulderSurfingLook} already folds the head offset into the trace
 * length (its {@code limitPlayerReach} handling). Subtracting again would
 * shorten the reach twice.
 *
 * <p>Failure policy: a patch must never be the reason the game crashes.
 * {@link #recompute} wraps the whole body in a try/catch and returns
 * {@code null} on any Throwable, which makes Reach Fix run its own unmodified
 * logic for that tick. The first failure is logged once at ERROR level.
 */
public final class ShoulderFixCore {

    /** Below this the camera is not offset, so we leave the original logic alone. */
    private static final double MIN_OFFSET = 0.05D;

    /** SwingThroughGrass's own reach (LeftClickEventHandler#onLeftClick: blockReachDistance = 4.5F). */
    private static final double STG_REACH = 4.5D;

    /**
     * One-shot flag. Reaching this code at all proves the mixin was applied --
     * with {@code require = 0} an injection failure is otherwise silent.
     */
    private static boolean activated = false;

    /** One-shot flag for the catch-all in {@link #recompute}. */
    private static boolean loggedRecomputeError = false;

    /** One-shot flag for the shoulderSurfingLook catch. */
    private static boolean loggedLookError = false;

    /**
     * @return the trace result to use, or {@code null} to let Reach Fix run unchanged.
     */
    @Nullable
    public static RayTraceResult recompute(Entity viewEntity, EntityPlayer player, EnumHand hand,
                                           World world, float partialTicks) {
        try {
            return doRecompute(viewEntity, player, hand, world, partialTicks);
        } catch (Throwable t) {
            if (!loggedRecomputeError) {
                loggedRecomputeError = true;
                ShoulderFix.LOGGER.error(
                    "ShoulderFix: unexpected error, the patch now falls back to vanilla Reach Fix behaviour", t);
            }
            return null;
        }
    }

    @Nullable
    private static RayTraceResult doRecompute(Entity viewEntity, EntityPlayer player, EnumHand hand,
                                              World world, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.player != player || mc.world != world) {
            return null;
        }

        ShoulderInstance instance = ShoulderInstance.getInstance();
        if (instance == null || !instance.doShoulderSurfing()) {
            return null;
        }

        // Shoulder Surfing only moves the interaction ray to the shoulder origin
        // while the crosshair is NOT dynamic (InjectionDelegation
        // #EntityRenderer_getMouseOver: doShoulderSurfing() && !isDynamic()).
        // With a dynamic crosshair (ADAPTIVE + bow/potion/rod, or the DYNAMIC
        // types) it draws the crosshair on the eye-ray hit point, so the
        // interaction ray must stay at the eye: leave Reach Fix's logic alone.
        if (Config.CLIENT == null || Config.CLIENT.getCrosshairType() == null
                || Config.CLIENT.getCrosshairType().isDynamic()) {
            return null;
        }

        Vec3d eye = viewEntity.getPositionEyes(partialTicks);
        double blockReach = ReachFixUtil.getBlockReach(player, hand);
        double entityReach = ReachFixUtil.getEntityReach(player, hand);
        double maxReach = Math.max(blockReach, entityReach);
        if (!(maxReach > 0.0D) || Double.isInfinite(maxReach)) {
            // NaN / Inf / <= 0: a broken reach attribute falls back to Reach Fix
            // instead of producing a degenerate MISS.
            return null;
        }

        ShoulderLook look;
        try {
            look = ShoulderHelper.shoulderSurfingLook(viewEntity, partialTicks, maxReach * maxReach);
        } catch (Throwable t) {
            // Logged once, not every tick: a broken Shoulder Surfing API must
            // leave a trace in latest.log instead of vanishing silently.
            if (!loggedLookError) {
                loggedLookError = true;
                ShoulderFix.LOGGER.error(
                    "ShoulderFix: shoulderSurfingLook failed, falling back to vanilla Reach Fix behaviour", t);
            }
            return null;
        }
        if (look == null) {
            return null;
        }

        // Read the fields BEFORE adding: eye.add(null) would throw an NPE, so a
        // null check placed after the add can never be reached.
        Vec3d headOffset = look.headOffset();
        Vec3d end = look.traceEndPos();
        if (headOffset == null || end == null) {
            return null;
        }

        // Logged before the MIN_OFFSET bail-out: reaching here already proves the
        // mixin applied, and with a near-zero shoulder offset that bail-out can
        // short-circuit every tick, which would otherwise hide the marker line.
        if (!activated) {
            activated = true;
            ShoulderFix.LOGGER.info(
                "ShoulderFix active - Reach Fix pointedObject intercepted (blockReach={}, entityReach={})",
                blockReach, entityReach);
        }

        Vec3d start = eye.add(headOffset);
        if (start.distanceTo(eye) < MIN_OFFSET) {
            return null;
        }

        RayTraceResult pointedBlock = world.rayTraceBlocks(start, end, false, false, false);
        RayTraceResult pointedEntity = EntityRayTrace.trace(
                viewEntity, world, eye, start, end, partialTicks);

        return pick(world, eye, pointedBlock, pointedEntity, blockReach, entityReach, end);
    }

    /**
     * Same precedence rules as Reach Fix's {@code pointedObject}: nearer hit wins,
     * each still has to be inside its own reach budget.
     *
     * <p>Distances are measured from the eye, not from the offset ray origin:
     * Reach Fix's budget (and its server-side range check) is an eye-centred
     * radius, and Shoulder Surfing's own {@code traceEntities} compares
     * {@code eyePosition.squareDistanceTo(hit)} too. Measuring from
     * {@code start = eye + headOffset} would inflate the reach to
     * sqrt(reach^2 + |headOffset|^2) (review F-01/F-02).
     */
    private static RayTraceResult pick(World world, Vec3d eye,
                                       @Nullable RayTraceResult block,
                                       @Nullable RayTraceResult entity,
                                       double blockReach, double entityReach,
                                       Vec3d end) {
        boolean hasBlock = !isNullOrMiss(block);
        boolean hasEntity = !isNullOrMiss(entity);

        // SwingThroughGrass (stg) compatibility. STG lets a left click pass
        // through blocks without a collision box (tall grass, flowers, ...):
        // while such a block is clicked it traces again from the player's eye
        // and attacks the entity it finds. In shoulder view that eye-origin
        // ray is parallel to, but offset from, the crosshair ray, so STG's
        // own re-trace misses what the crosshair is on. Apply STG's rule to
        // our shoulder ray instead: a NULL_AABB block never shields an entity
        // that is inside STG's own 4.5 block reach (measured from the eye, as
        // STG does). When STG is not installed nothing changes.
        if (hasBlock && hasEntity && stgLoaded() && isUncollidable(world, block)
                && eye.squareDistanceTo(entity.hitVec) < STG_REACH * STG_REACH) {
            return entity;
        }

        if (hasBlock && hasEntity) {
            double distBlock = eye.squareDistanceTo(block.hitVec);
            double distEntity = eye.squareDistanceTo(entity.hitVec);
            if (distBlock < distEntity) {
                if (distBlock < blockReach * blockReach) {
                    return block;
                }
            } else if (distEntity < entityReach * entityReach) {
                return entity;
            }
        } else if (hasBlock) {
            if (eye.squareDistanceTo(block.hitVec) < blockReach * blockReach) {
                return block;
            }
        } else if (hasEntity) {
            if (eye.squareDistanceTo(entity.hitVec) < entityReach * entityReach) {
                return entity;
            }
        }

        return new RayTraceResult(Type.MISS, end, null, new BlockPos(end));
    }

    static boolean isNullOrMiss(@Nullable RayTraceResult result) {
        return result == null || result.typeOfHit == Type.MISS;
    }

    /**
     * Whether SwingThroughGrass is loaded. Cached lazily: this class can be
     * touched from the Reach Fix hook long before any mod list is iterated.
     */
    private static int stgState = 0;

    private static boolean stgLoaded() {
        if (stgState == 0) {
            stgState = Loader.isModLoaded("stg") ? 2 : 1;
        }
        return stgState == 2;
    }

    /**
     * Same test STG uses to decide a click may pass through a block:
     * {@code getCollisionBoundingBox(...) == Block.NULL_AABB}. Tall grass,
     * flowers and other plants have a hit shape (so the block ray hits them)
     * but no collision box.
     */
    private static boolean isUncollidable(@Nullable World world, @Nullable RayTraceResult blockHit) {
        if (world == null || blockHit == null || blockHit.typeOfHit != Type.BLOCK) {
            return false;
        }
        BlockPos pos = blockHit.getBlockPos();
        if (pos == null) {
            return false;
        }
        IBlockState state = world.getBlockState(pos).getActualState(world, pos);
        return state.getCollisionBoundingBox(world, pos) == Block.NULL_AABB;
    }

    /**
     * Whether SwingThroughGrass's own {@code LeftClickBlock} handler must be
     * skipped while the shoulder view decides the target (review G-01).
     *
     * <p>STG re-traces 4.5 blocks from the player's eye on both sides and
     * attacks the first EntityLivingBase it finds. In shoulder view that ray
     * is parallel to but offset from the crosshair ray, so whenever our pick
     * falls back to a legal block (no in-reach entity on the crosshair ray)
     * STG's handler would still hit whatever is on the eye ray instead. Same
     * gate as {@link #doRecompute}: shoulder view on and crosshair not dynamic.
     */
    public static boolean shouldSuppressStg() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.player == null || mc.world == null) {
            return false;
        }
        ShoulderInstance instance = ShoulderInstance.getInstance();
        if (instance == null || !instance.doShoulderSurfing()) {
            return false;
        }
        return Config.CLIENT != null && Config.CLIENT.getCrosshairType() != null
                && !Config.CLIENT.getCrosshairType().isDynamic();
    }

    private ShoulderFixCore() {
    }
}
