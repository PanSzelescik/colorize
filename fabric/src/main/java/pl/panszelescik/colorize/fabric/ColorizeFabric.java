package pl.panszelescik.colorize.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.config.BasicConfig;

import java.io.IOException;
import java.io.UncheckedIOException;

public class ColorizeFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        var handler = new ColorizeFabricHandler(loadConfig());

        UseBlockCallback.EVENT.register((player, level, hand, hitResult)
                -> handler.handle(player, level, hand, hitResult.getBlockPos()) ? InteractionResult.SUCCESS : InteractionResult.PASS);

        UseEntityCallback.EVENT.register((player, level, hand, entity, _)
                -> handler.handleEntity(player, level, hand, entity) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }

    private static @NotNull BasicConfig loadConfig() {
        try {
            return new BasicConfig(FabricLoader.getInstance().getConfigDir().toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
