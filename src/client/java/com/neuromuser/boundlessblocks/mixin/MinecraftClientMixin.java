package com.neuromuser.boundlessblocks.mixin;

import com.neuromuser.boundlessblocks.item.InfiniteBlockItem;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {

    @Shadow
    public HitResult crosshairTarget;

    @Inject(method = "doItemPick", at = @At("HEAD"), cancellable = true)
    private void onItemPick(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.player == null || client.world == null) return;
        if (!(crosshairTarget instanceof BlockHitResult blockHit)) return;

        Block targetBlock = client.world.getBlockState(blockHit.getBlockPos()).getBlock();
        PlayerInventory inventory = client.player.getInventory();

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);

            if (stack.isEmpty()) continue;

            Block storedBlock = InfiniteBlockItem.getBlock(stack);

            if (storedBlock != null && storedBlock == targetBlock) {
                if (i < 9) {
                    inventory.setSelectedSlot(i);
                    ci.cancel();
                    return;
                }

                ItemStack currentStack = inventory.getStack(inventory.getSelectedSlot());
                inventory.setStack(inventory.getSelectedSlot(), stack.copy());
                inventory.setStack(i, currentStack);
                ci.cancel();
                return;
            }
        }
    }
}