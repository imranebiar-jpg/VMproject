package VMproject;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) { Application.launch(FxApplication.class); return; }
        boolean debug = false; String file = null;
        for (String a : args) if (a.equals("--debug")) debug = true; else file = a;
        if (file == null) { System.err.println("Usage: java VMproject.Main [--debug] <file.asm>"); System.exit(1); }
        List<String> lines = Files.readAllLines(Path.of(file));
        try { VM vm = new VM(Assembler.assemble(lines)); vm.setDebug(debug); vm.run(); }
        catch (IllegalArgumentException | IllegalStateException e) { System.err.println(e.getMessage()); System.exit(1); }
    }

    /** Classe distincte : Main ne depend pas du cycle de vie JavaFX. */
    public static class FxApplication extends Application {
        private static final Pattern LINE_NUMBER = Pattern.compile("\\bLine\\s+(\\d+)", Pattern.CASE_INSENSITIVE);
        private static final String SUM = "; Somme de 2 et 3\nPUSH 2\nPUSH 3\nADD\nPRINT\nHALT\n";
        private static final String COUNTDOWN = "; Compte a rebours\nPUSH 5\nloop:\nDUP\nPRINT\nPUSH 1\nSUB\nDUP\nJNZ loop\nPOP\nHALT\n";
        private static final String FACTORIAL = "; Factorielle de 5\nPUSH 5\nSTORE 0\nPUSH 1\nSTORE 1\nloop:\nLOAD 0\nJZ done\nLOAD 1\nLOAD 0\nMUL\nSTORE 1\nLOAD 0\nPUSH 1\nSUB\nSTORE 0\nJMP loop\ndone:\nLOAD 1\nPRINT\nHALT\n";
        private final TextArea editor = new TextArea(SUM), output = new TextArea(), stack = new TextArea(), memory = new TextArea();
        private final Label status = new Label("Prêt");
        private final CheckBox debug = new CheckBox("Debug");
        private Button run; private Path currentFile;

        @Override public void start(Stage stage) {
            stage.setTitle("VMproject — Assembleur et machine virtuelle");
            editor.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 13px;");
            output.setEditable(false); output.setWrapText(true); stack.setEditable(false); memory.setEditable(false);
            Button fresh = new Button("Nouveau"); fresh.setOnAction(e -> { editor.clear(); currentFile = null; setStatus("Prêt", false); });
            Button open = new Button("Ouvrir (.asm)"); open.setOnAction(e -> openFile(stage));
            Button save = new Button("Enregistrer"); save.setOnAction(e -> saveFile(stage));
            run = new Button("Exécuter"); run.setOnAction(e -> execute());
            Button clear = new Button("Effacer la sortie"); clear.setOnAction(e -> output.clear());
            ComboBox<String> examples = new ComboBox<>(); examples.getItems().addAll("Exemples", "Somme", "Compte à rebours", "Factorielle"); examples.getSelectionModel().selectFirst(); examples.setOnAction(e -> loadExample(examples.getValue()));
            ToolBar toolbar = new ToolBar(fresh, open, save, new Separator(), run, clear, new Separator(), debug, new Separator(), examples);
            SplitPane center = new SplitPane(labeled("Programme assembleur", editor), labeled("Sortie", output)); center.setDividerPositions(.55);
            VBox side = new VBox(8, labeled("Pile finale", stack), labeled("Mémoire (cases non nulles)", memory)); side.setPadding(new Insets(8)); side.setPrefWidth(250);
            TitledPane help = new TitledPane("Aide — instructions", new Label("PUSH n, POP, ADD, SUB, MUL, DUP, PRINT, HALT\nJMP label, JZ label, JNZ label, CALL label, RET\nLOAD i, STORE i\nCommentaires : ; texte    Labels : nom:")); help.setExpanded(false);
            BorderPane root = new BorderPane(center, toolbar, side, new VBox(help, status), null); BorderPane.setMargin(status, new Insets(4, 8, 8, 8));
            Scene scene = new Scene(root, 1050, 650); scene.getAccelerators().put(new KeyCodeCombination(KeyCode.ENTER, KeyCombination.CONTROL_DOWN), this::execute); stage.setScene(scene); stage.show();
        }
        private TitledPane labeled(String title, TextArea area) { TitledPane p = new TitledPane(title, area); p.setCollapsible(false); return p; }
        private void loadExample(String name) { if ("Somme".equals(name)) editor.setText(SUM); else if ("Compte à rebours".equals(name)) editor.setText(COUNTDOWN); else if ("Factorielle".equals(name)) editor.setText(FACTORIAL); }
        private void openFile(Stage stage) { FileChooser c = chooser("Ouvrir un programme assembleur"); java.io.File f = c.showOpenDialog(stage); if (f == null) return; try { currentFile = f.toPath(); editor.setText(Files.readString(currentFile)); setStatus("Prêt", false); } catch (IOException ex) { setStatus(ex.getMessage(), true); } }
        private void saveFile(Stage stage) { if (currentFile == null) { java.io.File f = chooser("Enregistrer le programme assembleur").showSaveDialog(stage); if (f == null) return; currentFile = f.toPath(); } try { Files.writeString(currentFile, editor.getText()); setStatus("Prêt", false); } catch (IOException ex) { setStatus(ex.getMessage(), true); } }
        private FileChooser chooser(String title) { FileChooser c = new FileChooser(); c.setTitle(title); c.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers assembleur (*.asm)", "*.asm")); return c; }
        private void execute() {
            if (run.isDisabled()) return; String source = editor.getText(); boolean tracing = debug.isSelected(); run.setDisable(true); setStatus("Exécution…", false);
            Task<ExecutionResult> task = new Task<>() { @Override protected ExecutionResult call() {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream(); PrintStream captured = new PrintStream(bytes, true, StandardCharsets.UTF_8);
                synchronized (System.out) { PrintStream original = System.out; try { System.setOut(captured); VM vm = new VM(Assembler.assemble(Arrays.asList(source.split("\\R", -1)))); vm.setDebug(tracing); vm.run(); return new ExecutionResult(bytes.toString(StandardCharsets.UTF_8), vm.getOperandStack().toString(), vm.getMemory(), null); }
                    catch (IllegalArgumentException | IllegalStateException ex) { return new ExecutionResult(bytes.toString(StandardCharsets.UTF_8), "", null, ex.getMessage()); }
                    finally { System.setOut(original); captured.close(); } }
            }};
            task.setOnSucceeded(e -> showResult(task.getValue())); task.setOnFailed(e -> { run.setDisable(false); setStatus(task.getException().getMessage(), true); });
            Thread worker = new Thread(task, "vm-execution"); worker.setDaemon(true); worker.start();
        }
        private void showResult(ExecutionResult r) { output.appendText(r.output()); if (r.error() != null) { setStatus(r.error(), true); selectErrorLine(r.error()); } else { stack.setText(r.stack()); memory.setText(nonZeroMemory(r.memory())); setStatus("Terminé", false); } run.setDisable(false); }
        private String nonZeroMemory(int[] values) { StringBuilder text = new StringBuilder(); for (int i = 0; i < values.length; i++) if (values[i] != 0) text.append('[').append(i).append("] = ").append(values[i]).append('\n'); return text.isEmpty() ? "(aucune)" : text.toString(); }
        private void selectErrorLine(String message) { Matcher m = LINE_NUMBER.matcher(message == null ? "" : message); if (!m.find()) return; int wanted = Integer.parseInt(m.group(1)); String[] lines = editor.getText().split("\\R", -1); if (wanted < 1 || wanted > lines.length) return; int start = 0; for (int i = 0; i < wanted - 1; i++) start += lines[i].length() + 1; editor.requestFocus(); editor.selectRange(start, start + lines[wanted - 1].length()); }
        private void setStatus(String text, boolean error) { status.setText(text == null || text.isBlank() ? "Erreur inconnue" : text); status.setStyle(error ? "-fx-text-fill: #c62828;" : "-fx-text-fill: inherit;"); }
        private record ExecutionResult(String output, String stack, int[] memory, String error) { }
    }
}
