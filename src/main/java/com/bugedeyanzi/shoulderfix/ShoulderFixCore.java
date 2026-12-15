package com.bugedeyanzi.shoulderfix;

import javax.annotation.Nullable;

import meldexun.reachfix.util.ReachFixUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import com.teamderpy.shouldersurfing.client.ShoulderHelper;
import com.teamderpy.shouldersurfing.client.ShoulderHelper.ShoulderLook;
import com.teamderpy.shouldersurfing.client.ShoulderInstance;

/**
 * Rebuilds Reach Fix's trace from the shoulder-surfing origin.
 *
 * Reach Fix casts from {@code viewEntity.getPositionEyes()} (player eye) and
 * ends at {@code start + look * maxReach}. Shoulder Surfing's crosshair follows
 * the camera instead, and its own reference origin is
 * {@code eye + headOffset} (only the longitudinal component of the camera
 * offset is kept). We reproduce that so the crosshair and the interactable
 * block agree again.
 *
 * Distance is NOT decremented by the offset here: Shoulder Surfing's
 * {@code shoulderSurfingLook} already folds the head offset into the trace
 * length (see its limitPlayerReach handling). Subtracting again would shorten
 * the reach twice.
 */
public final class ShoulderFixCore {

    /** Below this the camera is not offset, so we leave the original logic alone. */
    private static final double MIN_OFFSET = 0.05D;

    /**
     * @return the trace result to use, or {@code null} to let Reach Fix run unchanged.
     */
    @Nullable
    public static RayTraceResult recompute(Entity viewEntity, EntityPlayer player, EnumHand hand,
                                           World world, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.player != player || mc.world != world) {
            return null;
        }
        if (!ShoulderInstance.getInstance().doShoulderSurfing()) {
            return null;
        }

        Vec3d eye = viewEntity.getPositionEyes(partialTicks);
        double blockReach = ReachFixUtil.getBlockReach(player, hand);
        double entityReach = ReachFixUtil.getEntityReach(player, hand);
        double maxReach = Math.max(blockReach, entityReach);

        ShoulderLook look;
        try {
            look = ShoulderHelper.shoulderSurfingLook(viewEntity, partialTicks, maxReach * maxReach);
        } catch (Throwable t) {
            // Shoulder Surfing not in a usable state this tick - fall back silently.
            return null;
        }
        if (look == null) {
            return null;
        }

        Vec3d start = eye.add(look.headOffset());
        Vec3d end = look.traceEndPos();
        if (start == null || end == null) {
            return null;
        }

        if (start.distanceTo(eye) < MIN_OFFSET) {
            return null;
        }

        RayTraceResult pointedBlock = world.rayTraceBlocks(start, end, false, false, false);
        RayTraceResult pointedEntity = EntityRayTrace.trace(
                viewEntity, world, eye, start, end, partialTicks);

        return pick(start, eye, pointedBlock, pointedEntity, blockReach, entityReach, end);
    }

    /**
     * Same precedence rules as Reach Fix's {@code pointedObject}: nearer hit wins,
     * each still has to be inside its own reach budget.
     */
    private static RayTraceResult pick(Vec3d start, Vec3d eye,
                                       @Nullable RayTraceResult block,
                                       @Nullable RayTraceResult entity,
                                       double blockReach, double entityReach,
                                       Vec3d end) {
        boolean hasBlock = !isNullOrMiss(block);
        boolean hasEntity = !isNullOrMiss(entity);

        if (hasBlock && hasEntity) {
            double distBlock = start.squareDistanceTo(block.hitVec);
            double distEntity = start.squareDistanceTo(entity.hitVec);
            if (distBlock < distEntity) {
                if (distBlock < blockReach * blockReach) {
                    return block;
                }
            } else if (distEntity < entityReach * entityReach) {
                return entity;
            }
        } else if (hasBlock) {
            if (start.squareDistanceTo(block.hitVec) < blockReach * blockReach) {
                return block;
            }
        } else if (hasEntity) {
            if (start.squareDistanceTo(entity.hitVec) < entityReach * entityReach) {
                return entity;
            }
        }

        return new RayTraceResult(Type.MISS, end, null, new BlockPos(end));
    }

    static boolean isNullOrMiss(@Nullable RayTraceResult result) {
        return result == null || result.typeOfHit == Type.MISS;
    }

    private ShoulderFixCore() {
    }
}
