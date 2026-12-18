package dev.vala.jetbrains.wtk;

import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.ConfigurationTypeBase;
import com.intellij.execution.configurations.ConfigurationTypeUtil;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.openapi.components.BaseState;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.NotNullLazyValue;
import dev.vala.jetbrains.language.ValaIcons;
import org.jetbrains.annotations.NotNull;

public final class WtkRunConfigurationType extends ConfigurationTypeBase {

    static final String ID = "WtkRunConfiguration";

    WtkRunConfigurationType() {
        super(ID, "WTK", "Build or run a WTK program", NotNullLazyValue.createValue(() -> ValaIcons.FILE));
        addFactory(new Factory(this));
    }

    static ConfigurationFactory factory() {
        return ConfigurationTypeUtil.findConfigurationType(WtkRunConfigurationType.class).getConfigurationFactories()[0];
    }

    private static final class Factory extends ConfigurationFactory {

        Factory(WtkRunConfigurationType type) {
            super(type);
        }

        @Override
        public @NotNull String getId() {
            return ID;
        }

        @Override
        public @NotNull RunConfiguration createTemplateConfiguration(@NotNull Project project) {
            return new WtkRunConfiguration(project, this, "WTK");
        }

        @Override
        public Class<? extends BaseState> getOptionsClass() {
            return WtkRunConfigurationOptions.class;
        }
    }
}
