package dev.vala.jetbrains.wtk;

import com.intellij.execution.filters.Filter;
import com.intellij.execution.filters.OpenFileHyperlinkInfo;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Makes the places in valac's messages links, such as "../../src/Main.vala:4.13-4.16: error: ...".
 */
final class ValaMessageFilter implements Filter {

    static final Pattern PLACE = Pattern.compile("^(\\S.*?\\.(?:vala|vapi)):(\\d+)\\.(\\d+)(?:-\\d+\\.\\d+)?:");

    private final Project project;
    private final Path directory;

    ValaMessageFilter(Project project, Path directory) {
        this.project = project;
        this.directory = directory;
    }

    @Override
    public @Nullable Result applyFilter(@NotNull String line, int entireLength) {
        Matcher matcher = PLACE.matcher(line);
        if (!matcher.find()) {
            return null;
        }
        VirtualFile file = LocalFileSystem.getInstance().findFileByNioFile(resolve(directory, matcher.group(1)));
        if (file == null) {
            return null;
        }
        int start = entireLength - line.length();
        int row = Integer.parseInt(matcher.group(2)) - 1;
        int column = Integer.parseInt(matcher.group(3)) - 1;
        return new Result(start, start + matcher.end() - 1, new OpenFileHyperlinkInfo(project, file, row, column));
    }

    /**
     * Names are relative to a directory within "build", such as "build/.debug".
     */
    static Path resolve(Path directory, String name) {
        return directory.resolve(name.replaceFirst("^(\\.\\./)+", "")).normalize();
    }
}
