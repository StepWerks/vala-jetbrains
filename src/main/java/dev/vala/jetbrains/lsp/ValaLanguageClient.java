package dev.vala.jetbrains.lsp;

import com.intellij.openapi.project.Project;
import com.redhat.devtools.lsp4ij.client.LanguageClientImpl;
import dev.vala.jetbrains.settings.PluginSettings;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.PublishDiagnosticsParams;
import org.eclipse.lsp4j.jsonrpc.messages.Either;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Leaves out the warnings about attributes that valac does not know, such as [Outlet]. Programs
 * may have attributes of their own, for tools that read the source.
 */
public class ValaLanguageClient extends LanguageClientImpl {

    // The quotes differ between versions of valac.
    private static final Pattern UNKNOWN_ATTRIBUTE = Pattern.compile("^Attribute [`'‘“\"].*[`'’”\"] never used$");

    public ValaLanguageClient(Project project) {
        super(project);
    }

    @Override
    public void publishDiagnostics(PublishDiagnosticsParams params) {
        PluginSettings.State state = PluginSettings.getInstance().getState();
        if (state == null || state.hideUnknownAttributes) {
            params.setDiagnostics(withoutUnknownAttributes(params.getDiagnostics()));
        }
        super.publishDiagnostics(params);
    }

    public static List<Diagnostic> withoutUnknownAttributes(List<Diagnostic> diagnostics) {
        return diagnostics.stream().filter(diagnostic -> !isUnknownAttribute(diagnostic)).toList();
    }

    private static boolean isUnknownAttribute(Diagnostic diagnostic) {
        String message = messageOf(diagnostic);
        return message != null && UNKNOWN_ATTRIBUTE.matcher(message).matches();
    }

    /**
     * Returns a diagnostic's message. The type of it differs between versions of LSP4J: plain
     * text, or Either that or marked-up text. A direct call works only with the version that
     * the plugin was compiled with, while the IDE chooses the one it runs with.
     */
    private static String messageOf(Diagnostic diagnostic) {
        try {
            Object message = Diagnostic.class.getMethod("getMessage").invoke(diagnostic);
            if (message instanceof Either<?, ?> either) {
                message = either.isLeft() ? either.getLeft() : null;
            }
            return message instanceof String text ? text : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
