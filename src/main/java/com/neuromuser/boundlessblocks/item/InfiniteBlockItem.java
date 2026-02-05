package com.neuromuser.boundlessblocks.item;

import com.neuromuser.boundlessblocks.BoundlessBlocks;
import com.neuromuser.boundlessblocks.config.Config;
import com.neuromuser.boundlessblocks.config.ConfigManager;
import eu.pb4.polymer.core.api.item.PolymerItem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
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
        ensureBlockNbt(stack);
        Block block = getBlock(stack);
        return block != null ? block.asItem() : Items.BARRIER;
    }

    @Override
    public ItemStack getPolymerItemStack(ItemStack stack, TooltipType tooltipType, RegistryWrapper.WrapperLookup lookup, @Nullable ServerPlayerEntity player) {
        ensureBlockNbt(stack);
        Block block = getBlock(stack);
        if (block == null) return PolymerItem.super.getPolymerItemStack(stack, tooltipType, lookup, player);

        ItemStack clientStack = new ItemStack(block.asItem(), 1);

        clientStack.set(net.minecraft.component.DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);

        clientStack.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME,
                Text.translatable("item.boundlessblocks.infinite_format", block.getName()));

        java.util.List<Text> loreList = new java.util.ArrayList<>();
        loreList.add(Text.translatable("tooltip.boundlessblocks.infinite_item.line1"));
        loreList.add(Text.literal("§7" + Registries.BLOCK.getId(block)));
        clientStack.set(net.minecraft.component.DataComponentTypes.LORE,
                new net.minecraft.component.type.LoreComponent(loreList));

        String blockId = Registries.BLOCK.getId(block).toString();
        NbtCompound customData = new NbtCompound();
        customData.putString(BLOCK_KEY, blockId);
        NbtCompound publicData = new NbtCompound();
        publicData.putString("boundlessblocks:block_id", blockId);
        customData.put("PublicBukkitValues", publicData);
        clientStack.set(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.of(customData));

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
        ItemStack stack = context.getStack();
        ensureBlockNbt(stack);

        Block block = getBlock(stack);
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

        BlockPos blockPos = placementContext.getBlockPos();
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();

        if (!blockState.canPlaceAt(world, blockPos)) {
            return ActionResult.FAIL;
        }

        if (player != null && !world.canPlayerModifyAt(player, blockPos)) {
            return ActionResult.FAIL;
        }

        if (!world.canSetBlock(blockPos)) {
            return ActionResult.FAIL;
        }

        if (!world.isClient && !world.getWorldBorder().contains(blockPos)) {
            return ActionResult.FAIL;
        }

        if (!world.getBlockState(blockPos).canReplace(placementContext)) {
            return ActionResult.FAIL;
        }

        net.minecraft.util.shape.VoxelShape collisionShape = blockState.getCollisionShape(world, blockPos);
        net.minecraft.util.math.Box checkBox;

        if (!collisionShape.isEmpty()) {
            checkBox = collisionShape.getBoundingBox().offset(blockPos);
        } else {
            checkBox = new net.minecraft.util.math.Box(blockPos);
        }

        if (!world.getOtherEntities(null, checkBox).isEmpty()) {
            return ActionResult.FAIL;
        }

        if (!world.setBlockState(blockPos, blockState, 11)) {
            return ActionResult.FAIL;
        }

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
    public void onCraftByPlayer(ItemStack stack, World world, PlayerEntity player) {
        super.onCraftByPlayer(stack, world, player);
        ensureBlockNbt(stack);
        ensureVirtualStack(stack);
    }

    private void ensureVirtualStack(ItemStack stack) {
        if (stack.getCount() < VIRTUAL_STACK_SIZE) {
            stack.setCount(VIRTUAL_STACK_SIZE);
        }
    }

    private void ensureBlockNbt(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof InfiniteBlockItem)) return;

        NbtCompound nbt = stack.getOrDefault(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.DEFAULT).copyNbt();

        if (nbt.contains(BLOCK_KEY)) {
            String blockId = nbt.getString(BLOCK_KEY);
            if (blockId != null && !blockId.isEmpty()) {
                NbtCompound publicData = nbt.getCompound("PublicBukkitValues");
                if (!publicData.contains("boundlessblocks:block_id")) {
                    publicData.putString("boundlessblocks:block_id", blockId);
                    nbt.put("PublicBukkitValues", publicData);
                    stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                            net.minecraft.component.type.NbtComponent.of(nbt));
                }
                return;
            }
        }

        Block block = getBlock(stack);
        if (block != null) {
            String blockId = Registries.BLOCK.getId(block).toString();
            nbt.putString(BLOCK_KEY, blockId);
            NbtCompound publicData = nbt.getCompound("PublicBukkitValues");
            if (publicData.isEmpty()) {
                publicData = new NbtCompound();
            }
            publicData.putString("boundlessblocks:block_id", blockId);
            nbt.put("PublicBukkitValues", publicData);
            stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                    net.minecraft.component.type.NbtComponent.of(nbt));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (!world.isClient && entity instanceof PlayerEntity) {
            ensureBlockNbt(stack);
            ensureVirtualStack(stack);
        }
    }

    @Override
    public net.minecraft.util.TypedActionResult<ItemStack> use(World world, PlayerEntity player, net.minecraft.util.Hand hand) {
        Config config = ConfigManager.get();
        ItemStack stack = player.getStackInHand(hand);
        ensureBlockNbt(stack);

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
    public ItemStack getRecipeRemainder(ItemStack stack) {
        ItemStack remainder = stack.copy();
        ensureBlockNbt(remainder);
        ensureVirtualStack(remainder);
        return remainder;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }

    @Override
    public Text getName(ItemStack stack) {
        ensureBlockNbt(stack);
        Block block = getBlock(stack);
        return block != null ? Text.translatable("item.boundlessblocks.infinite_format", block.getName()) : super.getName(stack);
    }

    public static ItemStack create(Block block) {
        ItemStack stack = new ItemStack(BoundlessBlocks.INFINITE_BLOCK_ITEM, VIRTUAL_STACK_SIZE);
        String blockId = Registries.BLOCK.getId(block).toString();

        NbtCompound nbt = new NbtCompound();
        nbt.putString(BLOCK_KEY, blockId);

        NbtCompound publicData = new NbtCompound();
        publicData.putString("boundlessblocks:block_id", blockId);
        nbt.put("PublicBukkitValues", publicData);

        stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.of(nbt));

        return stack;
    }

    public static Block getBlock(ItemStack stack) {
        if (!(stack.getItem() instanceof InfiniteBlockItem)) return null;

        NbtCompound nbt = stack.getOrDefault(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.DEFAULT).copyNbt();

        String blockId = null;

        if (nbt.contains(BLOCK_KEY)) {
            blockId = nbt.getString(BLOCK_KEY);
        }

        if (blockId == null || blockId.isEmpty()) {
            if (nbt.contains("StoredBlockId")) {
                blockId = nbt.getString("StoredBlockId");
                if (blockId != null && !blockId.isEmpty()) {
                    nbt.putString(BLOCK_KEY, blockId);
                }
            } else if (nbt.contains("PublicBukkitValues")) {
                NbtCompound publicData = nbt.getCompound("PublicBukkitValues");
                if (publicData.contains("boundlessblocks:block_id")) {
                    blockId = publicData.getString("boundlessblocks:block_id");
                    if (blockId != null && !blockId.isEmpty()) {
                        nbt.putString(BLOCK_KEY, blockId);
                    }
                }
            } else if (nbt.contains("display")) {
                NbtCompound display = nbt.getCompound("display");
                if (display.contains("StoredBlock")) {
                    blockId = display.getString("StoredBlock");
                    if (blockId != null && !blockId.isEmpty()) {
                        nbt.putString(BLOCK_KEY, blockId);
                    }
                }
            } else if (nbt.contains("BlockReference")) {
                blockId = nbt.getString("BlockReference");
                if (blockId != null && !blockId.isEmpty()) {
                    nbt.putString(BLOCK_KEY, blockId);
                }
            }
        }

        if (blockId == null || blockId.isEmpty()) return null;

        Identifier id = Identifier.tryParse(blockId);
        if (id == null) return null;

        Block block = Registries.BLOCK.get(id);
        if (block == net.minecraft.block.Blocks.AIR) return null;

        return block;
    }
}