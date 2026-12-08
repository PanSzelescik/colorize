package pl.panszelescik.colorize.common.api;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pl.panszelescik.colorize.common.IngredientUtils;
import pl.panszelescik.colorize.common.handler.ColorizeHandlers;
import pl.panszelescik.colorize.common.recipes.ColorizeRecipe;

import java.util.Arrays;
import java.util.List;

public abstract class ColorizeEventHandler {

    public static ColorizeEventHandler INSTANCE;

    private static final DyeColor[] DYE_COLORS = DyeColor.values();
    private static final List<TagKey<Item>> DYE_TAGS = Arrays.stream(DYE_COLORS)
            .map(color -> TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "dyes/" + color.getName())))
            .toList();

    private final ObjectImmutableList<BaseBlockHandler> blockHandlers;
    private final ObjectImmutableList<BaseEntityHandler<?>> entityHandlers;
    private final Reference2ObjectOpenHashMap<Block, BaseBlockHandler> handlersByBlock;

    protected ColorizeEventHandler(@NotNull ColorizeConfig config) {
        INSTANCE = this;

        this.blockHandlers = ColorizeHandlers.blocks(config);
        this.entityHandlers = ColorizeHandlers.entities(config);

        this.handlersByBlock = new Reference2ObjectOpenHashMap<>();
        for (var handler : this.blockHandlers) {
            for (var block : handler.getMappings().blocks()) {
                var previous = this.handlersByBlock.put(block, handler);
                if (previous != null && previous != handler) {
                    throw new IllegalStateException("Block " + block + " is registered in more than one handler");
                }
            }
        }
        this.handlersByBlock.trim();
    }

    public boolean handle(@NotNull Player player, @NotNull Level level, @NotNull InteractionHand hand, @NotNull BlockPos pos) {
        if (this.isServerOnly() && level.isClientSide() || !player.mayBuild()) {
            return false;
        }

        var stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return false;
        }

        var state = level.getBlockState(pos);
        var handler = this.handlersByBlock.get(state.getBlock());
        return handler != null
                && handler.canHandle(player)
                && handler.handle(this, level, pos, state, stack, player);
    }

    public boolean handleEntity(@NotNull Player player, @NotNull Level level, @NotNull InteractionHand hand, @NotNull Entity entity) {
        if (this.isServerOnly() && level.isClientSide() || player.isSpectator()) {
            return false;
        }

        var stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return false;
        }

        for (var handler : this.entityHandlers) {
            if (handler.canHandle(player) && handler.handle(this, level, entity, stack, player)) {
                return true;
            }
        }

        return false;
    }

    public @Nullable DyeColor getDyeColor(@NotNull ItemStack stack) {
        var dyeColor = stack.get(DataComponents.DYE);
        if (dyeColor != null) {
            return dyeColor;
        }

        for (var i = 0; i < DYE_COLORS.length; i++) {
            if (stack.is(DYE_TAGS.get(i))) {
                return DYE_COLORS[i];
            }
        }

        return null;
    }

    public @NotNull List<ItemStack> getColorItemStacks(@NotNull DyeColor color) {
        return IngredientUtils.getItemStacksInTag(DYE_TAGS.get(color.ordinal())).toList();
    }

    public @NotNull List<ColorizeRecipe> getRecipes() {
        var recipes = new ObjectArrayList<ColorizeRecipe>();
        for (var handler : this.blockHandlers) {
            handler.collectRecipes(this, recipes);
        }
        return recipes;
    }

    protected boolean isServerOnly() {
        return false;
    }
}
