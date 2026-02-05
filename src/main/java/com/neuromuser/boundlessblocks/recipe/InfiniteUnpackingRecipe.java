package com.neuromuser.boundlessblocks.recipe;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

public class InfiniteUnpackingRecipe extends SpecialCraftingRecipe {

    public InfiniteUnpackingRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        if (!ConfigManager.get().allowUnpacking) return false;

        int items = 0;
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            items++;
            if (world.isClient) {
                if (!stack.hasGlint() || !stack.contains(DataComponentTypes.CUSTOM_NAME)) {
                    return false;
                }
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
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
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