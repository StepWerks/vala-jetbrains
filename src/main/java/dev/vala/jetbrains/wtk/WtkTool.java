package dev.vala.jetbrains.wtk;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.configurations.PathEnvironmentVariableUtil;
import com.intellij.util.EnvironmentUtil;
import com.intellij.util.SystemProperties;
import dev.vala.jetbrains.settings.PluginSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Finds the programs that the plugin runs, and gives them the environment they need.
 */
public final class WtkTool {

    private static final String XDG_DATA_DIRS = "XDG_DATA_DIRS";
    private static final String PKG_CONFIG_PATH = "PKG_CONFIG_PATH";

    private WtkTool() {
    }

    /**
     * Returns the path of the wtk command: the one from the settings, or else the one on the
     * PATH or in the usual places. An IDE that was started from the desktop may have a short PATH.
     */
    public static @NotNull String find() {
        PluginSettings.State state = PluginSettings.getInstance().getState();
        return findProgram("wtk", state == null ? "" : state.wtkPath);
    }

    public static @NotNull String findLanguageServer() {
        PluginSettings.State state = PluginSettings.getInstance().getState();
        return findProgram("vala-language-server", state == null ? "" : state.lspServerPath);
    }

    static @NotNull String findProgram(@NotNull String name, @Nullable String configured) {
        if (configured != null && !configured.isBlank() && new File(configured).canExecute()) {
            return configured;
        }
        File found = PathEnvironmentVariableUtil.findInPath(name);
        if (found != null) {
            return found.getPath();
        }
        for (String directory : List.of(localPrefix() + "/bin", "/opt/homebrew/bin", "/usr/local/bin", "/usr/bin")) {
            File file = new File(directory, name);
            if (file.canExecute()) {
                return file.getPath();
            }
        }
        return configured == null || configured.isBlank() ? name : configured;
    }

    /**
     * Returns the directory that WTK is installed in: the one with the wtk command's "bin", or ~/.local.
     */
    static @NotNull Path prefix() {
        Path bin = Path.of(find()).toAbsolutePath().getParent();
        if (bin != null && bin.getParent() != null && Files.isDirectory(bin.getParent().resolve("share/wtk"))) {
            return bin.getParent();
        }
        return Path.of(localPrefix());
    }

    private static String localPrefix() {
        return SystemProperties.getUserHome() + "/.local";
    }

    /**
     * Creates a command for the language server, in whose environment dependency('wtk') is the
     * installed WTK rather than missing.
     */
    public static @NotNull GeneralCommandLine languageServerCommand(@Nullable String directory) {
        GeneralCommandLine command = command(findLanguageServer(), directory);
        Path prefix = prefix();
        prepend(command, PKG_CONFIG_PATH, prefix.resolve("lib/wtk/native").toString(), "");
        // For wtk.vapi. Setting this replaces the default, so that has to be added.
        prepend(command, XDG_DATA_DIRS, prefix.resolve("share").toString(), "/usr/local/share:/usr/share");
        return command;
    }

    static @NotNull GeneralCommandLine command(@NotNull String program, @Nullable String directory) {
        GeneralCommandLine command = new GeneralCommandLine(program)
            .withCharset(StandardCharsets.UTF_8)
            .withParentEnvironmentType(GeneralCommandLine.ParentEnvironmentType.CONSOLE);
        if (directory != null) {
            command.withWorkDirectory(directory);
        }
        // These run muon, Ninja and valac, which are next to each other in most installations.
        String path = EnvironmentUtil.getValue("PATH");
        StringBuilder all = new StringBuilder(path == null ? "/usr/bin:/bin" : path);
        for (String extra : List.of(localPrefix() + "/bin", "/opt/homebrew/bin", "/usr/local/bin")) {
            if (!(":" + all + ":").contains(":" + extra + ":") && new File(extra).isDirectory()) {
                all.append(':').append(extra);
            }
        }
        command.withEnvironment("PATH", all.toString());
        return command;
    }

    private static void prepend(GeneralCommandLine command, String variable, String value, String fallback) {
        String before = EnvironmentUtil.getValue(variable);
        if (before == null || before.isEmpty()) {
            before = fallback;
        }
        command.withEnvironment(variable, before.isEmpty() ? value : value + ":" + before);
    }
}
