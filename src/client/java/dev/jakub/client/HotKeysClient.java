package dev.jakub.client;

import dev.jakub.client.config.ConfigManager;
import dev.jakub.client.mixin.client.GameOptionsAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class HotKeysClient implements ClientModInitializer {

    public static boolean toggleSprint = false;
    public static boolean toggleSneak = false;

    private KeyBinding toggleSprintKeyBinding;
    private KeyBinding toggleSneakKeyBinding;

    private static final Identifier DEBUG = Identifier.of("hotkeys", "debug");

    @Override
    public void onInitializeClient() {
        ConfigManager.loadConfig();
        toggleSprint = ConfigManager.config.toggleSprint;
        toggleSneak = ConfigManager.config.toggleSneak;

        syncFromMinecraftSettings();
        syncSprintToggle();
        syncSneakToggle();

        toggleSprintKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Toggle Sprint",
                GLFW.GLFW_KEY_KP_7,
                "HotKeys Toggle"
        ));

        toggleSneakKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Toggle Sneak",
                GLFW.GLFW_KEY_KP_8,
                "HotKeys Toggle"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            checkForManualSettingChanges();

            // Check if the key was pressed
            while (toggleSprintKeyBinding.wasPressed()) {
                toggleSprint = !toggleSprint;
                syncSprintToggle();
                ConfigManager.config.toggleSprint = toggleSprint;
                ConfigManager.saveConfig();
                MinecraftClient.getInstance().inGameHud.setOverlayMessage(
                        Text.literal("Sprint Toggle: " + (toggleSprint ? "Toggled" : "Manual")),
                        true
                );
            }

            while (toggleSneakKeyBinding.wasPressed()) {
                toggleSneak = !toggleSneak;
                syncSneakToggle();
                ConfigManager.config.toggleSneak = toggleSneak;
                ConfigManager.saveConfig();
                MinecraftClient.getInstance().inGameHud.setOverlayMessage(
                        Text.literal("Sneak Toggle: " + (toggleSneak ? "Toggled" : "Manual")),
                        true
                );
            }
        });
    }

    private static void syncFromMinecraftSettings() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            boolean mcSprintToggled = ((GameOptionsAccessor) client.options).getSprintToggled().getValue();
            boolean mcSneakToggled = ((GameOptionsAccessor) client.options).getSneakToggled().getValue();

            if (toggleSprint != mcSprintToggled) {
                toggleSprint = mcSprintToggled;
                ConfigManager.config.toggleSprint = toggleSprint;
                ConfigManager.saveConfig();
                System.out.println("HotKeys: Synced sprint setting from Minecraft: " + toggleSprint);
            }

            if (toggleSneak != mcSneakToggled) {
                toggleSneak = mcSneakToggled;
                ConfigManager.config.toggleSneak = toggleSneak;
                ConfigManager.saveConfig();
                System.out.println("HotKeys: Synced sneak setting from Minecraft: " + toggleSneak);
            }
        }
    }

    private static void checkForManualSettingChanges() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            boolean mcSprintToggled = ((GameOptionsAccessor) client.options).getSprintToggled().getValue();
            boolean mcSneakToggled = ((GameOptionsAccessor) client.options).getSneakToggled().getValue();

            if (toggleSprint != mcSprintToggled) {
                toggleSprint = mcSprintToggled;
                ConfigManager.config.toggleSprint = toggleSprint;
                ConfigManager.saveConfig();
                MinecraftClient.getInstance().inGameHud.setOverlayMessage(
                        Text.literal("HotKeys: " + (toggleSprint ? "Toggled" : "Manual") + " (synced from controls)"),
                        true
                );
            }

            if (toggleSneak != mcSneakToggled) {
                toggleSneak = mcSneakToggled;
                ConfigManager.config.toggleSneak = toggleSneak;
                ConfigManager.saveConfig();
                MinecraftClient.getInstance().inGameHud.setOverlayMessage(
                        Text.literal("HotKeys: " + (toggleSneak ? "Toggled" : "Manual") + " (synced from controls)"),
                        true
                );
            }
        }
    }

    private static void syncSprintToggle() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            boolean wasToggled = ((GameOptionsAccessor) client.options).getSprintToggled().getValue();
            ((GameOptionsAccessor) client.options).getSprintToggled().setValue(toggleSprint);

            if (wasToggled && !toggleSprint && client.player != null && client.player.isSprinting()) {
                if (client.options.sprintKey != null) {
                    client.player.setSprinting(false);
                    client.options.sprintKey.setPressed(true);
                    client.options.sprintKey.setPressed(false);
                }
            }
        }
    }

    private static void syncSneakToggle() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            boolean wasToggled = ((GameOptionsAccessor) client.options).getSneakToggled().getValue();
            ((GameOptionsAccessor) client.options).getSneakToggled().setValue(toggleSneak);

            if (wasToggled && !toggleSneak && client.player != null && client.player.isSneaking()) {
                if (client.options.sneakKey != null) {
                    client.player.setSneaking(false);
                    client.options.sneakKey.setPressed(true);
                    client.options.sneakKey.setPressed(false);
                }
            }
        }
    }

    public static java.util.List<String> getDebugInfo() {
        java.util.List<String> info = new java.util.ArrayList<>();
        info.add("");
        info.add("§6[HotKeys Toggle]");
        info.add("Sprint: " + (toggleSprint ? "§aToggled" : "§cManual"));
        info.add("Sneak: " + (toggleSneak ? "§aToggled" : "§cManual"));
        return info;
    }
}
