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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
        private static final int PURPLE = 0xFFAA83FF;
        private static final int PANEL = 0xF0141422;
        private static final String[] CATEGORIES = {
                "Home", "Combat", "Visuals", "Movement", "Player", "World", "Misc", "Config"
        };
        private final Map<String, Boolean> enabled = new LinkedHashMap<>();
        private String category = "Home";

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
            int w = Math.min(700, this.width - 24);
            int h = Math.min(390, this.height - 24);
            int x = (this.width - w) / 2;
            int y = (this.height - h) / 2;

            int navWidth = 75;
            int navX = x + 16;
            for (String item : CATEGORIES) {
                final String target = item;
                addRenderableWidget(Button.builder(Component.literal(item), b -> {
                    category = target;
                    init();
                }).bounds(navX, y + 57, navWidth - 4, 22).build());
                navX += navWidth;
            }

            if (!category.equals("Home")) {
                String[] modules = modulesFor(category);
                for (int i = 0; i < modules.length; i++) {
                    String module = modules[i];
                    enabled.putIfAbsent(module, false);
                    addRenderableWidget(Button.builder(
                            Component.literal((enabled.get(module) ? "ON  " : "OFF  ") + module),
                            b -> {
                                enabled.put(module, !enabled.get(module));
                                b.setMessage(Component.literal((enabled.get(module) ? "ON  " : "OFF  ") + module));
                            }).bounds(x + 24, y + 105 + i * 31, 250, 24).build());
                }
            }

            addRenderableWidget(Button.builder(Component.literal("Close"),
                    b -> Minecraft.getInstance().setScreen(null))
                    .bounds(x + w - 100, y + h - 34, 82, 22).build());
        }

        private String[] modulesFor(String selected) {
            return switch (selected) {
                case "Combat" -> new String[]{"Aim Trainer (local practice)", "Crosshair Editor", "Hit Color", "Totem Status Alert"};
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
            int w = Math.min(700, this.width - 24);
            int h = Math.min(390, this.height - 24);
            int x = (this.width - w) / 2;
            int y = (this.height - h) / 2;

            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF090910);
            g.fill(x, y, x + w, y + h, PANEL);
            g.fill(x, y, x + w, y + 3, PURPLE);
            g.fill(x + 14, y + 44, x + w - 14, y + 45, 0xFF38334F);

            g.drawString(font, "VIBECLIENT", x + 20, y + 16, 0xFFFFFFFF, true);
            g.drawString(font, "CLIENT DASHBOARD  /  1.21.11", x + 122, y + 18, 0xFFB7A7D9, false);
            g.drawString(font, LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                    x + w - 100, y + 16, PURPLE, true);
            g.drawString(font, category.equals("Home") ? "WELCOME BACK" : "MODULES  /  " + category.toUpperCase(),
                    x + 20, y + 91, PURPLE, false);

            if (category.equals("Home")) {
                int left = x + 22;
                int top = y + 112;
                g.fill(left, top, x + w - 22, top + 102, 0xFF211D32);
                g.fill(left, top, left + 3, top + 102, PURPLE);
                g.drawString(font, "VIBECLIENT", left + 18, top + 17, 0xFFFFFFFF, true);
                g.drawString(font, "Your Minecraft, your style.", left + 18, top + 39, 0xFFBDB2D5, false);
                g.drawString(font, "Designed by smerk3r", left + 18, top + 68, 0xFF9187A8, false);

                int cardY = top + 116;
                int cardW = (w - 58) / 2;
                g.fill(left, cardY, left + cardW, cardY + 105, 0xFF1B1A29);
                g.drawString(font, "LOCAL TIME", left + 14, cardY + 14, 0xFFB9A6E8, false);
                g.drawString(font, LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        left + 14, cardY + 39, 0xFFFFFFFF, true);
                g.drawString(font, LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM")),
                        left + 14, cardY + 69, 0xFFAAA1BE, false);

                int musicX = left + cardW + 14;
                g.fill(musicX, cardY, x + w - 22, cardY + 105, 0xFF1B1A29);
                g.drawString(font, "MUSIC PLAYER", musicX + 14, cardY + 14, 0xFFB9A6E8, false);
                g.drawString(font, "VibeClient Radio", musicX + 14, cardY + 39, 0xFFFFFFFF, true);
                g.drawString(font, "Audio source is not bundled yet", musicX + 14, cardY + 68, 0xFFAAA1BE, false);
                g.drawString(font, "Choose a module category above to configure your client.",
                        left, cardY + 126, 0xFFAAA1BE, false);
            } else {
                g.fill(x + 292, y + 105, x + w - 20, y + h - 48, 0xFF1B1A29);
                g.drawString(font, "VIBE / CONTROL", x + 310, y + 123, 0xFFD8CCF5, false);
                g.drawString(font, "Client-side customization", x + 310, y + 148, 0xFF9F97B5, false);
                g.drawString(font, "Aim Trainer is local practice only.", x + 310, y + 177, 0xFF9F97B5, false);
                g.drawString(font, "Combat automation is not included.", x + 310, y + 196, 0xFF9F97B5, false);
            }

            g.drawString(font, "RIGHT SHIFT  /  TOGGLE MENU", x + 20, y + h - 25, 0xFF8F89A5, false);
            super.render(g, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}