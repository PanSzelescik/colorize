package pl.panszelescik.colorize.common.handler;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.BaseEntityHandler;
import pl.panszelescik.colorize.common.api.ColorizeConfig;

public class CushionEntityHandler extends BaseEntityHandler<Cushion> {

    public CushionEntityHandler(@NotNull ColorizeConfig config) {
        super(config, "cushion", SoundEvents.WOOL.hitSound(), Cushion.class);
    }

    @Override
    protected @NotNull DyeColor getColor(@NotNull Cushion entity) {
        return entity.getColor();
    }

    @Override
    protected void setColor(@NotNull Cushion entity, @NotNull DyeColor color) {
        entity.setColor(color);
    }
}
