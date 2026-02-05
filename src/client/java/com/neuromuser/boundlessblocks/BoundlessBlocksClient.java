package com.neuromuser.boundlessblocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class BoundlessBlocksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigManager.load(FabricLoader.getInstance().getConfigDir().resolve("boundless-blocks.json"));
        ConfigNetworkingClient.init();

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!ConfigManager.get().showCanBeInfiniteTooltips || !(stack.getItem() instanceof BlockItem blockItem)) {
                return;
            }

            if (!stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME) ||
                    !stack.getName().getString().contains("∞")) {
                Identifier id = Registries.ITEM.getId(blockItem);
                if (!id.getNamespace().equals(BoundlessBlocks.MOD_ID) && ConfigManager.isBlockAllowed(id)) {
                    lines.add(Text.translatable("tooltip.boundlessblocks.can_be_infinite"));
                }
            }
        });
    }
}