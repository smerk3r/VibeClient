package dev.smerk3r.vibeclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.LinkedHashMap;
import java.util.Map;

public final class VibeClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vibeclient.open_menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new VibeScreen());
                else if (client.screen instanceof VibeScreen) client.setScreen(null);
            }
        });
    }

    private static final class VibeScreen extends Screen {
        private static final int PURPLE = 0xFF9B72FF;
        private static final int PANEL = 0xF0141422;
        private static final String[] CATEGORIES = {"Combat", "Visuals", "Movement", "Player", "World", "Misc", "Config"};
        private final Map<String, Boolean> enabled = new LinkedHashMap<>();
        private String category = "Visuals";

        private VibeScreen() {
            super(Component.literal("VibeClient"));
            enabled.put("FPS Counter", true);
            enabled.put("Coordinates", false);
            enabled.put("Keystrokes", false);
            enabled.put("Armor Status", false);
            enabled.put("Crosshair Editor", false);
            enabled.put("Zoom", false);
            enabled.put("Sprint Toggle", false);
            enabled.put("Hit Color", false);
            enabled.put("Low Fire", false);
            enabled.put("Custom Notifications", true);
        }

        @Override
        protected void init() {
            clearWidgets();
            int w = Math.min(560, this.width - 30);
            int h = Math.min(350, this.height - 30);
            int x = (this.width - w) / 2;
            int y = (this.height - h) / 2;
            int tx = x + 18;
            for (String item : CATEGORIES) {
                final String target = item;
                addRenderableWidget(Button.builder(Component.literal(item), b -> {
                    category = target;
                    init();
                }).bounds(tx, y + 58, 72, 22).build());
                tx += 76;
            }
            String[] modules = modulesFor(category);
            for (int i = 0; i < modules.length; i++) {
                String module = modules[i];
                enabled.putIfAbsent(module, false);
                addRenderableWidget(Button.builder(
                    Component.literal((enabled.get(module) ? "ON  " : "OFF  ") + module),
                    b -> {
                        enabled.put(module, !enabled.get(module));
                        b.setMessage(Component.literal((enabled.get(module) ? "ON  " : "OFF  ") + module));
                    }).bounds(x + 24, y + 104 + i * 31, 230, 24).build());
            }
            addRenderableWidget(Button.builder(Component.literal("Close"),
                b -> Minecraft.getInstance().setScreen(null))
                .bounds(x + w - 104, y + h - 34, 84, 22).build());
        }

        private String[] modulesFor(String selected) {
            return switch (selected) {
                case "Combat" -> new String[]{"Crosshair Editor", "Hit Color", "Aim Trainer (local practice)"};
                case "Visuals" -> new String[]{"FPS Counter", "Coordinates", "Keystrokes", "Armor Status", "Low Fire", "Custom Notifications"};
                case "Movement" -> new String[]{"Sprint Toggle", "Zoom"};
                case "Player" -> new String[]{"Status HUD", "Potion Timers"};
                case "World" -> new String[]{"World Time Display", "Weather Display"};
                case "Misc" -> new String[]{"Custom Notifications", "Menu Blur"};
                default -> new String[]{"Save Profile", "Load Profile", "Reset Defaults"};
            };
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            renderBackground(g, mouseX, mouseY, delta);
            int w = Math.min(560, this.width - 30);
            int h = Math.min(350, this.height - 30);
            int x = (this.width - w) / 2;
            int y = (this.height - h) / 2;
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF090910);
            g.fill(x, y, x + w, y + h, PANEL);
            g.fill(x, y, x + w, y + 3, PURPLE);
            g.fill(x + 12, y + 45, x + w - 12, y + 46, 0xFF38334F);
            g.drawString(font, "VIBECLIENT", x + 20, y + 17, 0xFFFFFFFF, true);
            g.drawString(font, "ORIGINAL CLIENT  /  1.21.11", x + 122, y + 19, 0xFFB7A7D9, false);
            g.drawString(font, "MODULES  /  " + category.toUpperCase(), x + 20, y + 89, PURPLE, false);
            g.drawString(font, "Right Shift  -  toggle menu", x + 20, y + h - 26, 0xFF8F89A5, false);
            g.fill(x + 16, y + 100, x + 17, y + h - 48, 0xFF51436E);
            g.fill(x + 270, y + 101, x + w - 18, y + h - 48, 0xFF222235);
            g.drawString(font, "VIBE / CONTROL", x + 286, y + 118, 0xFFD8CCF5, false);
            g.drawString(font, "Your client. Your layout.", x + 286, y + 140, 0xFF9F97B5, false);
            g.drawString(font, "Client-side settings.", x + 286, y + 173, 0xFF9F97B5, false);
            g.drawString(font, "Designed by smerk3r.", x + 286, y + 190, 0xFF9F97B5, false);
            super.render(g, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() { return false; }
    }
}