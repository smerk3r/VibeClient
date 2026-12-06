package dev.smerk3r.vibeclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class VibeClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vibeclient.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new VibeClientScreen());
                } else if (client.screen instanceof VibeClientScreen) {
                    client.setScreen(null);
                }
            }
        });
    }

    private static final class VibeClientScreen extends Screen {
        private VibeClientScreen() {
            super(Component.literal("VibeClient"));
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;
            int centerY = this.height / 2;

            addRenderableWidget(Button.builder(
                    Component.literal("Close"),
                    button -> Minecraft.getInstance().setScreen(null)
            ).bounds(centerX - 70, centerY + 82, 140, 22).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics, mouseX, mouseY, delta);

            int panelWidth = 300;
            int panelHeight = 220;
            int left = (this.width - panelWidth) / 2;
            int top = (this.height - panelHeight) / 2;

            graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF0181428);
            graphics.fill(left, top, left + panelWidth, top + 3, 0xFF8B5CF6);
            graphics.drawCenteredString(this.font, "VIBECLIENT", this.width / 2, top + 18, 0xFFFFFFFF);
            graphics.drawCenteredString(this.font, "Client utilities", this.width / 2, top + 34, 0xFFB9A7E8);

            graphics.drawString(this.font, "FPS HUD", left + 24, top + 68, 0xFFE9E2FF);
            graphics.drawString(this.font, "Coordinates HUD", left + 24, top + 88, 0xFFE9E2FF);
            graphics.drawString(this.font, "Keystrokes HUD", left + 24, top + 108, 0xFFE9E2FF);
            graphics.drawString(this.font, "Right Shift  -  open / close", left + 24, top + 145, 0xFF9D8BC5);
            graphics.drawString(this.font, "Initial interface build", left + 24, top + 164, 0xFF9D8BC5);

            super.render(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
