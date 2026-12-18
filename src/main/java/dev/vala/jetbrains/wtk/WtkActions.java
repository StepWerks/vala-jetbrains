package dev.vala.jetbrains.wtk;

import com.intellij.execution.ProgramRunnerUtil;
import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.execution.executors.DefaultRunExecutor;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

/**
 * The wtk commands as actions. They work on the program that the current file belongs to, or
 * else on the one in the project's directory.
 */
public final class WtkActions {

    private WtkActions() {
    }

    static @Nullable Path findDirectory(@NotNull Project project, @Nullable VirtualFile file) {
        if (project.getBasePath() == null) {
            return null;
        }
        Path base = Path.of(project.getBasePath());
        if (file != null && file.isInLocalFileSystem()) {
            Path directory = WtkProject.findDirectory(file.toNioPath(), base);
            if (directory != null) {
                return directory;
            }
        }
        return WtkProject.isProgramDirectory(base) ? base : null;
    }

    abstract static class Base extends DumbAwareAction {

        private final WtkCommand command;

        Base(WtkCommand command) {
            this.command = command;
        }

        @Override
        public @NotNull ActionUpdateThread getActionUpdateThread() {
            return ActionUpdateThread.BGT;
        }

        private static @Nullable Path findDirectory(AnActionEvent event) {
            Project project = event.getProject();
            return project == null ? null : WtkActions.findDirectory(project, event.getData(CommonDataKeys.VIRTUAL_FILE));
        }

        @Override
        public void update(@NotNull AnActionEvent event) {
            event.getPresentation().setEnabled(findDirectory(event) != null);
        }

        @Override
        public void actionPerformed(@NotNull AnActionEvent event) {
            Project project = event.getProject();
            Path directory = findDirectory(event);
            if (project == null || directory == null) {
                return;
            }
            FileDocumentManager.getInstance().saveAllDocuments();
            RunnerAndConfigurationSettings settings =
                RunManager.getInstance(project).createConfiguration("WTK", WtkRunConfigurationType.factory());
            WtkRunConfiguration configuration = (WtkRunConfiguration) settings.getConfiguration();
            configuration.setProgramDirectory(directory);
            configuration.getOptions().setCommand(command);
            configuration.setGeneratedName();
            ProgramRunnerUtil.executeConfiguration(settings, DefaultRunExecutor.getRunExecutorInstance());
        }
    }

    public static final class Run extends Base {
        public Run() {
            super(WtkCommand.RUN);
        }
    }

    public static final class RunNative extends Base {
        public RunNative() {
            super(WtkCommand.RUN_NATIVE);
        }
    }

    public static final class Open extends Base {
        public Open() {
            super(WtkCommand.OPEN);
        }
    }

    public static final class Serve extends Base {
        public Serve() {
            super(WtkCommand.SERVE);
        }
    }

    public static final class Build extends Base {
        public Build() {
            super(WtkCommand.BUILD);
        }
    }

    public static final class BuildNative extends Base {
        public BuildNative() {
            super(WtkCommand.BUILD_NATIVE);
        }
    }

    public static final class BuildRelease extends Base {
        public BuildRelease() {
            super(WtkCommand.BUILD_RELEASE);
        }
    }

    public static final class BuildReleaseNative extends Base {
        public BuildReleaseNative() {
            super(WtkCommand.BUILD_RELEASE_NATIVE);
        }
    }

    public static final class Clean extends Base {
        public Clean() {
            super(WtkCommand.CLEAN);
        }
    }
}
