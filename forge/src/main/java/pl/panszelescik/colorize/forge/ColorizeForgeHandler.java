package pl.panszelescik.colorize.forge;

import org.jetbrains.annotations.NotNull;
import pl.panszelescik.colorize.common.api.ColorizeEventHandler;
import pl.panszelescik.colorize.common.api.ColorizeConfig;

public class ColorizeForgeHandler extends ColorizeEventHandler {

    public ColorizeForgeHandler(@NotNull ColorizeConfig config) {
        super(config);
    }

    @Override
    protected boolean isServerOnly() {
        return true;
    }
}
