package com.neuromuser.boundlessblocks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.neuromuser.boundlessblocks.BoundlessBlocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;

import static net.minecraft.server.command.CommandManager.literal;

public class DebugCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("debugrecipe")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> {
                    ServerCommandSource source = context.getSource();
                    var player = source.getPlayer();
                    if (player == null) return 0;

                    var world = source.getWorld();

                    DefaultedList<ItemStack> stacks = DefaultedList.ofSize(9, ItemStack.EMPTY);

                    for (int i = 0; i < 9; i++) {
                        stacks.set(i, player.getInventory().getStack(i + 9).copy());
                    }

                    CraftingRecipeInput input = CraftingRecipeInput.create(3, 3, stacks);

                    source.sendMessage(Text.literal("=== Recipe Debug ==="));
                    source.sendMessage(Text.literal("Checking 3x3 crafting grid:"));

                    for (int i = 0; i < 9; i++) {
                        ItemStack stack = stacks.get(i);
                        if (!stack.isEmpty()) {
                            source.sendMessage(Text.literal(String.format("Slot %d: %s x%d (max: %d)",
                                    i, stack.getItem().getName().getString(),
                                    stack.getCount(), stack.getMaxCount())));
                        }
                    }

                    world.getRecipeManager()
                            .getFirstMatch(RecipeType.CRAFTING, input, world)
                            .ifPresentOrElse(
                                    recipeEntry -> {
                                        source.sendMessage(Text.literal("✓ Found recipe: " + recipeEntry.id()));
                                        source.sendMessage(Text.literal("  Recipe class: " + recipeEntry.value().getClass().getSimpleName()));

                                        if (recipeEntry.value() instanceof com.neuromuser.boundlessblocks.recipe.InfiniteCraftingRecipe) {
                                            source.sendMessage(Text.literal("  ✓ It's an InfiniteCraftingRecipe!"));

                                            ItemStack result = recipeEntry.value().craft(input, world.getRegistryManager());
                                            if (!result.isEmpty()) {
                                                source.sendMessage(Text.literal("  ✓ Craft result: " + result.getItem().getName().getString() + " x" + result.getCount()));
                                            } else {
                                                source.sendMessage(Text.literal("  ✗ Empty craft result"));
                                            }
                                        }
                                    },
                                    () -> source.sendMessage(Text.literal("✗ No recipe found for this input"))
                            );

                    com.neuromuser.boundlessblocks.recipe.InfiniteCraftingRecipe testRecipe =
                            new com.neuromuser.boundlessblocks.recipe.InfiniteCraftingRecipe(
                                    net.minecraft.recipe.book.CraftingRecipeCategory.MISC
                            );

                    boolean matches = testRecipe.matches(input, world);
                    source.sendMessage(Text.literal("Direct InfiniteCraftingRecipe.matches(): " + matches));

                    return 1;
                })
        );

        dispatcher.register(literal("listrecipeserializers")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> {
                    ServerCommandSource source = context.getSource();
                    var registryManager = source.getRegistryManager();
                    var recipeSerializers = registryManager.getOrThrow(RegistryKeys.RECIPE_SERIALIZER);

                    source.sendMessage(Text.literal("=== Registered Recipe Serializers ==="));
                    recipeSerializers.streamEntries().forEach(entry -> {
                        var id = entry.registryKey().getValue();
                        if (id.getNamespace().equals(BoundlessBlocks.MOD_ID)) {
                            source.sendMessage(Text.literal("  " + id + " -> " + entry.value().getClass().getSimpleName()));
                        }
                    });

                    return 1;
                })
        );

        dispatcher.register(literal("checkconfig")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> {
                    ServerCommandSource source = context.getSource();

                    source.sendMessage(Text.literal("=== Config Debug ==="));

                    var config = com.neuromuser.boundlessblocks.config.ConfigManager.get();
                    source.sendMessage(Text.literal("craftStacksCount: " + config.craftStacksCount));
                    source.sendMessage(Text.literal("allowUnpacking: " + config.allowUnpacking));
                    source.sendMessage(Text.literal("removePickedBlocks: " + config.removePickedBlocks));
                    source.sendMessage(Text.literal("allowedKeywords: " + config.allowedKeywords));

                    var player = source.getPlayer();
                    if (player != null) {
                        var mainHand = player.getMainHandStack();
                        if (!mainHand.isEmpty() && mainHand.getItem() instanceof BlockItem blockItem) {
                            var blockId = net.minecraft.registry.Registries.BLOCK.getId(blockItem.getBlock());
                            boolean allowed = com.neuromuser.boundlessblocks.config.ConfigManager.isBlockAllowed(blockId);
                            source.sendMessage(Text.literal("Main hand block " + blockId + " allowed: " + allowed));
                        }
                    }

                    return 1;
                })
        );
    }
}