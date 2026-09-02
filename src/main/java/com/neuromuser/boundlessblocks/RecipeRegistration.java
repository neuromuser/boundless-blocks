package com.neuromuser.boundlessblocks;

import com.neuromuser.boundlessblocks.recipe.InfiniteCraftingRecipe;
import com.neuromuser.boundlessblocks.recipe.InfiniteUnpackingRecipe;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class RecipeRegistration {
    public static void register() {
        BoundlessBlocks.LOGGER.info("Registering Boundless Blocks recipes");

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            try {
                var recipeManager = server.getRecipeManager();

                RegistryKey<net.minecraft.recipe.Recipe<?>> craftingKey = RegistryKey.of(
                        RegistryKeys.RECIPE, Identifier.of(BoundlessBlocks.MOD_ID, "infinite_crafting"));
                RegistryKey<net.minecraft.recipe.Recipe<?>> unpackingKey = RegistryKey.of(
                        RegistryKeys.RECIPE, Identifier.of(BoundlessBlocks.MOD_ID, "infinite_unpacking"));

                RecipeEntry<InfiniteCraftingRecipe> infiniteCrafting = new RecipeEntry<>(
                        craftingKey,
                        new InfiniteCraftingRecipe(net.minecraft.recipe.book.CraftingRecipeCategory.MISC)
                );

                RecipeEntry<InfiniteUnpackingRecipe> infiniteUnpacking = new RecipeEntry<>(
                        unpackingKey,
                        new InfiniteUnpackingRecipe(net.minecraft.recipe.book.CraftingRecipeCategory.MISC)
                );

                var recipesField = recipeManager.getClass().getDeclaredField("recipes");
                recipesField.setAccessible(true);
                @SuppressWarnings("unchecked")
                var recipes = (java.util.Map<RegistryKey<net.minecraft.recipe.Recipe<?>>, RecipeEntry<?>>) recipesField.get(recipeManager);

                recipes.put(infiniteCrafting.id(), infiniteCrafting);
                recipes.put(infiniteUnpacking.id(), infiniteUnpacking);

                BoundlessBlocks.LOGGER.info("Successfully registered special recipes dynamically");

            } catch (Exception e) {
                BoundlessBlocks.LOGGER.error("Failed to register special recipes", e);
            }
        });
    }
}