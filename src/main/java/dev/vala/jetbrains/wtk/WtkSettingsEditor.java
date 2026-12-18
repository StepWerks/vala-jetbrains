package dev.vala.jetbrains.wtk;

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.options.SettingsEditor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.TextFieldWithBrowseButton;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class WtkSettingsEditor extends SettingsEditor<WtkRunConfiguration> {

    private final ComboBox<WtkCommand> command = new ComboBox<>(WtkCommand.values());
    private final TextFieldWithBrowseButton directory = new TextFieldWithBrowseButton();
    private final JBTextField program = new JBTextField();
    private final JBTextField arguments = new JBTextField();
    private final JPanel panel;

    public WtkSettingsEditor(@NotNull Project project) {
        directory.addBrowseFolderListener(project, FileChooserDescriptorFactory.createSingleFolderDescriptor());
        program.getEmptyText().setText("The first one in meson.build");
        arguments.getEmptyText().setText("Such as --net --dir data");
        command.addActionListener(event -> updateFields());
        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent("Command:", command)
            .addLabeledComponent("Directory:", directory)
            .addTooltip("Where the program's meson.build is. Empty for the project's directory.")
            .addLabeledComponent("Program:", program)
            .addLabeledComponent("Options and arguments:", arguments)
            .getPanel();
        updateFields();
    }

    private void updateFields() {
        boolean runs = ((WtkCommand) command.getSelectedItem()).runsProgram();
        program.setEnabled(runs);
        arguments.setEnabled(runs);
    }

    @Override
    protected void resetEditorFrom(@NotNull WtkRunConfiguration configuration) {
        WtkRunConfigurationOptions options = configuration.getOptions();
        command.setSelectedItem(options.getCommand());
        directory.setText(options.getDirectory());
        program.setText(options.getProgram());
        arguments.setText(options.getArguments());
    }

    @Override
    protected void applyEditorTo(@NotNull WtkRunConfiguration configuration) {
        WtkRunConfigurationOptions options = configuration.getOptions();
        options.setCommand((WtkCommand) command.getSelectedItem());
        options.setDirectory(directory.getText().trim());
        options.setProgram(program.getText().trim());
        options.setArguments(arguments.getText().trim());
    }

    @Override
    protected @NotNull JComponent createEditor() {
        return panel;
    }
}
