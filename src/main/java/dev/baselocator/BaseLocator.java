package dev.baselocator;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class BaseLocator implements ClientModInitializer {
    private enum Tracers { GROUPED, ALL, OFF }

    private boolean on = true;
    private Tracers tracers = Tracers.GROUPED;
    private int ticks;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping toggle = key("toggle", GLFW.GLFW_KEY_J);
        KeyMapping mode = key("tracers", GLFW.GLFW_KEY_K);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) {
                Scanner.blocks = java.util.List.of();
                Scanner.groups = java.util.List.of();
                return;
            }
            while (toggle.consumeClick()) {
                on = !on;
                say(mc, "Base Locator: " + (on ? "ON" : "OFF"));
            }
            while (mode.consumeClick()) {
                tracers = Tracers.values()[(tracers.ordinal() + 1) % 3];
                say(mc, "Tracers: " + tracers);
            }
            if (on && ++ticks % 20 == 0) Scanner.scan(mc);
        });

        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> draw(Minecraft.getInstance()));
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.baselocator." + name, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }

    private static void say(Minecraft mc, String text) {
        mc.player.displayClientMessage(Component.literal(text), true);
    }

    private void draw(Minecraft mc) {
        if (!on || mc.player == null || mc.level == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        // Start just in front of the eyes so every line meets at the crosshair.
        Vec3 from = mc.player.getEyePosition(pt).add(mc.player.getViewVector(pt).scale(0.5));

        for (Scanner.Target t : Scanner.blocks) box(t.box(), t.category());
        if (tracers == Tracers.GROUPED) {
            for (Scanner.Anchor a : Scanner.groups) line(from, a.point(), a.category());
        } else if (tracers == Tracers.ALL) {
            for (Scanner.Target t : Scanner.blocks) line(from, t.box().getCenter(), t.category());
        }

        for (Entity e : mc.level.entitiesForRendering()) {
            Category c = e instanceof AbstractVillager ? Category.VILLAGER
                    : e instanceof AbstractMinecartContainer || e instanceof AbstractChestBoat ? Category.STORAGE
                    : null;
            if (c == null || !c.enabled || e.distanceTo(mc.player) > Config.range) continue;
            AABB box = e.getBoundingBox().move(e.getPosition(pt).subtract(e.position()));
            box(box, c);
            if (tracers != Tracers.OFF) line(from, box.getCenter(), c);
        }
    }

    private static void box(AABB box, Category c) {
        Gizmos.cuboid(box, GizmoStyle.stroke(0xFF000000 | c.color, 2.0F)).setAlwaysOnTop();
    }

    private static void line(Vec3 from, Vec3 to, Category c) {
        Gizmos.line(from, to, 0xB0000000 | c.color, 1.0F).setAlwaysOnTop();
    }
}
