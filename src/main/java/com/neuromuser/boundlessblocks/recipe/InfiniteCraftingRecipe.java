package com.neuromuser.boundlessblocks.recipe;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.config.Config;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class InfiniteCraftingRecipe extends SpecialCraftingRecipe {

    public InfiniteCraftingRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        Config config = ConfigManager.get();
        ItemStack first = ItemStack.EMPTY;
        int validStacks = 0;
        int totalNonEmpty = 0;

        BoundlessBlocks.LOGGER.info("=== InfiniteCraftingRecipe.matches() START ===");
        BoundlessBlocks.LOGGER.info("Input size: {}, Config craftStacksCount: {}",
                input.getSize(), config.craftStacksCount);

        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (!stack.isEmpty()) {
                totalNonEmpty++;
                BoundlessBlocks.LOGGER.info("Slot {}: {} x{} (is BlockItem: {})",
                        i,
                        Registries.ITEM.getId(stack.getItem()),
                        stack.getCount(),
                        stack.getItem() instanceof BlockItem);
            }
        }

        BoundlessBlocks.LOGGER.info("Total non-empty slots: {}", totalNonEmpty);

        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);

            if (stack.isEmpty()) {
                continue;
            }

            if (!(stack.getItem() instanceof BlockItem)) {
                BoundlessBlocks.LOGGER.info("FAIL: Slot {} not a BlockItem. Item: {}",
                        i, Registries.ITEM.getId(stack.getItem()));
                BoundlessBlocks.LOGGER.info("=== InfiniteCraftingRecipe.matches() END: false (not BlockItem) ===");
                return false;
            }

            int maxCount = stack.getMaxCount();
            if (stack.getCount() < maxCount) {
                BoundlessBlocks.LOGGER.info("FAIL: Slot {} not full stack: {} < {}",
                        i, stack.getCount(), maxCount);
                BoundlessBlocks.LOGGER.info("=== InfiniteCraftingRecipe.matches() END: false (not full stack) ===");
                return false;
            }

            BlockItem blockItem = (BlockItem) stack.getItem();
            Identifier blockId = Registries.BLOCK.getId(blockItem.getBlock());
            boolean allowed = ConfigManager.isBlockAllowed(blockId);
            BoundlessBlocks.LOGGER.info("Slot {} block: {} (allowed: {})",
                    i, blockId, allowed);

            if (!allowed) {
                BoundlessBlocks.LOGGER.info("=== InfiniteCraftingRecipe.matches() END: false (block not allowed) ===");
                return false;
            }

            if (first.isEmpty()) {
                first = stack;
                BoundlessBlocks.LOGGER.info("First stack set from slot {}: {}", i, blockId);
            } else {
                boolean sameType = ItemStack.areItemsAndComponentsEqual(stack, first);
                BoundlessBlocks.LOGGER.info("Comparing slot {} with first: same? {}", i, sameType);
                if (!sameType) {
                    BoundlessBlocks.LOGGER.info("=== InfiniteCraftingRecipe.matches() END: false (different types) ===");
                    return false;
                }
            }

            validStacks++;
        }

        BoundlessBlocks.LOGGER.info("Valid stacks counted: {}", validStacks);

        boolean finalResult = validStacks == config.craftStacksCount;
        BoundlessBlocks.LOGGER.info("Final check: validStacks({}) == craftStacksCount({})? {}",
                validStacks, config.craftStacksCount, finalResult);
        BoundlessBlocks.LOGGER.info("=== InfiniteCraftingRecipe.matches() END: {} ===", finalResult);

        return finalResult;
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        BoundlessBlocks.LOGGER.info("Crafting infinite block");
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                ItemStack result = InfiniteBlockItem.create(blockItem.getBlock());
                BoundlessBlocks.LOGGER.info("Created infinite block for: {}",
                        Registries.BLOCK.getId(blockItem.getBlock()));
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        int required = ConfigManager.get().craftStacksCount;
        boolean fits = width * height >= required;
        BoundlessBlocks.LOGGER.info("Recipe fits in {}x{}: {} (requires {})",
                width, height, fits, required);
        return fits;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BoundlessBlocks.INFINITE_CRAFTING_SERIALIZER;
    }
}