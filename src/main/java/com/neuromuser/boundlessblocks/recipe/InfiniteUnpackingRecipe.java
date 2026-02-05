package com.neuromuser.boundlessblocks.recipe;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class InfiniteUnpackingRecipe extends SpecialCraftingRecipe {

    public InfiniteUnpackingRecipe(Identifier id, CraftingRecipeCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(RecipeInputInventory inv, World world) {
        if (!ConfigManager.get().allowUnpacking) return false;

        int items = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) continue;

            items++;
            if (world.isClient) {
                if (!stack.hasGlint() || !stack.hasCustomName()) return false;
                String name = stack.getName().getString();
                if (!name.startsWith("∞") || !name.endsWith("∞")) return false;
            } else {
                if (!(stack.getItem() instanceof InfiniteBlockItem)) return false;
                if (InfiniteBlockItem.getBlock(stack) == null) return false;
            }
        }

        return items == 1;
    }

    @Override
    public ItemStack craft(RecipeInputInventory inv, DynamicRegistryManager registryManager) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty()) {
                net.minecraft.block.Block block = InfiniteBlockItem.getBlock(stack);
                if (block != null) return new ItemStack(block.asItem(), 9);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BoundlessBlocks.INFINITE_UNPACKING_SERIALIZER;
    }
}