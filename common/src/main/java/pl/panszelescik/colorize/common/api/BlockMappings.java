package pl.panszelescik.colorize.common.api;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class BlockMappings {

    private final ObjectImmutableList<Block> blocks;
    private final Reference2ObjectMap<DyeColor, Block> byColor;
    private final Reference2ObjectMap<Item, Block> byItem;

    private BlockMappings(@NotNull Builder builder) {
        this.blocks = new ObjectImmutableList<>(builder.blocks);
        this.byColor = Reference2ObjectMaps.unmodifiable(new Reference2ObjectOpenHashMap<>(builder.byColor));
        this.byItem = Reference2ObjectMaps.unmodifiable(new Reference2ObjectOpenHashMap<>(builder.byItem));
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull ObjectImmutableList<Block> blocks() {
        return this.blocks;
    }

    public @NotNull Reference2ObjectMap<DyeColor, Block> byColor() {
        return this.byColor;
    }

    public @NotNull Reference2ObjectMap<Item, Block> byItem() {
        return this.byItem;
    }

    public @Nullable Block getTarget(@NotNull ItemStack stack, @NotNull ColorizeEventHandler events) {
        var block = this.byItem.get(stack.getItem());
        if (block != null || this.byColor.isEmpty()) {
            return block;
        }

        var color = events.getDyeColor(stack);
        return color != null ? this.byColor.get(color) : null;
    }

    public static final class Builder {

        private final ObjectArrayList<Block> blocks = new ObjectArrayList<>();
        private final Reference2ObjectOpenHashMap<DyeColor, Block> byColor = new Reference2ObjectOpenHashMap<>();
        private final Reference2ObjectOpenHashMap<Item, Block> byItem = new Reference2ObjectOpenHashMap<>();

        private Builder() {
        }

        public @NotNull Builder source(@NotNull Block block) {
            this.blocks.add(block);
            return this;
        }

        public @NotNull Builder colors(@NotNull ColorCollection<Block> collection) {
            for (var color : DyeColor.values()) {
                var block = collection.pick(color);
                this.blocks.add(block);
                this.byColor.put(color, block);
            }
            return this;
        }

        public @NotNull Builder item(@NotNull Item item, @NotNull Block block) {
            this.blocks.add(block);
            this.byItem.put(item, block);
            return this;
        }

        public @NotNull BlockMappings build() {
            return new BlockMappings(this);
        }
    }
}
