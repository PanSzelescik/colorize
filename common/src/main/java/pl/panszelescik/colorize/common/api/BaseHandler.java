package pl.panszelescik.colorize.common.api;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class BaseHandler {

    private final ColorizeConfig config;
    private final String handlerKey;
    private final String sneakingKey;
    private final String consumeKey;
    private final @Nullable Holder<SoundEvent> sound;

    protected BaseHandler(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Optional<Holder<SoundEvent>> sound) {
        this.config = config;
        this.handlerKey = "handlers." + key;
        this.sneakingKey = "sneaking." + key;
        this.consumeKey = "consume." + key;
        this.sound = sound.orElse(null);
    }

    public boolean isEnabled() {
        return this.config.getBoolean(this.handlerKey);
    }

    public boolean requireSneaking() {
        return this.config.getBoolean(this.sneakingKey);
    }

    public boolean consumeItem() {
        return this.config.getBoolean(this.consumeKey);
    }

    public boolean canHandle(@NotNull Player player) {
        return this.isEnabled() && (!this.requireSneaking() || player.isShiftKeyDown());
    }

    protected void onColorized(@NotNull Level level, @NotNull ItemStack stack, @NotNull Player player, double x, double y, double z) {
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

        if (this.consumeItem()) {
            stack.consume(1, player);
        }

        if (this.sound != null && !level.isClientSide()) {
            level.playSound(null, x, y, z, this.sound, SoundSource.BLOCKS, 1f, 1f);
        }
    }
}
