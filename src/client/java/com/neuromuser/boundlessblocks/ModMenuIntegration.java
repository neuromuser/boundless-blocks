package com.neuromuser.boundlessblocks;

import com.neuromuser.boundlessblocks.config.Config;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return this::createConfigScreen;
    }

    private Screen createConfigScreen(Screen parent) {
        Config config = ConfigManager.getClientConfig();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.translatable("title.boundlessblocks.config"))
                .setSavingRunnable(() -> {
                    ConfigManager.save(FabricLoader.getInstance().getConfigDir().resolve("boundless-blocks.json"));
                });


        ConfigCategory general = builder.getOrCreateCategory(Text.translatable("category.boundlessblocks.general"));
        ConfigEntryBuilder entry = builder.entryBuilder();

        general.addEntry(entry.startIntSlider(
                        Text.translatable("option.boundlessblocks.stacks"),
                        config.craftStacksCount, 1, 9)
                .setDefaultValue(9)
                .setSaveConsumer(v -> config.craftStacksCount = v)
                .build());

        general.addEntry(entry.startBooleanToggle(
                        Text.translatable("option.boundlessblocks.show_canbeinfinite_tooltips"),
                        config.showCanBeInfiniteTooltips)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.showCanBeInfiniteTooltips = v)
                .build());

        general.addEntry(entry.startBooleanToggle(
                        Text.translatable("option.boundlessblocks.allow_unpacking"),
                        config.allowUnpacking)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.allowUnpacking = v)
                .build());

        general.addEntry(entry.startBooleanToggle(
                        Text.translatable("option.boundlessblocks.remove_picked"),
                        config.removePickedBlocks)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.removePickedBlocks = v)
                .build());

        general.addEntry(entry.startStrList(
                        Text.translatable("option.boundlessblocks.keywords"),
                        config.allowedKeywords)
                .setSaveConsumer(v -> config.allowedKeywords = v)
                .build());

        general.addEntry(entry.startStrList(
                        Text.translatable("option.boundlessblocks.blacklist"),
                        config.blacklistedKeywords)
                .setSaveConsumer(v -> config.blacklistedKeywords = v)
                .build());

        return builder.build();
    }
}