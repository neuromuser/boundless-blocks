package com.neuromuser.boundlessblocks.item;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.config.Config;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import eu.pb4.polymer.core.api.item.PolymerItem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class InfiniteBlockItem extends Item implements PolymerItem {
    private static final String BLOCK_KEY = "block";
    private static final int VIRTUAL_STACK_SIZE = 64;

    public InfiniteBlockItem(Settings settings) {
        super(settings.maxCount(64));
    }

    @Override
    public Item getPolymerItem(ItemStack stack, @Nullable ServerPlayerEntity player) {
        Block block = getBlock(stack);
        return block != null ? block.asItem() : Items.BARRIER;
    }

    @Override
    public ItemStack getPolymerItemStack(ItemStack stack, TooltipContext context, @Nullable ServerPlayerEntity player) {
        Block block = getBlock(stack);
        if (block == null) return PolymerItem.super.getPolymerItemStack(stack, context, player);

        ItemStack clientStack = new ItemStack(block.asItem(), 1);
        clientStack.addEnchantment(net.minecraft.enchantment.Enchantments.UNBREAKING, 1);
        clientStack.addHideFlag(ItemStack.TooltipSection.ENCHANTMENTS);
        clientStack.setCustomName(Text.translatable("item.boundlessblocks.infinite_format", block.getName()));

        NbtCompound display = clientStack.getOrCreateSubNbt("display");
        NbtList lore = new NbtList();
        lore.add(NbtString.of(Text.Serializer.toJson(Text.translatable("tooltip.boundlessblocks.infinite_item.line1"))));
        lore.add(NbtString.of(Text.Serializer.toJson(Text.literal("§7" + Registries.BLOCK.getId(block)))));
        display.put("Lore", lore);

        return clientStack;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        Block block = getBlock(context.getStack());
        if (block == null) return ActionResult.FAIL;

        Item baseItem = block.asItem();
        if (!(baseItem instanceof BlockItem blockItem)) return ActionResult.FAIL;

        ItemPlacementContext placementContext = new ItemPlacementContext(context);

        if (!placementContext.canPlace()) {
            return ActionResult.FAIL;
        }

        BlockState blockState = block.getPlacementState(placementContext);
        if (blockState == null) {
            return ActionResult.FAIL;
        }

        if (!blockState.canPlaceAt(context.getWorld(), placementContext.getBlockPos())) {
            return ActionResult.FAIL;
        }

        if (!context.getWorld().canPlayerModifyAt(context.getPlayer(), placementContext.getBlockPos())) {
            return ActionResult.FAIL;
        }

        if (!context.getWorld().setBlockState(placementContext.getBlockPos(), blockState, 11)) {
            return ActionResult.FAIL;
        }

        BlockPos blockPos = placementContext.getBlockPos();
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();
        BlockState placedState = world.getBlockState(blockPos);

        if (placedState.isOf(block)) {
            placedState.getBlock().onPlaced(world, blockPos, placedState, player, stack);
        }

        BlockSoundGroup soundGroup = placedState.getSoundGroup();
        world.playSound(
                player,
                blockPos,
                soundGroup.getPlaceSound(),
                SoundCategory.BLOCKS,
                (soundGroup.getVolume() + 1.0F) / 2.0F,
                soundGroup.getPitch() * 0.8F
        );

        if (!world.isClient) {
            ensureVirtualStack(stack);
        }

        return ActionResult.success(world.isClient);
    }

    @Override
    public void onCraft(ItemStack stack, World world, PlayerEntity player) {
        super.onCraft(stack, world, player);
        ensureVirtualStack(stack);
    }

    private void ensureVirtualStack(ItemStack stack) {
        if (stack.getCount() < VIRTUAL_STACK_SIZE) {
            stack.setCount(VIRTUAL_STACK_SIZE);
        }
    }

    @Override
    public net.minecraft.util.TypedActionResult<ItemStack> use(World world, PlayerEntity player, net.minecraft.util.Hand hand) {
        Config config = ConfigManager.get();
        ItemStack stack = player.getStackInHand(hand);
        if (!config.allowUnpacking || !player.isSneaking() || world.isClient) {
            return net.minecraft.util.TypedActionResult.pass(stack);
        }

        Block block = getBlock(stack);
        if (block == null) return net.minecraft.util.TypedActionResult.fail(stack);

        Item blockItem = block.asItem();
        int remaining = 9;

        for (int i = 0; i < 9; i++) {
            ItemStack slotStack = player.getInventory().getStack(i);
            if (slotStack.isEmpty()) {
                int toAdd = Math.min(remaining, blockItem.getMaxCount());
                player.getInventory().setStack(i, new ItemStack(blockItem, toAdd));
                remaining -= toAdd;
            } else if (slotStack.getItem() == blockItem) {
                int canAdd = blockItem.getMaxCount() - slotStack.getCount();
                if (canAdd > 0) {
                    int toAdd = Math.min(remaining, canAdd);
                    slotStack.increment(toAdd);
                    remaining -= toAdd;
                }
            }
            if (remaining <= 0) break;
        }

        return remaining < 9 ? net.minecraft.util.TypedActionResult.success(stack) : net.minecraft.util.TypedActionResult.pass(stack);
    }

    @Override
    public boolean hasRecipeRemainder() {
        return true;
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        ItemStack remainder = stack.copy();
        ensureVirtualStack(remainder);
        return remainder;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }

    @Override
    public Text getName(ItemStack stack) {
        Block block = getBlock(stack);
        return block != null ? Text.translatable("item.boundlessblocks.infinite_format", block.getName()) : super.getName(stack);
    }

    public static ItemStack create(Block block) {
        ItemStack stack = new ItemStack(BoundlessBlocks.INFINITE_BLOCK_ITEM, VIRTUAL_STACK_SIZE);
        stack.getOrCreateNbt().putString(BLOCK_KEY, Registries.BLOCK.getId(block).toString());
        return stack;
    }

    public static Block getBlock(ItemStack stack) {
        if (!(stack.getItem() instanceof InfiniteBlockItem)) return null;
        NbtCompound nbt = stack.getNbt();
        if (nbt == null) return null;

        String blockId = null;

        if (nbt.contains(BLOCK_KEY)) {
            blockId = nbt.getString(BLOCK_KEY);
        } else if (nbt.contains("StoredBlockId")) {
            blockId = nbt.getString("StoredBlockId");
            nbt.putString(BLOCK_KEY, blockId);
        } else if (nbt.contains("PublicBukkitValues")) {
            NbtCompound publicData = nbt.getCompound("PublicBukkitValues");
            if (publicData.contains("boundlessblocks:block_id")) {
                blockId = publicData.getString("boundlessblocks:block_id");
                nbt.putString(BLOCK_KEY, blockId);
            }
        } else if (nbt.contains("display")) {
            NbtCompound display = nbt.getCompound("display");
            if (display.contains("StoredBlock")) {
                blockId = display.getString("StoredBlock");
                nbt.putString(BLOCK_KEY, blockId);
            }
        } else if (nbt.contains("BlockReference")) {
            blockId = nbt.getString("BlockReference");
            nbt.putString(BLOCK_KEY, blockId);
        }

        if (blockId == null) return null;

        Identifier id = Identifier.tryParse(blockId);
        return id != null ? Registries.BLOCK.get(id) : null;
    }
}