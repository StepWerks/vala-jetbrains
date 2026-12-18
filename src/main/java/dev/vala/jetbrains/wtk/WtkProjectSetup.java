package dev.vala.jetbrains.wtk;

import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

/**
 * Gives a project that is a WTK program a run configuration and selects it. This happens once
 * for each project, so that it does not come back after being deleted.
 */
public final class WtkProjectSetup implements ProjectActivity {

    private static final String DONE = "dev.vala.jetbrains.wtk.runConfigurationCreated";

    @Override
    public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> continuation) {
        String base = project.getBasePath();
        if (base != null && WtkProject.isProgramDirectory(Path.of(base))) {
            ApplicationManager.getApplication().invokeLater(() -> createRunConfiguration(project), project.getDisposed());
        }
        return Unit.INSTANCE;
    }

    public static void createRunConfiguration(@NotNull Project project) {
        String base = project.getBasePath();
        PropertiesComponent properties = PropertiesComponent.getInstance(project);
        if (base == null || properties.getBoolean(DONE)) {
            return;
        }
        properties.setValue(DONE, true);

        RunManager manager = RunManager.getInstance(project);
        for (RunnerAndConfigurationSettings existing : manager.getAllSettings()) {
            if (existing.getConfiguration() instanceof WtkRunConfiguration) {
                return;
            }
        }
        RunnerAndConfigurationSettings settings = manager.createConfiguration("WTK", WtkRunConfigurationType.factory());
        WtkRunConfiguration configuration = (WtkRunConfiguration) settings.getConfiguration();
        configuration.getOptions().setCommand(WtkCommand.defaultFor(Path.of(base)));
        configuration.setGeneratedName();
        manager.addConfiguration(settings);
        manager.setSelectedConfiguration(settings);
    }
}
