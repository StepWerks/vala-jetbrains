package wtk;

import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.execution.configurations.ConfigurationTypeUtil;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.process.CapturingProcessHandler;
import com.intellij.execution.process.ProcessOutput;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.util.JDOMUtil;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testFramework.HeavyPlatformTestCase;
import dev.vala.jetbrains.lsp.ValaLanguageClient;
import dev.vala.jetbrains.project.ValaProjectCreationUtil;
import dev.vala.jetbrains.wtk.WtkCommand;
import dev.vala.jetbrains.wtk.WtkProject;
import dev.vala.jetbrains.wtk.WtkRunConfiguration;
import dev.vala.jetbrains.wtk.WtkRunConfigurationType;
import dev.vala.jetbrains.wtk.WtkTool;
import org.eclipse.lsp4j.Diagnostic;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class WtkIntegrationTest extends HeavyPlatformTestCase {

    private static Diagnostic diagnostic(String message) {
        // See ValaLanguageClient about the versions of LSP4J.
        Diagnostic diagnostic = new Diagnostic();
        try {
            Diagnostic.class.getMethod("setMessage", String.class).invoke(diagnostic, message);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        return diagnostic;
    }

    public void testOnlyUnknownAttributesAreHidden() {
        List<Diagnostic> left = ValaLanguageClient.withoutUnknownAttributes(List.of(
            diagnostic("Attribute `Outlet' never used"),
            diagnostic("Attribute ‘Action’ never used"),
            diagnostic("Local variable `Attribute' declared but never used"),
            diagnostic("The name `x' does not exist")));
        assertEquals(2, left.size());
        assertTrue(left.get(0).toString().contains("Local variable"));
    }

    public void testFindsTheProgramOfAFile() throws Exception {
        Path root = Files.createTempDirectory("wtk").toRealPath();
        Files.writeString(root.resolve("meson.build"), "project('wtk', 'c')\n# dependency('wtk')\n");
        Path example = Files.createDirectories(root.resolve("Examples/Counter/src")).getParent();
        Files.writeString(example.resolve("meson.build"),
            "wtk = dependency(is_wasm ? 'wtk-browser' : 'wtk', required: is_wasm)\nprogram = executable('Counter', 'a.vala')\n");
        assertEquals(example, WtkProject.findDirectory(example.resolve("src/a.vala"), root));
        assertNull(WtkProject.findDirectory(root.resolve("b.vala"), root));
        assertEquals("Counter", WtkProject.findProgram(example));
        assertEquals(WtkCommand.RUN, WtkCommand.defaultFor(example));
        Files.writeString(example.resolve("index.html"), "");
        assertEquals(WtkCommand.OPEN, WtkCommand.defaultFor(example));
    }

    public void testCommandLines() {
        assertEquals(List.of("/x/wtk", "build", "release", "--native"), WtkCommand.BUILD_RELEASE_NATIVE.commandLine("/x/wtk", "", List.of()));
        assertEquals(List.of("/x/wtk", "clean"), WtkCommand.CLEAN.commandLine("/x/wtk", "", List.of()));
    }

    public void testMenuHasAllCommands() {
        DefaultActionGroup menu = (DefaultActionGroup) ActionManager.getInstance().getAction("Wtk.Menu");
        assertEquals(WtkCommand.values().length, java.util.Arrays.stream(menu.getChildren(ActionManager.getInstance()))
            .filter(action -> !(action instanceof com.intellij.openapi.actionSystem.Separator)).count());
    }

    public void testLanguageServerEnvironment() {
        GeneralCommandLine command = WtkTool.languageServerCommand("/tmp");
        assertTrue(command.getEnvironment().get("PKG_CONFIG_PATH").contains("lib/wtk/native"));
        assertTrue(command.getEnvironment().get("XDG_DATA_DIRS").contains("share"));
    }

    private WtkRunConfiguration configuration(WtkCommand command, Path directory) {
        RunnerAndConfigurationSettings settings = RunManager.getInstance(myProject).createConfiguration("x",
            ConfigurationTypeUtil.findConfigurationType(WtkRunConfigurationType.class).getConfigurationFactories()[0]);
        WtkRunConfiguration configuration = (WtkRunConfiguration) settings.getConfiguration();
        configuration.getOptions().setCommand(command);
        configuration.getOptions().setDirectory(directory.toString());
        return configuration;
    }

    public void testNewProjectBuildsAndRuns() throws Exception {
        Path directory = Files.createTempDirectory("wtk").toRealPath();
        VirtualFile root = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(directory);
        WriteCommandAction.runWriteCommandAction(myProject, () -> {
            try {
                ValaProjectCreationUtil.getInstance().setupNewProject(root, myProject, myModule);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        com.intellij.testFramework.PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue();
        RunManager manager = RunManager.getInstance(myProject);
        assertTrue(manager.getSelectedConfiguration().getConfiguration() instanceof WtkRunConfiguration);
        manager.removeConfiguration(manager.getSelectedConfiguration());
        dev.vala.jetbrains.wtk.WtkProjectSetup.createRunConfiguration(myProject);
        assertTrue(manager.getAllSettings().isEmpty());
        assertTrue(Files.exists(directory.resolve("src/Main.vala")));
        assertTrue(Files.exists(directory.resolve("index.html")));
        assertFalse(Files.readString(directory.resolve("meson.build")).contains("$"));

        if (!new File(WtkTool.find()).canExecute()) {
            System.out.println("No wtk command, so nothing was built");
            return;
        }
        for (WtkCommand command : new WtkCommand[]{WtkCommand.RUN, WtkCommand.RUN_NATIVE}) {
            WtkRunConfiguration configuration = configuration(command, directory);
            org.jdom.Element element = new org.jdom.Element("configuration");
            configuration.writeExternal(element);
            WtkRunConfiguration loaded = configuration(WtkCommand.CLEAN, Path.of("/"));
            loaded.readExternal(JDOMUtil.load(JDOMUtil.write(element)));
            assertEquals(command, loaded.getOptions().getCommand());

            java.lang.reflect.Method build = WtkRunConfiguration.class.getDeclaredMethod("buildCommandLine");
            build.setAccessible(true);
            ProcessOutput output = new CapturingProcessHandler((GeneralCommandLine) build.invoke(loaded)).runProcess(60000);
            assertEquals(output.getStdout() + output.getStderr(), 0, output.getExitCode());
            assertTrue(output.getStdout(), output.getStdout().endsWith("Hello, World!\n"));
        }
    }
}
