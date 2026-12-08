package pl.panszelescik.colorize.neoforge;

import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.ColorizeEventHandler;
import pl.panszelescik.colorize.common.api.ColorizeConfig;

public class ColorizeNeoForgeHandler extends ColorizeEventHandler {

    public ColorizeNeoForgeHandler(@NotNull ColorizeConfig config) {
        super(config);
    }

    @Override
    protected boolean isServerOnly() {
        return true;
    }
}
