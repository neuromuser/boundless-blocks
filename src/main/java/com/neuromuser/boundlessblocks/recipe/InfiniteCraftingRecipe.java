package com.neuromuser.boundlessblocks.recipe;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.config.Config;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class InfiniteCraftingRecipe extends SpecialCraftingRecipe {

    public InfiniteCraftingRecipe(Identifier id) {
        super(id);
    }

    @Override
    public boolean matches(CraftingInventory inv, World world) {
        Config config = ConfigManager.get();
        ItemStack first = ItemStack.EMPTY;
        int validStacks = 0;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) continue;

            if (!(stack.getItem() instanceof BlockItem)) return false;
            if (stack.getCount() < 64) return false;

            Identifier blockId = Registry.BLOCK.getId(((BlockItem) stack.getItem()).getBlock());
            if (!ConfigManager.isBlockAllowed(blockId)) return false;

            if (first.isEmpty()) {
                first = stack;
            } else if (!ItemStack.canCombine(stack, first)) { 
                return false;
            }

            validStacks++;
        }

        return validStacks == config.craftStacksCount;
    }

    @Override
    public ItemStack craft(CraftingInventory inv) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                return InfiniteBlockItem.create(blockItem.getBlock());
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= ConfigManager.get().craftStacksCount;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BoundlessBlocks.INFINITE_CRAFTING_SERIALIZER;
    }
}