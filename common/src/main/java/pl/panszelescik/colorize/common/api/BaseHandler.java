package pl.panszelescik.colorize.common.api;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;


public abstract class BaseHandler {

    private final String key;

    protected BaseHandler(@NotNull String key) {
        this.key = key;
    }

    protected boolean isDisabled() {
        return !ColorizeEventHandler.CONFIG.getBoolean("handlers." + key);
    }

    protected boolean requireSneaking() {
        return ColorizeEventHandler.CONFIG.getBoolean("sneaking." + key);
    }

    protected boolean consumeItem() {
        return ColorizeEventHandler.CONFIG.getBoolean("consume." + key);
    }

    protected @NotNull Optional<Holder<SoundEvent>> getSound() {
        return SoundEvents.STONE.hitSound();
    }

    protected boolean canHandle(@NotNull Player player) {
        return !this.isDisabled() && (!this.requireSneaking() || player.isShiftKeyDown());
    }

    protected void onColorized(@NotNull Level level, @NotNull ItemStack stack, double x, double y, double z) {
        if (this.consumeItem()) {
            stack.shrink(1);
        }
        if (!level.isClientSide()) {
            this.getSound().ifPresent(sound -> level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, 1f, 1f));
        }
    }
}
