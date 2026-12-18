package dev.vala.jetbrains.wtk;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the plugin needs to know about the meson.build of a WTK program.
 */
public final class WtkProject {

    private static final Pattern DEPENDENCY = Pattern.compile("\\bdependency\\s*\\([^)]*'wtk(-browser)?'");
    private static final Pattern EXECUTABLE = Pattern.compile("\\bexecutable\\s*\\(\\s*'([^']+)'");

    private WtkProject() {
    }

    /**
     * Returns the directory of the WTK program that a file belongs to, which is not outside the
     * given one, or null if it belongs to none.
     */
    public static @Nullable Path findDirectory(@NotNull Path file, @NotNull Path root) {
        for (Path path = file; path != null && path.startsWith(root); path = path.getParent()) {
            if (isProgramDirectory(path)) {
                return path;
            }
        }
        return null;
    }

    public static boolean isProgramDirectory(@NotNull Path directory) {
        String text = readBuildFile(directory);
        return text != null && DEPENDENCY.matcher(text).find();
    }

    /**
     * Returns the name of the first program in a directory's meson.build.
     */
    public static @Nullable String findProgram(@NotNull Path directory) {
        String text = readBuildFile(directory);
        if (text == null) {
            return null;
        }
        Matcher matcher = EXECUTABLE.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static @Nullable String readBuildFile(Path directory) {
        Path file = directory.resolve("meson.build");
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try {
            return Files.readString(file).replaceAll("(?m)^\\s*#.*$", "");
        } catch (IOException e) {
            return null;
        }
    }
}
