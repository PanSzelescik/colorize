package pl.panszelescik.colorize.common.api;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.recipes.ColorizeRecipe;

import java.util.List;
import java.util.Optional;

public class BaseBlockHandler extends BaseHandler {

    private final BlockMappings mappings;
    private final boolean showRecipes;

    public BaseBlockHandler(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Optional<Holder<SoundEvent>> sound, @NotNull BlockMappings mappings) {
        this(config, key, sound, mappings, true);
    }

    public BaseBlockHandler(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Optional<Holder<SoundEvent>> sound, @NotNull BlockMappings mappings, boolean showRecipes) {
        super(config, key, sound);
        this.mappings = mappings;
        this.showRecipes = showRecipes;
    }

    public @NotNull BlockMappings getMappings() {
        return this.mappings;
    }

    public boolean handle(@NotNull ColorizeEventHandler events, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ItemStack stack, @NotNull Player player) {
        var newBlock = this.mappings.getTarget(stack, events);
        if (newBlock == null || state.is(newBlock)) {
            return false;
        }

        if (!this.replace(level, pos, state, newBlock.withPropertiesOf(state), player)) {
            return false;
        }

        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        this.onColorized(level, stack, player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        return true;
    }

    protected boolean replace(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull BlockState newState, @NotNull Player player) {
        return level.setBlockAndUpdate(pos, newState);
    }

    public void collectRecipes(@NotNull ColorizeEventHandler events, @NotNull List<ColorizeRecipe> out) {
        if (!this.showRecipes || !this.isEnabled()) {
            return;
        }

        var byColor = this.mappings.byColor();
        for (var color : DyeColor.values()) {
            var block = byColor.get(color);
            if (block != null) {
                out.add(this.createRecipe(events.getColorItemStacks(color), block));
            }
        }

        for (var entry : this.mappings.byItem().reference2ObjectEntrySet()) {
            out.add(this.createRecipe(List.of(new ItemStack(entry.getKey())), entry.getValue()));
        }
    }

    private @NotNull ColorizeRecipe createRecipe(@NotNull List<ItemStack> triggers, @NotNull Block result) {
        var blocks = this.mappings.blocks();
        var validBlocks = new ObjectArrayList<ItemStack>(blocks.size() - 1);
        for (var block : blocks) {
            if (block != result) {
                validBlocks.add(new ItemStack(block));
            }
        }

        return new ColorizeRecipe(validBlocks, triggers, new ItemStack(result), this.requireSneaking(), this.consumeItem());
    }
}
