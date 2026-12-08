package pl.panszelescik.colorize.common.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.BaseBlockHandler;
import pl.panszelescik.colorize.common.api.BlockMappings;
import pl.panszelescik.colorize.common.api.ColorizeConfig;

public class BedBlockHandler extends BaseBlockHandler {

    private static final int FLAGS = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE;

    public BedBlockHandler(@NotNull ColorizeConfig config) {
        super(config, "bed", SoundEvents.WOOL.hitSound(), BlockMappings.builder().colors(Blocks.BED).build());
    }

    @Override
    protected boolean replace(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull BlockState newState, @NotNull Player player) {
        var facing = state.getValue(BedBlock.FACING);
        var otherPos = pos.relative(state.getValue(BedBlock.PART) == BedPart.FOOT ? facing : facing.getOpposite());
        var otherState = level.getBlockState(otherPos);
        if (!otherState.is(state.getBlock())) {
            return false;
        }

        level.setBlock(otherPos, newState.getBlock().withPropertiesOf(otherState), FLAGS);
        level.setBlock(pos, newState, FLAGS);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, otherPos);
        return true;
    }
}
