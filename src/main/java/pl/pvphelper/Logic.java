package pl.pvphelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Logic {
    // Wyniki czytane przez HUD
    public static boolean attack, fwd, back, left, right;

    private static final double REACH = 3.0;
    private static int strafeSide = 1;
    private static int strafeTimer = 0;

    private Logic() {}

    public static void tick(MinecraftClient mc) {
        attack = fwd = back = left = right = false;
        if (!Config.enabled || mc.player == null || mc.world == null) return;

        ClientPlayerEntity me = mc.player;

        // najblizszy gracz w promieniu 8 blokow
        PlayerEntity target = null;
        double best = 64.0;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == me || p.isSpectator() || !p.isAlive()) continue;
            double d = me.squaredDistanceTo(p);
            if (d < best) {
                best = d;
                target = p;
            }
        }
        if (target == null) return;

        double dist = distanceToHitbox(me, target);
        boolean inRange = dist <= REACH;
        boolean aimed = mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() == target;
        boolean ready = me.getAttackCooldownProgress(0.5f) >= 0.9f;

        // --- kiedy klikac ---
        switch (Config.mode) {
            case CRIT -> attack = inRange && aimed && ready && canCrit(me);
            case ZONE -> attack = inRange && dist >= REACH - 0.5 && aimed && ready;
            case NORMAL, DEFENSE -> attack = inRange && aimed && ready;
        }

        // --- W / S (dystans) ---
        switch (Config.mode) {
            case ZONE -> {
                if (dist > REACH) fwd = true;
                else if (dist < REACH - 0.6) back = true;
            }
            case NORMAL, CRIT -> {
                if (dist > REACH - 0.3) fwd = true;
            }
            case DEFENSE -> {
                if (dist < REACH + 0.7) back = true;
            }
        }

        // --- A / D (strafe) ---
        // Wektor od przeciwnika do mnie (poziomo)
        double dx = me.getX() - target.getX();
        double dz = me.getZ() - target.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01) return;
        dx /= len;
        dz /= len;

        // Kierunek patrzenia przeciwnika (poziomo)
        double ty = Math.toRadians(target.getYaw());
        double lx = -Math.sin(ty);
        double lz = Math.cos(ty);

        double dot = lx * dx + lz * dz;          // cos(kat celowania przeciwnika w nas)
        if (dot < 0.5) return;                   // nie patrzy na nas -> nie trzeba uciekac

        // Uciekaj w ta strone, w ktora juz jestesmy przesunieci wzgledem jego celownika
        // (zwiekszamy blad celowania). Znak zmieniamy najwyzej co 10 tickow, zeby nie migalo.
        if (strafeTimer > 0) {
            strafeTimer--;
        } else {
            double cross = lx * dz - lz * dx;
            strafeSide = cross >= 0 ? 1 : -1;
            strafeTimer = 10;
        }
        double mx = -dz * strafeSide;
        double mz = dx * strafeSide;

        // wektor "w prawo" mojego gracza
        double yaw = Math.toRadians(me.getYaw());
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        double rightComp = mx * rx + mz * rz;
        if (rightComp > 0) right = true;
        else left = true;
    }

    private static boolean canCrit(ClientPlayerEntity me) {
        return !me.isOnGround()
                && me.fallDistance > 0
                && me.getVelocity().y < 0
                && !me.isClimbing()
                && !me.isTouchingWater()
                && !me.hasVehicle()
                && !me.isSprinting()
                && !me.hasStatusEffect(StatusEffects.BLINDNESS);
    }

    private static double distanceToHitbox(PlayerEntity me, PlayerEntity t) {
        Vec3d eye = me.getEyePos();
        Box b = t.getBoundingBox();
        double x = MathHelper.clamp(eye.x, b.minX, b.maxX);
        double y = MathHelper.clamp(eye.y, b.minY, b.maxY);
        double z = MathHelper.clamp(eye.z, b.minZ, b.maxZ);
        return eye.distanceTo(new Vec3d(x, y, z));
    }
}
