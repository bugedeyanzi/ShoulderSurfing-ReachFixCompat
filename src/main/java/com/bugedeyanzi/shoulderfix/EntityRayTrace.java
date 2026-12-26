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
 * One difference from the original: the "camera is inside the hitbox" test
 * uses a separate {@code eye} (the un-offset eye position) instead of the
 * offset ray origin. Judging it from {@code start} would make the shoulder
 * camera appear to stand inside nearby entities and report them as pointed at
 * even when the crosshair is elsewhere.
 *
 * <p>The {@code hitVec} of both early-return results is {@code eye}, exactly as
 * in the original (Reach Fix had {@code start == eye}). With distances now
 * measured from the eye (see {@code ShoulderFixCore.pick}) this gives the same
 * distance {@code 0} the original produced; putting {@code start} there would
 * charge the shoulder offset against the entity reach budget (review F-03).
 */
final class EntityRayTrace {

    @Nullable
    static RayTraceResult trace(Entity viewEntity, World world, Vec3d eye,
                                Vec3d start, Vec3d end, float partialTicks) {
        // The candidate box must also cover the original eye ray: without that,
        // the contains(eye) early returns below stop being reachable once
        // |headOffset| > 1 (SSR's own traceEntities expands by headOffset too).
        AxisAlignedBB aabb = new AxisAlignedBB(start, end).grow(1.0D + start.distanceTo(eye));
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
                return new RayTraceResult(entity, eye);
            }

            RayTraceResult intercept = entityAabb.calculateIntercept(start, end);
            if (ShoulderFixCore.isNullOrMiss(intercept)) {
                continue;
            }

            double dist = eye.squareDistanceTo(intercept.hitVec);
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
