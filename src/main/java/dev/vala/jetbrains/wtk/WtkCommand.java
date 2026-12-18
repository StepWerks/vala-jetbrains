package dev.vala.jetbrains.wtk;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * What a run configuration can do. Programs are built before they run.
 */
public enum WtkCommand {
    OPEN("Open in browser"),
    RUN("Run"),
    RUN_NATIVE("Run native"),
    SERVE("Serve"),
    BUILD("Build"),
    BUILD_NATIVE("Build with native"),
    BUILD_RELEASE("Build release"),
    BUILD_RELEASE_NATIVE("Build release with native"),
    CLEAN("Clean");

    // The directory is the working directory, so that no name has to be quoted.
    private static final String BUILD_AND_RUN = "\"$0\" build && program=$1 && shift && exec \"$0\" run \"$program\" \"$@\"";
    private static final String BUILD_AND_RUN_NATIVE = "\"$0\" build --native && program=$1 && shift && exec \"$program\" \"$@\"";

    private final String title;

    WtkCommand(String title) {
        this.title = title;
    }

    /**
     * Returns what running the program in a directory means unless something else is chosen:
     * opening its page, or running it in the terminal if it has none.
     */
    public static @NotNull WtkCommand defaultFor(@NotNull Path directory) {
        return Files.exists(directory.resolve("index.html")) ? OPEN : RUN;
    }

    /**
     * Whether it runs a program, which takes arguments.
     */
    public boolean runsProgram() {
        return this == RUN || this == RUN_NATIVE;
    }

    /**
     * Returns the command line.
     *
     * @param tool      the path of the wtk command
     * @param program   the program's name, which matters only to commands that run it
     * @param arguments options and arguments for what "wtk run" or the native program gets
     */
    public @NotNull List<String> commandLine(@NotNull String tool, @NotNull String program, @NotNull List<String> arguments) {
        List<String> line = switch (this) {
            case RUN -> List.of("/bin/sh", "-c", BUILD_AND_RUN, tool, "build/Debug/" + program + ".wasm");
            case RUN_NATIVE -> List.of("/bin/sh", "-c", BUILD_AND_RUN_NATIVE, tool, "build/Debug/" + program);
            case OPEN -> List.of(tool, "open");
            case SERVE -> List.of(tool, "serve");
            case BUILD -> List.of(tool, "build");
            case BUILD_NATIVE -> List.of(tool, "build", "--native");
            case BUILD_RELEASE -> List.of(tool, "build", "release");
            case BUILD_RELEASE_NATIVE -> List.of(tool, "build", "release", "--native");
            case CLEAN -> List.of(tool, "clean");
        };
        List<String> result = new ArrayList<>(line);
        result.addAll(arguments);
        return result;
    }

    @Override
    public String toString() {
        return title;
    }
}
