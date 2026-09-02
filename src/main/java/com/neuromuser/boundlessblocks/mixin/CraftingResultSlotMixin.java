package com.neuromuser.boundlessblocks.mixin;

import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.CraftingResultSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
        if (stack.getItem() instanceof InfiniteBlockItem) {
            // PACKING: consuming the regular-block stacks that formed the infinite block.
            for (int i = 0; i < this.input.size(); i++) {
                if (!this.input.getStack(i).isEmpty()) {
                    this.input.setStack(i, ItemStack.EMPTY);
                }
            }
            this.input.markDirty();
            ci.cancel();
            return;
        }

        // UNPACKING: the result is regular blocks taken from an infinite block.
        // Keep the infinite block in the crafting grid (never consume it) and let
        // updateResult regenerate the output for the next take.
        for (int i = 0; i < this.input.size(); i++) {
            ItemStack inputStack = this.input.getStack(i);
            if (!inputStack.isEmpty() && inputStack.getItem() instanceof InfiniteBlockItem) {
                ci.cancel();
                if (this.player.currentScreenHandler != null) {
                    this.player.currentScreenHandler.onContentChanged(this.input);
                }
                return;
            }
        }
    }
}
