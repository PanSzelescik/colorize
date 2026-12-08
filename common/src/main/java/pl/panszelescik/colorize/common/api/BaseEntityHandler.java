package pl.panszelescik.colorize.common.api;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public abstract class BaseEntityHandler<T extends Entity> extends BaseHandler {

    private final Class<T> entityClass;

    protected BaseEntityHandler(@NotNull ColorizeConfig config, @NotNull String key, @NotNull Optional<Holder<SoundEvent>> sound, @NotNull Class<T> entityClass) {
        super(config, key, sound);
        this.entityClass = entityClass;
    }

    protected abstract @NotNull DyeColor getColor(@NotNull T entity);

    protected abstract void setColor(@NotNull T entity, @NotNull DyeColor color);

    public boolean handle(@NotNull ColorizeEventHandler events, @NotNull Level level, @NotNull Entity entity, @NotNull ItemStack stack, @NotNull Player player) {
        if (!this.entityClass.isInstance(entity)) {
            return false;
        }

        var typed = this.entityClass.cast(entity);
        var newColor = events.getDyeColor(stack);
        if (newColor == null || newColor == this.getColor(typed)) {
            return false;
        }

        this.setColor(typed, newColor);
        level.gameEvent(player, GameEvent.ENTITY_INTERACT, entity.position());

        this.onColorized(level, stack, player, entity.getX(), entity.getY(), entity.getZ());
        return true;
    }
}
