package dev.vala.jetbrains.wtk;

import com.intellij.execution.actions.ConfigurationContext;
import com.intellij.execution.actions.LazyRunConfigurationProducer;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.openapi.util.Ref;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

/**
 * Offers to run the program that a file or directory belongs to, in its context menu.
 */
public class WtkRunConfigurationProducer extends LazyRunConfigurationProducer<WtkRunConfiguration> {

    @Override
    public @NotNull ConfigurationFactory getConfigurationFactory() {
        return WtkRunConfigurationType.factory();
    }

    @Override
    protected boolean setupConfigurationFromContext(@NotNull WtkRunConfiguration configuration,
                                                    @NotNull ConfigurationContext context,
                                                    @NotNull Ref<PsiElement> source) {
        Path directory = findDirectory(context);
        if (directory == null || WtkProject.findProgram(directory) == null) {
            return false;
        }
        configuration.setProgramDirectory(directory);
        configuration.getOptions().setCommand(WtkCommand.defaultFor(directory));
        configuration.setGeneratedName();
        return true;
    }

    @Override
    public boolean isConfigurationFromContext(@NotNull WtkRunConfiguration configuration, @NotNull ConfigurationContext context) {
        Path directory = findDirectory(context);
        return directory != null && directory.equals(configuration.getProgramDirectory())
            && configuration.getOptions().getCommand() == WtkCommand.defaultFor(directory);
    }

    private static @Nullable Path findDirectory(ConfigurationContext context) {
        return context.getLocation() == null ? null
            : WtkActions.findDirectory(context.getProject(), context.getLocation().getVirtualFile());
    }
}
