package com.neuromuser.boundlessblocks.mixin;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.stream.IntStream;

@Mixin(CraftingResultSlot.class)
public abstract class CraftingResultSlotMixin {

    @Shadow @Final
    private RecipeInputInventory input;

    @Shadow @Final
    private PlayerEntity player;

    @Inject(
            method = "onTakeItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void boundless$handleInfiniteCrafting(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
        boolean isUnpackedStack = stack.getCount() == 9 &&
                stack.getItem() instanceof net.minecraft.item.BlockItem &&
                !(stack.getItem() instanceof InfiniteBlockItem);

        boolean isInfiniteBlock = stack.getItem() instanceof InfiniteBlockItem;

        if (isInfiniteBlock) {
            // PACKING: Consume regular blocks
            BoundlessBlocks.LOGGER.info("Packing - consuming regular blocks");
            for (int i = 0; i < this.input.size(); i++) {
                if (!this.input.getStack(i).isEmpty()) {
                    this.input.setStack(i, ItemStack.EMPTY);
                }
            }
            this.input.markDirty();

        } else if (isUnpackedStack) {
            ItemStack infiniteBlockCopy = ItemStack.EMPTY;
            int infiniteBlockSlot = -1;

            for (int i = 0; i < this.input.size(); i++) {
                ItemStack inputStack = this.input.getStack(i);
                if (!inputStack.isEmpty() && inputStack.getItem() instanceof InfiniteBlockItem) {
                    infiniteBlockCopy = inputStack.copy();
                    infiniteBlockSlot = i;
                    break;
                }
            }

            if (!infiniteBlockCopy.isEmpty()) {

                // Restore the infinite block immediately (don't let vanilla consume it)
                this.input.setStack(infiniteBlockSlot, infiniteBlockCopy);
                this.input.markDirty();

                // Trigger recipe update to refresh the crafting output
                if (this.player.currentScreenHandler != null) {
                    this.player.currentScreenHandler.onContentChanged(this.input);
                }

                // Award recipe if on server
                if (this.player instanceof ServerPlayerEntity serverPlayer) {
                    // You may need to call recipe unlock logic here if desired
                }

                // Cancel vanilla behavior since we handled everything
                ci.cancel();
            }
        }
    }
}