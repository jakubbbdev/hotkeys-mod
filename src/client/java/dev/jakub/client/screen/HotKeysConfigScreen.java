package dev.jakub.client.screen;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.jakub.client.HotKeysClient;
import dev.jakub.client.config.ConfigManager;
import dev.jakub.client.mixin.client.GameOptionsAccessor;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;


public class HotKeysConfigScreen implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        System.out.println("ModMenuApi called");

        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("HotKeys Config"));
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();
            var general = builder.getOrCreateCategory(Text.literal("General"));

            general.addEntry(
                    entryBuilder.startBooleanToggle(Text.literal("Sprint: Toggled Mode"),
                                    HotKeysClient.toggleSprint)
                            .setDefaultValue(false)
                            .setTooltip(Text.literal("When enabled, sprint becomes toggled instead of manual (also syncs with Minecraft's setting)"))
                            .setSaveConsumer(newValue -> {
                                HotKeysClient.toggleSprint = newValue;
                                ConfigManager.config.toggleSprint = newValue;
                            })
                            .build()
            );

            general.addEntry(
                    entryBuilder.startBooleanToggle(Text.literal("Sneak: Toggled Mode"),
                                    HotKeysClient.toggleSneak)
                            .setDefaultValue(false)
                            .setTooltip(Text.literal("When enabled, sneak becomes toggled instead of manual (also syncs with Minecraft's setting)"))
                            .setSaveConsumer(newValue -> {
                                HotKeysClient.toggleSneak = newValue;
                                ConfigManager.config.toggleSneak = newValue;
                            })
                            .build()
            );

            builder.setSavingRunnable(() -> {
                ConfigManager.saveConfig();
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.options != null) {
                    ((GameOptionsAccessor) client.options).getSprintToggled().setValue(HotKeysClient.toggleSprint);
                    ((GameOptionsAccessor) client.options).getSneakToggled().setValue(HotKeysClient.toggleSneak);
                }
            });
            return builder.build();
        };
    }

    public static Screen createConfigScreen(Screen parent) {
        return new HotKeysConfigScreen().getModConfigScreenFactory().create(parent);
    }
}