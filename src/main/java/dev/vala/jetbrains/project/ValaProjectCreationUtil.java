package dev.vala.jetbrains.project;

import com.intellij.ide.fileTemplates.FileTemplateManager;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ContentEntry;
import com.intellij.openapi.roots.ModifiableRootModel;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.vfs.VirtualFile;
import dev.vala.jetbrains.wtk.WtkProjectSetup;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Creates the files of a new WTK project.
 */
public final class ValaProjectCreationUtil {

    private static final ValaProjectCreationUtil INSTANCE = new ValaProjectCreationUtil();

    private ValaProjectCreationUtil() {
    }

    public static ValaProjectCreationUtil getInstance() {
        return INSTANCE;
    }

    public void setupNewProject(@NotNull VirtualFile root, @NotNull Project project, @NotNull Module module) throws IOException {
        VirtualFile source = root.createChildDirectory(this, "src");
        addSourceDirectory(root, source, module);

        Properties properties = new Properties();
        // What has slashes is a path within a project directory. Those cannot be in a program's name.
        properties.setProperty("PROJECT_NAME", module.getName().replaceFirst("^.*/", ""));

        create(source, "Main.vala", "WtkMain", project, properties);
        create(root, "meson.build", "WtkMesonBuild", project, properties);
        create(root, "index.html", "WtkIndex", project, properties);
        create(root, ".gitignore", "GitIgnore", project, properties);

        // The files may not be on the disk before the end of the write action.
        ApplicationManager.getApplication().invokeLater(() -> WtkProjectSetup.createRunConfiguration(project), project.getDisposed());
    }

    private static void addSourceDirectory(VirtualFile root, VirtualFile source, Module module) {
        ModifiableRootModel model = ModuleRootManager.getInstance(module).getModifiableModel();
        ContentEntry entry = null;
        for (ContentEntry existing : model.getContentEntries()) {
            if (root.equals(existing.getFile())) {
                entry = existing;
            }
        }
        if (entry == null) {
            entry = model.addContentEntry(root);
        }
        entry.addSourceFolder(source, false);
        model.commit();
    }

    private void create(VirtualFile directory, String name, String template, Project project, Properties properties) throws IOException {
        String text = FileTemplateManager.getInstance(project).getJ2eeTemplate(template).getText(properties);
        VirtualFile file = directory.findChild(name);
        if (file == null) {
            file = directory.createChildData(this, name);
        }
        file.setBinaryContent(text.getBytes(StandardCharsets.UTF_8));
    }
}
