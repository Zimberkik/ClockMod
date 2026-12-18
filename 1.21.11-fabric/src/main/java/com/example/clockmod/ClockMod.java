package com.example.clockmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;

@Environment(EnvType.CLIENT)
public class ClockMod implements ClientModInitializer {

    public static final String MOD_ID = "clockmod";

    private static boolean enabled = true;
    private static KeyBinding toggleKey;

    private static final int MARGIN_RIGHT = 10;
    private static final int MARGIN_TOP = 5;
    private static final int COLOR = 0xFFE8E8E8;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(
                Identifier.of(MOD_ID, "main")
        );

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clockmod.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    Text msg = Text.literal("[ClockMod] ").formatted(Formatting.AQUA)
                            .append(Text.literal(enabled ? "Вкл" : "Выкл")
                                    .formatted(enabled ? Formatting.GREEN : Formatting.RED));
                    client.player.sendMessage(msg, false);
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!enabled) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;
            if (client.options.hudHidden) return;

            LocalTime now = LocalTime.now();
            String time = String.format("%02d:%02d", now.getHour(), now.getMinute());

            int width = client.getWindow().getScaledWidth();
            int textWidth = client.textRenderer.getWidth(time);
            int x = width - textWidth - MARGIN_RIGHT;
            int y = MARGIN_TOP;

            drawContext.drawTextWithShadow(client.textRenderer, time, x, y, COLOR);
        });
    }
}