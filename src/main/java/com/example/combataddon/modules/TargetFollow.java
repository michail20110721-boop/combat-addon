package com.example.combataddon.modules;

import com.example.combataddon.CombatAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.SortPriority;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class TargetFollow extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> followRange = sgGeneral.add(new DoubleSetting.Builder()
        .name("follow-range").defaultValue(10.0).min(2).max(30).build());

    private final Setting<Double> stopDistance = sgGeneral.add(new DoubleSetting.Builder()
        .name("stop-distance").description("Distance to stop at.").defaultValue(2.5).min(1).max(5).build());

    private final Setting<Boolean> rotate = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate").defaultValue(true).build());

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public TargetFollow() {
        super(CombatAddon.CATEGORY, "target-follow", "Follows and keeps distance from target.");
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null) return;

        Entity enemy = TargetUtils.get(entity -> entity instanceof PlayerEntity
            && entity != mc.player && mc.player.distanceTo(entity) <= followRange.get(),
            SortPriority.LowestDistance);

        if (enemy == null) return;

        Vec3d targetPos = new Vec3d(enemy.getX(), enemy.getY(), enemy.getZ());
        Vec3d playerPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        double dist = playerPos.distanceTo(targetPos);

        if (rotate.get()) {
           float yaw = (float) Rotations.getYaw(enemy);
float pitch = (float) Rotations.getPitch(enemy);
            float curYaw = mc.player.getYaw();
            float curPitch = mc.player.getPitch();
            Rotations.rotate(
                curYaw + (yaw - curYaw) * 0.25f,
                curPitch + (pitch - curPitch) * 0.25f
            );
        }

        if (dist > stopDistance.get()) {
            Vec3d dir = targetPos.subtract(playerPos).normalize();
            mc.player.setVelocity(
                mc.player.getVelocity().x + dir.x * 0.1,
                mc.player.getVelocity().y,
                mc.player.getVelocity().z + dir.z * 0.1
            );
        }
    }

    @Override
    public void onDeactivate() {
        if (mc.player != null) mc.player.setVelocity(0, 0, 0);
    }
}
