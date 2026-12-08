package pl.panszelescik.colorize.common.api;

import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

public abstract class BaseEntityHandler<T extends Entity> extends BaseHandler {

    private final Class<T> entityClass;

    protected BaseEntityHandler(@NotNull String key, @NotNull Class<T> entityClass) {
        super(key);
        this.entityClass = entityClass;
    }

    protected abstract @NotNull DyeColor getColor(@NotNull T entity);

    protected abstract void setColor(@NotNull T entity, @NotNull DyeColor color);

    public boolean handle(@NotNull Level level, @NotNull Entity entity, @NotNull ItemStack stack, @NotNull Player player) {
        if (!this.entityClass.isInstance(entity)) {
            return false;
        }
        var typed = this.entityClass.cast(entity);

        var newColor = ColorizeEventHandler.INSTANCE.getDyeColor(stack)
                .map(Colors::getDyeColor)
                .orElse(null);
        if (newColor == null || newColor == this.getColor(typed)) {
            return false;
        }

        this.setColor(typed, newColor);
        level.gameEvent(player, GameEvent.ENTITY_INTERACT, entity.position());
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

        this.onColorized(level, stack, entity.getX(), entity.getY(), entity.getZ());
        return true;
    }
}
