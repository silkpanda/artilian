package com.silkpanda.artilian.locator;

import net.minecraft.util.Mth;

/**
 * Pure math helpers for the co-op player locator compass arc, distances, and elevation indicators.
 */
public final class PlayerLocatorMath {
    public static final double MAX_ARC_DEGREES = 75.0;
    public static final double ELEVATION_THRESHOLD = 12.0;

    private PlayerLocatorMath() {}

    /**
     * Returns the signed relative bearing in degrees from the viewer's yaw to the target position,
     * wrapped to {@code [-180, 180)}. Negative values are to the viewer's left; positive values are
     * to the viewer's right.
     */
    public static double relativeBearingDegrees(
            double viewerX, double viewerZ, float viewerYaw, double targetX, double targetZ) {
        double dx = targetX - viewerX;
        double dz = targetZ - viewerZ;
        if (dx == 0.0 && dz == 0.0) {
            return 0.0;
        }
        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        return Mth.wrapDegrees(targetYaw - viewerYaw);
    }

    public static double horizontalDistanceBlocks(double dx, double dz) {
        return Math.hypot(dx, dz);
    }

    public static double distance3DBlocks(double dx, double dy, double dz) {
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Returns {@code +1} if the target is at least {@value #ELEVATION_THRESHOLD} blocks above,
     * {@code -1} if at least {@value #ELEVATION_THRESHOLD} blocks below, or {@code 0} otherwise.
     */
    public static int elevationSign(double viewerY, double targetY) {
        double delta = targetY - viewerY;
        if (delta >= ELEVATION_THRESHOLD) {
            return 1;
        }
        if (delta <= -ELEVATION_THRESHOLD) {
            return -1;
        }
        return 0;
    }
}
