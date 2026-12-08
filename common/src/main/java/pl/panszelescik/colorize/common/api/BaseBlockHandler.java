package pl.panszelescik.colorize.common.api;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.recipes.ColorizeRecipe;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public abstract class BaseBlockHandler extends BaseHandler {

    private final Object2ObjectMap<RightClicker, Block> blocks;

    protected BaseBlockHandler(@NotNull String key, @NotNull Object2ObjectMap<RightClicker, Block> blocks) {
        super(key);
        this.blocks = blocks;
    }

    protected @NotNull Optional<Block> getOldBlock(@NotNull BlockState state) {
        var block = state.getBlock();
        return this.blocks.containsValue(block) ? Optional.of(block) : Optional.empty();
    }

    protected @NotNull Optional<Block> getNewBlock(@NotNull ItemStack stack) {
        return this.blocks
                .object2ObjectEntrySet()
                .stream()
                .filter(e -> e.getKey().canUse(stack))
                .findFirst()
                .map(Map.Entry::getValue);
    }

    public boolean handle(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ItemStack stack, @NotNull Player player) {
        var oldBlock = this.getOldBlock(state);
        if (oldBlock.isEmpty()) {
            return false;
        }

        var newBlock = this.getNewBlock(stack);
        if (newBlock.isEmpty()) {
            return false;
        }

        if (oldBlock.equals(newBlock)) {
            return false;
        }

        var result = this.replace(level, pos, state, stack, newBlock.get().withPropertiesOf(state), player);
        if (result) {
            this.onColorized(level, stack, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        }

        return result;
    }

    protected boolean replace(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ItemStack stack, @NotNull BlockState newState, @NotNull Player player) {
        level.setBlockAndUpdate(pos, newState);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

        return true;
    }

    public @NotNull Stream<ColorizeRecipe> getRecipes() {
        return this.isDisabled() ? Stream.empty() : this.blocks
                .object2ObjectEntrySet()
                .stream()
                .filter(e -> !e.getKey().isEmpty())
                .map(entry -> {
                    var block = entry.getValue();
                    var result = new ItemStack(block);
                    var item = entry.getKey().asStackList();
                    var validBlocks = this.blocks
                            .object2ObjectEntrySet()
                            .stream()
                            .filter(e -> e.getValue() != block)
                            .map(Map.Entry::getValue)
                            .map(ItemStack::new)
                            .toList();

                    return new ColorizeRecipe(validBlocks, item, result, this.requireSneaking(), this.consumeItem());
                });
    }
}
