package dev.vala.jetbrains.lsp;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.redhat.devtools.lsp4ij.LanguageServerManager;
import com.redhat.devtools.lsp4ij.server.OSProcessStreamConnectionProvider;
import dev.vala.jetbrains.wtk.WtkTool;
import org.jetbrains.annotations.NotNull;

/**
 * Runs the Vala Language Server for a project. Each project has a server of its own.
 */
public final class ValaLanguageServer extends OSProcessStreamConnectionProvider {

    private static final String ID = "vala-server";

    public ValaLanguageServer(@NotNull Project project) {
        super(WtkTool.languageServerCommand(project.getBasePath()));
    }

    /**
     * Restarts the servers of all open projects, for new settings.
     */
    public static void restartAll() {
        for (Project project : ProjectManager.getInstance().getOpenProjects()) {
            LanguageServerManager manager = LanguageServerManager.getInstance(project);
            manager.stop(ID);
            manager.start(ID);
        }
    }
}
