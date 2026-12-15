package com.bugedeyanzi.shoulderfix;

import java.util.List;

import javax.annotation.Nullable;

import meldexun.reachfix.config.ReachFixConfig;
import meldexun.reachfix.util.BoundingBoxUtil;
import net.minecraft.entity.Entity;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Copy of Reach Fix's private {@code EntityRendererHook#getPointedEntity}
 * (590 bytes of bytecode, ~60 lines). It is private, so it cannot be injected;
 * every helper it uses is public, hence the copy.
 *
 * Differences from the original: the caller may pass a separate
 * {@code eye} used only for the "camera is inside the hitbox" test.
 * Using the offset origin there would make the shoulder camera "stand inside"
 * nearby entities and report them as pointed at.
 */
final class EntityRayTrace {

    @Nullable
    static RayTraceResult trace(Entity viewEntity, World world, Vec3d eye,
                                Vec3d start, Vec3d end, float partialTicks) {
        AxisAlignedBB aabb = new AxisAlignedBB(start, end).grow(1.0D);
        Entity lowestRidingEntity = viewEntity.getLowestRidingEntity();

        List<Entity> possibleEntities = world.getEntitiesInAABBexcluding(viewEntity, aabb, entity -> {
            if (entity == null) {
                return false;
            }
            if (!EntitySelectors.NOT_SPECTATING.apply(entity)) {
                return false;
            }
            return entity.canBeCollidedWith();
        });

        RayTraceResult result = null;
        Entity pointedEntity = null;
        double min = Double.MAX_VALUE;

        for (Entity entity : possibleEntities) {
            AxisAlignedBB entityAabb = BoundingBoxUtil.getInteractionBoundingBox(entity, partialTicks);

            if (lowestRidingEntity == entity.getLowestRidingEntity() && !entity.canRiderInteract()) {
                if (ReachFixConfig.getInstance().forceInteractionInsideVehicles && entityAabb.contains(eye)) {
                    return new RayTraceResult(entity, eye);
                }
                continue;
            }

            // "Camera inside the box" is judged from the eye, not from the offset origin.
            if (entityAabb.contains(eye)) {
                return new RayTraceResult(entity, start);
            }

            RayTraceResult intercept = entityAabb.calculateIntercept(start, end);
            if (ShoulderFixCore.isNullOrMiss(intercept)) {
                continue;
            }

            double dist = start.squareDistanceTo(intercept.hitVec);
            if (dist < min) {
                result = intercept;
                pointedEntity = entity;
                min = dist;
            }
        }

        if (ShoulderFixCore.isNullOrMiss(result)) {
            return null;
        }
        return new RayTraceResult(pointedEntity, result.hitVec);
    }

    private EntityRayTrace() {
    }
}
