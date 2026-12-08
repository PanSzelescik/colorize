package pl.panszelescik.colorize.common.handler;

import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.BaseBlockHandler;
import pl.panszelescik.colorize.common.api.BaseEntityHandler;
import pl.panszelescik.colorize.common.api.BlockMappings;
import pl.panszelescik.colorize.common.api.ColorizeConfig;
import pl.panszelescik.colorize.common.api.handler.BlockEntityHandler;

public final class ColorizeHandlers {

    private ColorizeHandlers() {
    }

    public static @NotNull ObjectImmutableList<BaseBlockHandler> blocks(@NotNull ColorizeConfig config) {
        var stone = SoundEvents.STONE.hitSound();
        var wool = SoundEvents.WOOL.hitSound();
        var glass = SoundEvents.GLASS.hitSound();
        var candle = SoundEvents.CANDLE.hitSound();

        return ObjectImmutableList.of(
                new BlockEntityHandler(config, "banner", wool, colors(Blocks.BANNER)),
                new BlockEntityHandler(config, "banner", wool, colors(Blocks.WALL_BANNER), false),
                new BedBlockHandler(config),
                new BaseBlockHandler(config, "candle", candle, BlockMappings.builder().source(Blocks.CANDLE).colors(Blocks.DYED_CANDLE).build()),
                new BaseBlockHandler(config, "candle", candle, BlockMappings.builder().source(Blocks.CANDLE_CAKE).colors(Blocks.DYED_CANDLE_CAKE).build(), false),
                new BaseBlockHandler(config, "carpet", wool, colors(Blocks.CARPET)),
                new BaseBlockHandler(config, "concrete", stone, colors(Blocks.CONCRETE)),
                new BaseBlockHandler(config, "concretePowder", stone, colors(Blocks.CONCRETE_POWDER)),
                new BaseBlockHandler(config, "glazedTerracotta", stone, colors(Blocks.GLAZED_TERRACOTTA)),
                new BlockEntityHandler(config, "shulkerBox", stone, BlockMappings.builder().source(Blocks.SHULKER_BOX).colors(Blocks.DYED_SHULKER_BOX).build()),
                new BaseBlockHandler(config, "stainedGlass", glass, BlockMappings.builder()
                        .source(Blocks.GLASS)
                        .colors(Blocks.STAINED_GLASS)
                        .item(Items.AMETHYST_SHARD, Blocks.TINTED_GLASS)
                        .build()),
                new BaseBlockHandler(config, "stainedGlassPane", glass, BlockMappings.builder().source(Blocks.GLASS_PANE).colors(Blocks.STAINED_GLASS_PANE).build()),
                new BaseBlockHandler(config, "terracotta", stone, BlockMappings.builder().source(Blocks.TERRACOTTA).colors(Blocks.DYED_TERRACOTTA).build()),
                new BaseBlockHandler(config, "wool", wool, colors(Blocks.WOOL)),
                new BaseBlockHandler(config, "woolSlab", wool, colors(Blocks.WOOL_SLAB)),
                new BaseBlockHandler(config, "woolStairs", wool, colors(Blocks.WOOL_STAIRS)),

                mossy(config, "mossyCobblestone", Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE),
                mossy(config, "mossyCobblestoneSlab", Blocks.COBBLESTONE_SLAB, Blocks.MOSSY_COBBLESTONE_SLAB),
                mossy(config, "mossyCobblestoneStairs", Blocks.COBBLESTONE_STAIRS, Blocks.MOSSY_COBBLESTONE_STAIRS),
                mossy(config, "mossyCobblestoneWall", Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE_WALL),
                mossy(config, "mossyStoneBricks", Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS),
                mossy(config, "mossyStoneBrickSlab", Blocks.STONE_BRICK_SLAB, Blocks.MOSSY_STONE_BRICK_SLAB),
                mossy(config, "mossyStoneBrickStairs", Blocks.STONE_BRICK_STAIRS, Blocks.MOSSY_STONE_BRICK_STAIRS),
                mossy(config, "mossyStoneBrickWall", Blocks.STONE_BRICK_WALL, Blocks.MOSSY_STONE_BRICK_WALL)
        );
    }

    public static @NotNull ObjectImmutableList<BaseEntityHandler<?>> entities(@NotNull ColorizeConfig config) {
        return ObjectImmutableList.of(
                new CushionEntityHandler(config)
        );
    }

    private static @NotNull BlockMappings colors(@NotNull ColorCollection<Block> collection) {
        return BlockMappings.builder().colors(collection).build();
    }

    private static @NotNull BaseBlockHandler mossy(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Block plain, @NotNull Block mossy) {
        return new BaseBlockHandler(config, key, SoundEvents.VINE.hitSound(), BlockMappings.builder().source(plain).item(Items.VINE, mossy).build());
    }
}
