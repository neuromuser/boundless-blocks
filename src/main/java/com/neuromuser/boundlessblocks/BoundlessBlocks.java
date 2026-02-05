package com.neuromuser.boundlessblocks;

import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import com.neuromuser.boundlessblocks.recipe.InfiniteCraftingRecipe;
import com.neuromuser.boundlessblocks.recipe.InfiniteUnpackingRecipe;
import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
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

	public static final InfiniteBlockItem INFINITE_BLOCK_ITEM = new InfiniteBlockItem(new Item.Settings().maxCount(1));
	public static final RecipeSerializer<InfiniteCraftingRecipe> INFINITE_CRAFTING_SERIALIZER = new SpecialRecipeSerializer<>(InfiniteCraftingRecipe::new);
	public static final RecipeSerializer<InfiniteUnpackingRecipe> INFINITE_UNPACKING_SERIALIZER = new SpecialRecipeSerializer<>(InfiniteUnpackingRecipe::new);

        @Override
        public void onInitialize() {
		ConfigManager.load(FabricLoader.getInstance().getConfigDir().resolve("boundless-blocks.json"));

			Registry.register(Registries.ITEM, new Identifier(MOD_ID, "infinite_block"), INFINITE_BLOCK_ITEM);
			Registry.register(Registries.RECIPE_SERIALIZER, new Identifier(MOD_ID, "infinite_crafting"), INFINITE_CRAFTING_SERIALIZER);
			Registry.register(Registries.RECIPE_SERIALIZER, new Identifier(MOD_ID, "infinite_unpacking"), INFINITE_UNPACKING_SERIALIZER);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (server.isDedicated()) {
				ConfigNetworking.sendToClient(handler.player);
				LOGGER.info("Synced config to joining player: {}", handler.player.getName().getString());
			} else {
				ConfigManager.setIntegratedServer(true);
			}
		});


        }
}
