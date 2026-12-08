package pl.panszelescik.colorize.common.api;

import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.handler.*;
import pl.panszelescik.colorize.common.handler.moss.*;
import pl.panszelescik.colorize.common.recipes.ColorizeRecipe;

import java.util.List;
import java.util.Optional;

public abstract class ColorizeEventHandler {

    public static ColorizeEventHandler INSTANCE;
    public static ColorizeConfig CONFIG;
    private final ObjectImmutableList<BaseBlockHandler> handlers;
    private final ObjectImmutableList<BaseEntityHandler<?>> entityHandlers;

    public ColorizeEventHandler(@NotNull ColorizeConfig config) {
        INSTANCE = this;
        CONFIG = config;

        this.handlers = ObjectImmutableList.of(
                new BannerBlockHandler(),
                new BedBlockHandler(),
                new CandleBlockHandler(),
                new CandleCakeBlockHandler(),
                new CarpetBlockHandler(),
                new ConcreteBlockHandler(),
                new ConcretePowderBlockHandler(),
                new GlazedTerracottaBlockHandler(),
                new ShulkerBoxHandler(),
                new StainedGlassBlockHandler(),
                new StainedGlassPaneBlockHandler(),
                new TerracottaBlockHandler(),
                new WallBannerBlockHandler(),
                new WoolBlockHandler(),
                new WoolSlabBlockHandler(),
                new WoolStairsBlockHandler(),

                new MossyCobblestoneHandler(),
                new MossyCobblestoneSlabHandler(),
                new MossyCobblestoneStairsHandler(),
                new MossyCobblestoneWallHandler(),
                new MossyStoneBricksHandler(),
                new MossyStoneBrickSlabHandler(),
                new MossyStoneBrickStairsHandler(),
                new MossyStoneBrickWallHandler()
        );

        this.entityHandlers = ObjectImmutableList.of(
                new CushionEntityHandler()
        );
    }

    public boolean handle(@NotNull Player player, @NotNull Level level, @NotNull InteractionHand hand, @NotNull BlockPos pos) {
        if (this.isForge() && level.isClientSide()) {
            return false;
        }

        var stack = player.getItemInHand(hand);
        var state = level.getBlockState(pos);
        for (var handler : handlers) {
            if (handler.canHandle(player) && handler.handle(level, pos, state, stack, player)) {
                return true;
            }
        }

        return false;
    }

    public boolean handleEntity(@NotNull Player player, @NotNull Level level, @NotNull InteractionHand hand, @NotNull Entity entity) {
        if (this.isForge() && level.isClientSide()) {
            return false;
        }

        var stack = player.getItemInHand(hand);
        for (var handler : entityHandlers) {
            if (handler.canHandle(player) && handler.handle(level, entity, stack, player)) {
                return true;
            }
        }

        return false;
    }

    protected @NotNull Optional<Colors> getDyeColor(@NotNull ItemStack stack) {
        var dyeColor = stack.get(DataComponents.DYE);
        if (dyeColor != null) {
            return Optional.of(Colors.getByDyeColor(dyeColor));
        }
        return Optional.empty();
    }

    public abstract @NotNull List<ItemStack> getColorItemStacks(@NotNull Colors color);

    public @NotNull List<ColorizeRecipe> getRecipes() {
        return this.handlers
                .stream()
                .flatMap(BaseBlockHandler::getRecipes)
                .collect(ObjectImmutableList.toList());
    }

    public boolean isForge() {
        return false;
    }
}
