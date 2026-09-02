package com.neuromuser.boundlessblocks.mixin;

import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.block.Block;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow public abstract ItemStack getStack();
    @Shadow public abstract void setStack(ItemStack stack);

    @Inject(method = "onPlayerCollision", at = @At("HEAD"), cancellable = true)
    private void onPickup(PlayerEntity player, CallbackInfo ci) {
        if (!ConfigManager.get().removePickedBlocks || player.getEntityWorld().isClient()) return;

        ItemEntity itemEntity = (ItemEntity)(Object)this;
        ItemStack stack = getStack();

        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) return;

        Block pickedBlock = blockItem.getBlock();
        if (pickedBlock == null) return;

        Identifier pickedId = Registries.BLOCK.getId(pickedBlock);
        if (pickedId == null) return;

        for (ItemStack invStack : player.getInventory().getMainStacks()) {
            if (invStack.isEmpty() || !(invStack.getItem() instanceof InfiniteBlockItem)) continue;

            Block storedBlock = InfiniteBlockItem.getBlock(invStack);
            if (storedBlock == null) continue;

            Identifier storedId = Registries.BLOCK.getId(storedBlock);
            if (storedId != null && storedId.equals(pickedId)) {
                setStack(ItemStack.EMPTY);
                itemEntity.discard();
                ci.cancel();
                return;
            }
        }
    }
}