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

public class CombatAura extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgBypass = settings.createGroup("Bypass");

    private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
        .name("range").defaultValue(3.0).min(0).max(6).build());

    private final Setting<Boolean> rotate = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate").defaultValue(true).build());

    private final Setting<Double> gcdStep = sgBypass.add(new DoubleSetting.Builder()
        .name("gcd-step").description("GCD grid step to avoid detection.").defaultValue(0.15).min(0.05).max(0.5).build());

    private final Setting<Integer> attackDelay = sgBypass.add(new IntSetting.Builder()
        .name("attack-delay").description("Ticks between attacks.").defaultValue(8).min(1).max(20).build());

    private final Setting<Boolean> humanized = sgBypass.add(new BoolSetting.Builder()
        .name("humanized").description("Smooth aim transitions.").defaultValue(true).build());

    private final MinecraftClient mc = MinecraftClient.getInstance();
    private int attackTimer = 0;

    public CombatAura() {
        super(CombatAddon.CATEGORY, "combat-aura", "KillAura with anticheat bypass.");
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null) return;

        if (attackTimer > 0) { attackTimer--; return; }

        Entity enemy = TargetUtils.get(entity -> entity instanceof PlayerEntity
            && entity != mc.player && mc.player.distanceTo(entity) <= range.get(),
            SortPriority.LowestDistance);

        if (enemy == null) return;

        if (rotate.get()) {
            float yaw = (float) Rotations.getYaw(enemy);
float pitch = (float) Rotations.getPitch(enemy);
            if (humanized.get()) {
                float curYaw = mc.player.getYaw();
                float curPitch = mc.player.getPitch();
                yaw = curYaw + (yaw - curYaw) * 0.3f;
                pitch = curPitch + (pitch - curPitch) * 0.3f;
                yaw = Math.round(yaw / gcdStep.get().floatValue()) * gcdStep.get().floatValue();
                pitch = Math.round(pitch / gcdStep.get().floatValue()) * gcdStep.get().floatValue();
            }
            Rotations.rotate(yaw, pitch);
        }

        if (mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            mc.interactionManager.attackEntity(mc.player, enemy);
            mc.player.swingHand(mc.player.getActiveHand());
            attackTimer = attackDelay.get();
        }
    }
}
