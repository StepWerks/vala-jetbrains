package dev.vala.jetbrains.settings;

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.ui.TextFieldWithBrowseButton;
import com.intellij.ui.TitledSeparator;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

/**
 * PluginSettingsComponent is a class that provides the UI component for the plugin settings.
 * <br/>
 * It contains a text field for the language server path and a label.
 * <br/>
 * The component can be used to get and set the language server path.
 */
public class PluginSettingsComponent {

    private final JPanel mainPanel;
    private final TextFieldWithBrowseButton languageServerPathTextField;
    JBLabel languageServerPathLabel = new JBLabel("Language server:");
    private final TextFieldWithBrowseButton wtkPathTextField = createPathField();
    private final JBCheckBox hideUnknownAttributesCheckBox = new JBCheckBox("Hide warnings about custom attributes, such as [Outlet]");
    private final JBCheckBox codeFoldingCheckBox = new JBCheckBox(
        "Enable code folding",
        PluginSettings.isCodeFoldingEnabled()
    );


    /**
     * Constructor for PluginSettingsComponent.
     * <br/>
     * Initializes the text field for the language server path and sets up the main panel.
     */
    public PluginSettingsComponent() {
        languageServerPathTextField = createPathField();
        mainPanel = setupMainPanel();
    }

    /**
     * Sets up the main panel for the settings component.
     * <br/>
     * The panel contains a titled separator and a labeled component for the language server path.
     *
     * @return a JPanel containing the settings UI components
     */
    public JPanel setupMainPanel() {
        return FormBuilder.createFormBuilder()
            .addComponent(new TitledSeparator("Programs"), 1)
            .addLabeledComponent("wtk command:", wtkPathTextField, 1, false)
            .addLabeledComponent(languageServerPathLabel, languageServerPathTextField, 1, false)
            .addTooltip("Leave these empty to use the ones on the PATH or in the usual places.")
            .addComponent(new TitledSeparator("Editor"), 12)
            .addComponent(codeFoldingCheckBox, 1)
            .addComponent(hideUnknownAttributesCheckBox, 1)
            .addComponentFillVertically(new JPanel(), 0)
            .getPanel();
    }

    private static TextFieldWithBrowseButton createPathField() {
        TextFieldWithBrowseButton textField = new TextFieldWithBrowseButton();
        textField.addBrowseFolderListener(null, FileChooserDescriptorFactory.singleFile());
        return textField;
    }

    /**
     * Gets the main panel of the settings component.
     *
     * @return the main panel
     */
    public JPanel getMainPanel() {
        return mainPanel;
    }

    /**
     * Gets the preferred focused component for the settings dialog.
     *
     * @return the text field for the language server path
     */
    public JComponent getPreferredFocusedComponent() {
        return languageServerPathTextField;
    }

    /**
     * Gets the language server path from the text field.
     *
     * @return the language server path
     */
    @NotNull
    public String getLanguageServerPath() {

        return languageServerPathTextField.getText().trim();
    }

    /**
     * Sets the language server path in the text field.
     *
     * @param path the path to set
     */
    public void setLanguageServerPath(@NotNull String path) {
        languageServerPathTextField.setText(path);
    }

    /**
     * @return whether the code folding checkbox is selected
     */
    public boolean isCodeFoldingEnabled() {
        return codeFoldingCheckBox.isSelected();
    }

    /**
     * Sets the code folding checkbox state.
     *
     * @param enabled whether code folding is enabled
     */
    public void setCodeFoldingEnabled(boolean enabled) {
        codeFoldingCheckBox.setSelected(enabled);
    }

    @NotNull
    public String getWtkPath() {
        return wtkPathTextField.getText().trim();
    }

    public void setWtkPath(@NotNull String path) {
        wtkPathTextField.setText(path);
    }

    public boolean isHideUnknownAttributes() {
        return hideUnknownAttributesCheckBox.isSelected();
    }

    public void setHideUnknownAttributes(boolean hide) {
        hideUnknownAttributesCheckBox.setSelected(hide);
    }
}
