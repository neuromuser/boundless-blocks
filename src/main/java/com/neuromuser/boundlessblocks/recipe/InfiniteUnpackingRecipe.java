package com.neuromuser.boundlessblocks.recipe;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class InfiniteUnpackingRecipe extends SpecialCraftingRecipe {

    public InfiniteUnpackingRecipe(Identifier id) {
        super(id);
    }

    @Override
    public boolean matches(CraftingInventory inv, World world) {
        if (!ConfigManager.get().allowUnpacking) return false;

        int items = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) continue;

            items++;

            if (!(stack.getItem() instanceof InfiniteBlockItem)) return false;
            if (InfiniteBlockItem.getBlock(stack) == null) return false;

            if (world.isClient) {
                String name = stack.getName().getString();
                if (!name.contains("∞")) return false;
            }
        }

        return items == 1;
    }

    @Override
    public ItemStack craft(CraftingInventory inv) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof InfiniteBlockItem) {
                net.minecraft.block.Block block = InfiniteBlockItem.getBlock(stack);
                if (block != null) {
                    return new ItemStack(block.asItem(), 9);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BoundlessBlocks.INFINITE_UNPACKING_SERIALIZER;
    }
}