package com.neuromuser.boundlessblocks.mixin;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingScreenHandler.class)
public abstract class DirectCraftingHandlerMixin extends ScreenHandler {

    protected DirectCraftingHandlerMixin() {
        super(null, 0);
    }

    @Inject(
            method = "updateResult(Lnet/minecraft/screen/ScreenHandler;Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/inventory/RecipeInputInventory;Lnet/minecraft/inventory/CraftingResultInventory;Lnet/minecraft/recipe/RecipeEntry;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void boundless$handleInfiniteCraftingDirectly(
            ScreenHandler handler,
            World world,
            net.minecraft.entity.player.PlayerEntity player,
            RecipeInputInventory craftingInventory,
            CraftingResultInventory resultInventory,
            @Nullable RecipeEntry<CraftingRecipe> recipe,
            CallbackInfo ci
    ) {
        if (world.isClient) {
            return;
        }

        int width = craftingInventory.getWidth();
        int height = craftingInventory.getHeight();
        int totalSlots = width * height;
        int requiredStacks = ConfigManager.get().craftStacksCount;

        BoundlessBlocks.LOGGER.info("Checking infinite crafting/unpacking... Grid: {}x{}, Slots: {}",
                width, height, totalSlots);

        // Count non-empty slots and find items
        ItemStack firstStack = ItemStack.EMPTY;
        int nonEmptyCount = 0;
        Block targetBlock = null;
        boolean hasInfiniteBlock = false;

        for (int i = 0; i < totalSlots; i++) {
            ItemStack stack = craftingInventory.getStack(i);

            if (stack.isEmpty()) {
                continue;
            }

            nonEmptyCount++;

            // Check if it's an infinite block
            if (stack.getItem() instanceof InfiniteBlockItem) {
                hasInfiniteBlock = true;
                Block block = InfiniteBlockItem.getBlock(stack);
                if (block != null) {
                    targetBlock = block;
                }
            }
            // Check if it's a regular block item
            else if (stack.getItem() instanceof BlockItem) {
                Block block = ((BlockItem) stack.getItem()).getBlock();

                // Must be a full stack
                if (stack.getCount() < stack.getMaxCount()) {
                    BoundlessBlocks.LOGGER.info("Slot {} not full: {}/{}", i, stack.getCount(), stack.getMaxCount());
                    return;
                }

                if (firstStack.isEmpty()) {
                    firstStack = stack;
                    targetBlock = block;
                } else if (!ItemStack.areItemsAndComponentsEqual(stack, firstStack)) {
                    BoundlessBlocks.LOGGER.info("Slot {} different from first stack", i);
                    return;
                }
            } else {
                // Not a block item at all
                return;
            }
        }

        BoundlessBlocks.LOGGER.info("Non-empty slots: {}, Has infinite block: {}, Target block: {}",
                nonEmptyCount, hasInfiniteBlock, targetBlock);

        // CASE 1: UNPACKING - Single infinite block
        if (nonEmptyCount == 1 && hasInfiniteBlock && targetBlock != null) {
            if (!ConfigManager.get().allowUnpacking) {
                return;
            }

            BoundlessBlocks.LOGGER.info("UNPACKING: Infinite block -> 9 regular blocks");

            // Output 9 regular blocks
            ItemStack unpackedStack = new ItemStack(targetBlock.asItem(), 9);
            resultInventory.setStack(0, unpackedStack);
            handler.setPreviousTrackedSlot(0, unpackedStack);

            // Send update to client
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
                serverPlayer.networkHandler.sendPacket(
                        new net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket(
                                handler.syncId,
                                handler.nextRevision(),
                                0,
                                unpackedStack
                        )
                );
            }

            ci.cancel();
            return;
        }

        // CASE 2: PACKING - Multiple stacks of same block
        if (nonEmptyCount == requiredStacks && !hasInfiniteBlock && targetBlock != null) {
            // Must have exactly the required number of stacks
            if (nonEmptyCount != requiredStacks) {
                return;
            }

            // Check if block is allowed
            var blockId = net.minecraft.registry.Registries.BLOCK.getId(targetBlock);
            if (!ConfigManager.isBlockAllowed(blockId)) {
                BoundlessBlocks.LOGGER.info("Block {} not allowed", blockId);
                return;
            }

            BoundlessBlocks.LOGGER.info("PACKING: {} stacks -> Infinite block", requiredStacks);

            // Create the infinite block
            ItemStack infiniteBlock = InfiniteBlockItem.create(targetBlock);
            resultInventory.setStack(0, infiniteBlock);
            handler.setPreviousTrackedSlot(0, infiniteBlock);

            // Send update to client
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
                serverPlayer.networkHandler.sendPacket(
                        new net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket(
                                handler.syncId,
                                handler.nextRevision(),
                                0,
                                infiniteBlock
                        )
                );
            }

            ci.cancel();
            return;
        }

        // No match for our custom recipes
    }
}