package com.neuromuser.boundlessblocks;

import com.neuromuser.boundlessblocks.command.DebugCommand;
import com.neuromuser.boundlessblocks.config.ConfigSyncPayload;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import com.neuromuser.boundlessblocks.recipe.InfiniteCraftingRecipe;
import com.neuromuser.boundlessblocks.recipe.InfiniteUnpackingRecipe;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.item.Item;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.neuromuser.boundlessblocks.config.ConfigNetworking;
import com.neuromuser.boundlessblocks.config.ConfigManager;

public class BoundlessBlocks implements ModInitializer {
	public static final String MOD_ID = "boundless-blocks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final InfiniteBlockItem INFINITE_BLOCK_ITEM = new InfiniteBlockItem(
			new Item.Settings().registryKey(RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "infinite_block"))));
	public static final RecipeSerializer<InfiniteCraftingRecipe> INFINITE_CRAFTING_SERIALIZER =
			new SpecialCraftingRecipe.SpecialRecipeSerializer<>(InfiniteCraftingRecipe::new);
	public static final RecipeSerializer<InfiniteUnpackingRecipe> INFINITE_UNPACKING_SERIALIZER =
			new SpecialCraftingRecipe.SpecialRecipeSerializer<>(InfiniteUnpackingRecipe::new);

	@Override
	public void onInitialize() {
		ConfigManager.load(FabricLoader.getInstance().getConfigDir().resolve("boundless-blocks.json"));

		PayloadTypeRegistry.playS2C().register(ConfigSyncPayload.ID, ConfigSyncPayload.CODEC);

		Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "infinite_block"), INFINITE_BLOCK_ITEM);
		Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(MOD_ID, "infinite_crafting"), INFINITE_CRAFTING_SERIALIZER);
		Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(MOD_ID, "infinite_unpacking"), INFINITE_UNPACKING_SERIALIZER);

		RecipeRegistration.register();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (server.isDedicated()) {
				ConfigNetworking.sendToClient(handler.player);
				LOGGER.info("Synced config to joining player: {}", handler.player.getName().getString());
			} else {
				ConfigManager.setIntegratedServer(true);
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			DebugCommand.register(dispatcher);
		});

	}
}