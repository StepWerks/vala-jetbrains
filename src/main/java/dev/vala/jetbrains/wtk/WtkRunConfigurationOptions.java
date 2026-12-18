package dev.vala.jetbrains.wtk;

import com.intellij.execution.configurations.LocatableRunConfigurationOptions;
import com.intellij.openapi.components.StoredProperty;

public class WtkRunConfigurationOptions extends LocatableRunConfigurationOptions {

    private final StoredProperty<String> command = string(WtkCommand.OPEN.name()).provideDelegate(this, "command");
    private final StoredProperty<String> directory = string("").provideDelegate(this, "directory");
    private final StoredProperty<String> program = string("").provideDelegate(this, "program");
    private final StoredProperty<String> arguments = string("").provideDelegate(this, "arguments");

    public WtkCommand getCommand() {
        try {
            return WtkCommand.valueOf(command.getValue(this));
        } catch (IllegalArgumentException | NullPointerException e) {
            return WtkCommand.OPEN;
        }
    }

    public void setCommand(WtkCommand value) {
        command.setValue(this, value.name());
    }

    public String getDirectory() {
        return orEmpty(directory.getValue(this));
    }

    public void setDirectory(String value) {
        directory.setValue(this, value);
    }

    public String getProgram() {
        return orEmpty(program.getValue(this));
    }

    public void setProgram(String value) {
        program.setValue(this, value);
    }

    public String getArguments() {
        return orEmpty(arguments.getValue(this));
    }

    public void setArguments(String value) {
        arguments.setValue(this, value);
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }
}
