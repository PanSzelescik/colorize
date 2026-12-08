package pl.panszelescik.colorize.common.api.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.BaseBlockHandler;
import pl.panszelescik.colorize.common.api.BlockMappings;
import pl.panszelescik.colorize.common.api.ColorizeConfig;

import java.util.Optional;

public class BlockEntityHandler extends BaseBlockHandler {

    public BlockEntityHandler(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Optional<Holder<SoundEvent>> sound, @NotNull BlockMappings mappings) {
        super(config, key, sound, mappings);
    }

    public BlockEntityHandler(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Optional<Holder<SoundEvent>> sound, @NotNull BlockMappings mappings, boolean showRecipes) {
        super(config, key, sound, mappings, showRecipes);
    }

    @Override
    protected boolean replace(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull BlockState newState, @NotNull Player player) {
        var blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) {
            return false;
        }

        var components = blockEntity.collectComponents();
        if (!super.replace(level, pos, state, newState, player)) {
            return false;
        }

        var newBlockEntity = level.getBlockEntity(pos);
        if (newBlockEntity != null) {
            newBlockEntity.applyComponents(components, DataComponentPatch.EMPTY);
            newBlockEntity.setChanged();
        }

        return true;
    }
}
