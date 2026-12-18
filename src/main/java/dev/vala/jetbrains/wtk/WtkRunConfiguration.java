package dev.vala.jetbrains.wtk;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.Executor;
import com.intellij.execution.configurations.CommandLineState;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.configurations.LocatableConfigurationBase;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.execution.configurations.RunProfileState;
import com.intellij.execution.configurations.RuntimeConfigurationError;
import com.intellij.execution.configurations.RuntimeConfigurationException;
import com.intellij.execution.process.KillableColoredProcessHandler;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.execution.process.ProcessTerminatedListener;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.openapi.options.SettingsEditor;
import com.intellij.openapi.project.Project;
import com.intellij.util.execution.ParametersListUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;

/**
 * Runs one of the wtk commands in a program's directory.
 */
public class WtkRunConfiguration extends LocatableConfigurationBase<WtkRunConfigurationOptions> {

    protected WtkRunConfiguration(@NotNull Project project, @NotNull ConfigurationFactory factory, @Nullable String name) {
        super(project, factory, name);
    }

    @Override
    public @NotNull WtkRunConfigurationOptions getOptions() {
        return (WtkRunConfigurationOptions) super.getOptions();
    }

    /**
     * Returns the program's directory: the given one, which may be relative to the project, or the project's.
     */
    public @Nullable Path getProgramDirectory() {
        String base = getProject().getBasePath();
        String given = getOptions().getDirectory().trim();
        if (base == null) {
            return given.isEmpty() ? null : Path.of(given);
        }
        return Path.of(base).resolve(given).normalize();
    }

    public void setProgramDirectory(@NotNull Path directory) {
        String base = getProject().getBasePath();
        boolean inside = base != null && directory.startsWith(Path.of(base));
        getOptions().setDirectory(inside ? Path.of(base).relativize(directory).toString() : directory.toString());
    }

    private @Nullable String getProgramName(Path directory) {
        String given = getOptions().getProgram().trim();
        return given.isEmpty() ? WtkProject.findProgram(directory) : given;
    }

    @Override
    public String suggestedName() {
        Path directory = getProgramDirectory();
        Path name = directory == null ? null : directory.getFileName();
        return name == null ? null : getOptions().getCommand() + " " + name;
    }

    @Override
    public @NotNull SettingsEditor<? extends RunConfiguration> getConfigurationEditor() {
        return new WtkSettingsEditor(getProject());
    }

    @Override
    public void checkConfiguration() throws RuntimeConfigurationException {
        Path directory = getProgramDirectory();
        if (directory == null || !directory.resolve("meson.build").toFile().isFile()) {
            throw new RuntimeConfigurationError("The program's directory has no meson.build");
        }
        if (getOptions().getCommand().runsProgram() && getProgramName(directory) == null) {
            throw new RuntimeConfigurationError("meson.build names no program; enter its name");
        }
    }

    GeneralCommandLine buildCommandLine() throws ExecutionException {
        try {
            checkConfiguration();
        } catch (RuntimeConfigurationException e) {
            throw new ExecutionException(e.getLocalizedMessage(), e);
        }
        Path directory = getProgramDirectory();
        WtkCommand command = getOptions().getCommand();
        String program = command.runsProgram() ? getProgramName(directory) : "";
        List<String> arguments = command.runsProgram() ? ParametersListUtil.parse(getOptions().getArguments()) : List.of();

        List<String> line = command.commandLine(WtkTool.find(), program, arguments);
        GeneralCommandLine commandLine = WtkTool.command(line.get(0), directory.toString());
        commandLine.addParameters(line.subList(1, line.size()));
        return commandLine;
    }

    @Override
    public @NotNull RunProfileState getState(@NotNull Executor executor, @NotNull ExecutionEnvironment environment) {
        CommandLineState state = new CommandLineState(environment) {
            @Override
            protected @NotNull ProcessHandler startProcess() throws ExecutionException {
                ProcessHandler handler = new KillableColoredProcessHandler(buildCommandLine());
                ProcessTerminatedListener.attach(handler);
                return handler;
            }
        };
        Path directory = getProgramDirectory();
        if (directory != null) {
            state.addConsoleFilters(new ValaMessageFilter(getProject(), directory));
        }
        return state;
    }
}
