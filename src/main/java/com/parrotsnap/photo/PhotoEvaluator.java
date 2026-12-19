package com.parrotsnap.photo;

import com.parrotsnap.species.ParrotSpecies;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class PhotoEvaluator {
    public record PhotoResult(Parrot parrot, ParrotSpecies species, int stars, boolean specialPose, double distance) {}

    /**
     * Finds the best parrot currently framed by the player's camera view.
     */
    @Nullable
    public static PhotoResult findParrotInFrame(Player player, double maxRange) {
        Level level = player.level();
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle().normalize();

        AABB searchBox = player.getBoundingBox().inflate(maxRange);
        List<Parrot> parrots = level.getEntitiesOfClass(Parrot.class, searchBox,
                p -> p.isAlive() && !p.isInvisible());

        Parrot bestParrot = null;
        double bestDot = 0.90; // ~25.8 degrees half-cone
        double bestDistance = maxRange;

        for (Parrot parrot : parrots) {
            Vec3 targetPos = parrot.position().add(0, parrot.getBbHeight() * 0.5, 0);
            Vec3 toTarget = targetPos.subtract(eyePos);
            double dist = toTarget.length();
            if (dist < 0.8 || dist > maxRange) {
                continue;
            }

            Vec3 dir = toTarget.normalize();
            double dot = lookVec.dot(dir);
            if (dot < bestDot) {
                continue;
            }

            // Line-of-sight check
            BlockHitResult clip = level.clip(new ClipContext(
                    eyePos, targetPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (clip.getType() != HitResult.Type.MISS) {
                double hitDist = clip.getLocation().distanceTo(eyePos);
                if (hitDist + 0.35 < dist) {
                    continue;
                }
            }

            bestDot = dot;
            bestParrot = parrot;
            bestDistance = dist;
        }

        if (bestParrot == null) {
            return null;
        }

        ParrotSpecies species = ParrotSpecies.identifyParrot(bestParrot);

        int stars = 1;
        // Good composition & framing bonus
        double idealMax = maxRange * 0.65;
        if (bestDot >= 0.97 && bestDistance >= 2.0 && bestDistance <= idealMax) {
            stars++;
        }

        // Special pose bonus (dancing, flying, or tamed)
        boolean specialPose = bestParrot.isPartyParrot() || bestParrot.isFlying() || bestParrot.isTame();
        if (specialPose) {
            stars++;
        }

        return new PhotoResult(bestParrot, species, Math.min(3, stars), specialPose, bestDistance);
    }
}
