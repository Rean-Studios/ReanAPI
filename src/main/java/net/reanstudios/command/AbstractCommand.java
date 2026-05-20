package net.reanstudios.command;

import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public abstract class AbstractCommand {

    public void onCommand(final @NotNull CommandContext context) {
    }

    public @NotNull List<String> onTabComplete(final @NotNull CommandContext context) {
        return Collections.emptyList();
    }
}
