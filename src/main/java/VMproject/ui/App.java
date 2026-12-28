package VMproject.ui;

import VMproject.Assembler;
import VMproject.LabelScanner;
import VMproject.VM;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class App extends Application {

    private static final int MEMORY_CELLS = 64;
    private static final int COLUMNS = 8;

    // ----- shared subtle styles -----
    private static final String BG_APP = "-fx-background-color: #f4f6f8;";
    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #dfe3e8;" +
            "-fx-border-radius: 6;" +
            "-fx-padding: 10;";
    private static final String SECTION_TITLE_STYLE =
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #374151;";
    private static final String MONO_STYLE =
            "-fx-font-family: 'Consolas', 'JetBrains Mono', monospace; -fx-font-size: 13px;";
    private static final String CELL_EMPTY_STYLE =
            "-fx-background-color: #f9fafb; -fx-border-color: #e5e7eb;" +
            "-fx-background-radius: 4; -fx-border-radius: 4;" +
            "-fx-text-fill: #6b7280; -fx-font-family: 'Consolas', monospace; -fx-font-size: 11.5px;";
    private static final String CELL_ACTIVE_STYLE =
            "-fx-background-color: #fef3c7; -fx-border-color: #d97706;" +
            "-fx-background-radius: 4; -fx-border-radius: 4;" +
            "-fx-text-fill: #92400e; -fx-font-weight: bold; -fx-font-family: 'Consolas', monospace; -fx-font-size: 11.5px;";
    private static final String BTN_PRIMARY =
            "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-background-radius: 5; -fx-padding: 6 16; -fx-cursor: hand;";
    private static final String BTN_SECONDARY =
            "-fx-background-color: #ffffff; -fx-text-fill: #1f2937;" +
            "-fx-border-color: #d1d5db; -fx-border-radius: 5; -fx-background-radius: 5;" +
            "-fx-padding: 5 14; -fx-cursor: hand;";

    // ----- widgets -----
    private final TextArea codeArea = new TextArea();
    private final TextArea outputArea = new TextArea();
    private final Label statusLabel = new Label("Ready");
    private final Label nextLabel = new Label();
    private final ListView<String> stackView = new ListView<>();
    private final ListView<String> callStackView = new ListView<>();
    private final Label[] memoryCells = new Label[MEMORY_CELLS];
    private final Button runButton = new Button("Run");
    private final Button stepButton = new Button("Step");
    private final Button resetButton = new Button("Reset");

    // ----- state -----
    private VM vm;
    private List<String> sourceLines = List.of();
    private List<Integer> lineNumbers = List.of();

    @Override
    public void start(Stage stage) {
        // Editor & console styling
        codeArea.setStyle(MONO_STYLE + " -fx-font-size: 14px; -fx-control-inner-background: #fcfcfd;");
        codeArea.setPromptText("Write your assembly here, or pick an example...");

        outputArea.setEditable(false);
        outputArea.setPrefRowCount(5);
        outputArea.setStyle(MONO_STYLE + " -fx-control-inner-background: #f9fafb;");
        outputArea.setPromptText("Program output will appear here...");

        stackView.setPrefHeight(145);
        stackView.setStyle(MONO_STYLE);
        callStackView.setPrefHeight(85);
        callStackView.setStyle(MONO_STYLE);

        nextLabel.setStyle(
                "-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;" +
                "-fx-text-fill: #1d4ed8; -fx-padding: 4 0 0 0;");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #6b7280;");

        // Toolbar controls
        Label appTitle = new Label("VMproject");
        appTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        ComboBox<String> examples = new ComboBox<>();
        examples.setPromptText("Load example...");
        examples.setStyle("-fx-background-radius: 5; -fx-font-size: 12px;");
        for (Path p : findExamples()) {
            examples.getItems().add(p.getFileName().toString());
        }
        examples.setOnAction(e -> loadExample(examples.getValue()));

        runButton.setStyle(BTN_PRIMARY);
        stepButton.setStyle(BTN_SECONDARY);
        resetButton.setStyle(BTN_SECONDARY);

        runButton.setOnAction(e -> onRun());
        stepButton.setOnAction(e -> onStep());
        resetButton.setOnAction(e -> onReset());

        codeArea.textProperty().addListener((obs, oldText, newText) -> clearState());

        // Top toolbar
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, appTitle, examples, spacer, runButton, stepButton, resetButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(10, 14, 10, 14));
        toolbar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dfe3e8; -fx-border-width: 0 0 1 0;");

        // Memory grid
        GridPane memoryGrid = new GridPane();
        memoryGrid.setHgap(4);
        memoryGrid.setVgap(4);
        for (int i = 0; i < MEMORY_CELLS; i++) {
            Label cell = new Label();
            cell.setMinWidth(68);
            cell.setAlignment(Pos.CENTER_LEFT);
            cell.setPadding(new Insets(4, 6, 4, 6));
            memoryGrid.add(cell, i % COLUMNS, i / COLUMNS);
            memoryCells[i] = cell;
        }
        showEmptyMemory();

        // Left card: Code editor
        VBox codeCard = new VBox(6, sectionLabel("Assembly Code"), codeArea, nextLabel);
        VBox.setVgrow(codeArea, Priority.ALWAYS);
        codeCard.setStyle(CARD_STYLE);

        // Right cards: Stacks & Memory
        VBox stacksCard = new VBox(6,
                sectionLabel("Operand Stack (top first)"), stackView,
                sectionLabel("Call Stack (return positions)"), callStackView);
        stacksCard.setStyle(CARD_STYLE);

        VBox memoryCard = new VBox(6,
                sectionLabel("Memory  (first " + MEMORY_CELLS + " cells — amber = non-zero)"), memoryGrid);
        memoryCard.setStyle(CARD_STYLE);

        VBox rightColumn = new VBox(10, stacksCard, memoryCard);
        rightColumn.setPrefWidth(610);
        VBox.setVgrow(stacksCard, Priority.ALWAYS);

        // Main center area
        HBox center = new HBox(10, codeCard, rightColumn);
        HBox.setHgrow(codeCard, Priority.ALWAYS);
        center.setPadding(new Insets(10, 12, 0, 12));

        // Bottom card: Output & status
        HBox outputHeader = new HBox(10, sectionLabel("Output"), spacer(), statusLabel);
        outputHeader.setAlignment(Pos.CENTER_LEFT);

        VBox bottomCard = new VBox(6, outputHeader, outputArea);
        bottomCard.setStyle(CARD_STYLE);

        VBox bottomWrapper = new VBox(bottomCard);
        bottomWrapper.setPadding(new Insets(10, 12, 12, 12));

        BorderPane root = new BorderPane();
        root.setStyle(BG_APP);
        root.setTop(toolbar);
        root.setCenter(center);
        root.setBottom(bottomWrapper);

        stage.setTitle("VMproject");
        stage.setScene(new Scene(root, 1180, 740));
        stage.show();
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.setStyle(SECTION_TITLE_STYLE);
        return label;
    }

    private Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    // ================= buttons =================

    private void onRun() {
        if (!prepare()) {
            return;
        }
        try {
            vm.run();
            setStatus("Finished.", false);
        } catch (RuntimeException ex) {
            setStatus("Error: " + ex.getMessage(), true);
        }
        stepButton.setDisable(true);
        refresh();
    }

    private void onStep() {
        if (vm == null && !prepare()) {
            return;
        }
        try {
            boolean canContinue = vm.step();
            if (canContinue) {
                setStatus("Stepped one instruction.", false);
            } else {
                setStatus("Finished.", false);
                stepButton.setDisable(true);
            }
        } catch (RuntimeException ex) {
            setStatus("Error: " + ex.getMessage(), true);
            stepButton.setDisable(true);
        }
        refresh();
    }

    private void onReset() {
        if (prepare()) {
            stepButton.setDisable(false);
            setStatus("Ready. Press Step or Run.", false);
            refresh();
        }
    }

    // ================= logic =================

    private boolean prepare() {
        try {
            List<String> lines = List.of(codeArea.getText().split("\n", -1));
            lineNumbers = LabelScanner.scan(lines).lineNumbers;
            int[] program = Assembler.assemble(lines);
            sourceLines = lines;
            vm = new VM(program);
            vm.setOutput(s -> outputArea.appendText(s + "\n"));
            outputArea.clear();
            stepButton.setDisable(false);
            return true;
        } catch (RuntimeException ex) {
            vm = null;
            setStatus("Error: " + ex.getMessage(), true);
            return false;
        }
    }

    private void refresh() {
        if (vm == null) {
            return;
        }

        stackView.getItems().setAll(valuesTopFirst(vm.getOperandStack().toArray(), true));
        callStackView.getItems().setAll(valuesTopFirst(vm.getCallStack().toArray(), false));

        int[] memory = vm.getMemory();
        for (int i = 0; i < MEMORY_CELLS; i++) {
            if (i < memory.length) {
                memoryCells[i].setText(i + ": " + memory[i]);
                memoryCells[i].setStyle(memory[i] != 0 ? CELL_ACTIVE_STYLE : CELL_EMPTY_STYLE);
            } else {
                memoryCells[i].setText("-");
                memoryCells[i].setStyle(CELL_EMPTY_STYLE);
            }
        }

        nextLabel.setText("");
        int index = vm.getPc() / 2;
        if (vm.isRunning() && index < lineNumbers.size()) {
            int line = lineNumbers.get(index);
            nextLabel.setText("Next: line " + line + "  ->  " + sourceLines.get(line - 1).trim());
            highlightLine(line);
        }
    }

    private List<String> valuesTopFirst(int[] values, boolean markTop) {
        List<String> out = new ArrayList<>();
        for (int i = values.length - 1; i >= 0; i--) {
            String text = String.valueOf(values[i]);
            if (markTop && i == values.length - 1) {
                text += "   <- top";
            }
            out.add(text);
        }
        return out;
    }

    private void highlightLine(int line) {
        int start = 0;
        for (int i = 0; i < line - 1; i++) {
            start += sourceLines.get(i).length() + 1;
        }
        int end = start + sourceLines.get(line - 1).length();
        codeArea.selectRange(start, end);
    }

    private void clearState() {
        vm = null;
        stepButton.setDisable(false);
        stackView.getItems().clear();
        callStackView.getItems().clear();
        showEmptyMemory();
        nextLabel.setText("");
        setStatus("Ready", false);
    }

    private void showEmptyMemory() {
        for (int i = 0; i < MEMORY_CELLS; i++) {
            memoryCells[i].setText(i + ": 0");
            memoryCells[i].setStyle(CELL_EMPTY_STYLE);
        }
    }

    private void setStatus(String text, boolean error) {
        statusLabel.setText(text);
        if (text.equals("Ready")) {
            statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #6b7280;");
        } else {
            statusLabel.setStyle(error
                    ? "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #b91c1c;"
                    : "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #15803d;");
        }
    }

    // ================= examples =================

    private List<Path> findExamples() {
        try (Stream<Path> files = Files.list(Path.of("programs"))) {
            return files.filter(p -> p.toString().endsWith(".asm")).sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private void loadExample(String fileName) {
        if (fileName == null) {
            return;
        }
        try {
            codeArea.setText(Files.readString(Path.of("programs", fileName)));
        } catch (IOException e) {
            setStatus("Could not read " + fileName, true);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}