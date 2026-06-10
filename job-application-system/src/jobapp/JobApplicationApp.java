package jobapp;

// Student: Sabah Fadaous
// ID: 220222361

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.*;
import javafx.util.Callback;

public class JobApplicationApp extends Application {

    // ── Personal Info ──
    TextField tfName, tfAddress, tfPhone;
    ToggleGroup maritalGroup;
    RadioButton rbSingle, rbMarried, rbDivorced;
    DatePicker birthdate;

    // ── Image ──
    ImageView imageView;
    String selectedImagePath = null;

    // ── Skills ──
    ListView<String> availableSkills, selectedSkills;

    // ── Cover Letter ──
    TextArea coverLetter;

    // ── Appearance ──
    Slider fontSlider;
    ColorPicker bgColorPicker;

    // ── Root ──
    BorderPane root;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        root = new BorderPane();
        root.setPadding(new Insets(10));

        // ── Menu Bar ──
        root.setTop(buildMenuBar(stage));

        // ── Center: main form ──
        ScrollPane scroll = new ScrollPane(buildCenterForm(stage));
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        root.setCenter(scroll);

        Scene scene = new Scene(root, 980, 700);
        stage.setTitle("Job Application System");
        stage.setScene(scene);
        stage.show();
    }

    // ============================================================
    // MENU BAR
    // ============================================================
    private MenuBar buildMenuBar(Stage stage) {
        MenuBar menuBar = new MenuBar();

        // ── File ──
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> Platform.exit());
        fileMenu.getItems().add(exitItem);

        // ── Appearance ──
        Menu appearanceMenu = new Menu("Appearance");

        // Font Family submenu
        Menu fontFamilyMenu = new Menu("Font Family");
        String[] families = {"System", "Arial", "Times New Roman", "Courier New", "Verdana"};
        for (String f : families) {
            MenuItem item = new MenuItem(f);
            item.setOnAction(e -> root.setStyle(root.getStyle() + "-fx-font-family:'" + f + "';"));
            fontFamilyMenu.getItems().add(item);
        }

        // Font Size submenu
        Menu fontSizeMenu = new Menu("Font Size");
        int[] sizes = {10, 12, 14, 16, 18, 20};
        for (int s : sizes) {
            MenuItem item = new MenuItem(s + "px");
            item.setOnAction(e -> root.setStyle(root.getStyle() + "-fx-font-size:" + s + "px;"));
            fontSizeMenu.getItems().add(item);
        }

        // Font Style submenu
        Menu fontStyleMenu = new Menu("Font Style");
        MenuItem boldItem = new MenuItem("Bold");
        boldItem.setOnAction(e -> root.setStyle(root.getStyle() + "-fx-font-weight:bold;"));
        MenuItem normalItem = new MenuItem("Normal");
        normalItem.setOnAction(e -> root.setStyle(root.getStyle() + "-fx-font-weight:normal;-fx-font-style:normal;"));
        MenuItem italicItem = new MenuItem("Italic");
        italicItem.setOnAction(e -> root.setStyle(root.getStyle() + "-fx-font-style:italic;"));
        fontStyleMenu.getItems().addAll(boldItem, normalItem, italicItem);

        appearanceMenu.getItems().addAll(fontFamilyMenu, fontSizeMenu, fontStyleMenu);

        // ── Help ──
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> {
            Alert about = new Alert(AlertType.INFORMATION);
            about.setTitle("About");
            about.setHeaderText("Job Application System");
            about.setContentText(
                "Application Name: Job Application System\n\n" +
                "Purpose: A desktop application that allows applicants to submit\n" +
                "their personal information, skills, and cover letter for job applications.\n\n" +
                "Developer: Sabah Fadaous"
            );
            about.showAndWait();
        });
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, appearanceMenu, helpMenu);
        return menuBar;
    }

    // ============================================================
    // CENTER FORM
    // ============================================================
    private VBox buildCenterForm(Stage stage) {
        VBox form = new VBox(20);
        form.setPadding(new Insets(20));

        Label mainTitle = new Label("Job Application Form");
        mainTitle.setStyle("-fx-font-size:22px; -fx-font-weight:bold;");

        form.getChildren().addAll(
            mainTitle,
            buildPersonalSection(stage),
            buildSkillsSection(),
            buildCoverLetterSection(stage),
            buildAppearanceSection(),
            buildSaveButton(stage)
        );

        return form;
    }

    // ============================================================
    // SECTION 1 – Personal Info + Image
    // ============================================================
    private TitledPane buildPersonalSection(Stage stage) {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(14);
        grid.setPadding(new Insets(15));

        // Full Name
        tfName = new TextField();
        tfName.setPromptText("Enter full name");
        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(tfName, 1, 0);

        // Address
        tfAddress = new TextField();
        tfAddress.setPromptText("Enter address");
        grid.add(new Label("Address:"), 0, 1);
        grid.add(tfAddress, 1, 1);

        // Phone
        tfPhone = new TextField();
        tfPhone.setPromptText("e.g. 059-1234567");
        grid.add(new Label("Phone Number:"), 0, 2);
        grid.add(tfPhone, 1, 2);

        // Marital Status
        rbSingle   = new RadioButton("Single");
        rbMarried  = new RadioButton("Married");
        rbDivorced = new RadioButton("Divorced");
        maritalGroup = new ToggleGroup();
        rbSingle.setToggleGroup(maritalGroup);
        rbMarried.setToggleGroup(maritalGroup);
        rbDivorced.setToggleGroup(maritalGroup);
        HBox maritalBox = new HBox(15, rbSingle, rbMarried, rbDivorced);
        grid.add(new Label("Marital Status:"), 0, 3);
        grid.add(maritalBox, 1, 3);

        // Birthdate
        birthdate = new DatePicker();
        birthdate.setPromptText("Select birthdate");
        // Disable all dates after Jan 1, 2010
        Callback<DatePicker, DateCell> dayCellFactory = dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (item.isAfter(LocalDate.of(2010, 1, 1))) {
                    setDisable(true);
                    setStyle("-fx-background-color: #e0e0e0;");
                }
            }
        };
        birthdate.setDayCellFactory(dayCellFactory);
        grid.add(new Label("Birthdate:"), 0, 4);
        grid.add(birthdate, 1, 4);

        // Image section on the right
        imageView = new ImageView();
        imageView.setFitWidth(130);
        imageView.setFitHeight(150);
        imageView.setStyle("-fx-border-color: #aaa; -fx-border-width: 1;");
        imageView.setPreserveRatio(true);

        Button uploadImageBtn = new Button("Upload Image");
        uploadImageBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select Profile Image");
            fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File file = fc.showOpenDialog(stage);
            if (file != null) {
                selectedImagePath = file.getAbsolutePath();
                imageView.setImage(new Image(file.toURI().toString()));
            }
        });

        VBox imageBox = new VBox(10, imageView, uploadImageBtn);
        imageBox.setAlignment(Pos.CENTER);

        HBox personalRow = new HBox(30, grid, imageBox);
        personalRow.setAlignment(Pos.CENTER_LEFT);

        TitledPane pane = new TitledPane("Personal Information", personalRow);
        pane.setCollapsible(false);
        return pane;
    }

    // ============================================================
    // SECTION 2 – Skills Transfer
    // ============================================================
    private TitledPane buildSkillsSection() {
        String[] skillList = {"Java", "Python", "JavaScript", "HTML/CSS", "SQL",
                              "Spring Boot", "JavaFX", "React", "PHP", "C++"};

        availableSkills = new ListView<>();
        availableSkills.getItems().addAll(skillList);
        availableSkills.setPrefSize(200, 160);
        availableSkills.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        selectedSkills = new ListView<>();
        selectedSkills.setPrefSize(200, 160);
        selectedSkills.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        Button addBtn    = new Button("  →  ");
        Button removeBtn = new Button("  ←  ");
        addBtn.setPrefWidth(70);
        removeBtn.setPrefWidth(70);

        addBtn.setOnAction(e -> {
            List<String> picked = new ArrayList<>(availableSkills.getSelectionModel().getSelectedItems());
            availableSkills.getItems().removeAll(picked);
            selectedSkills.getItems().addAll(picked);
        });

        removeBtn.setOnAction(e -> {
            List<String> picked = new ArrayList<>(selectedSkills.getSelectionModel().getSelectedItems());
            selectedSkills.getItems().removeAll(picked);
            availableSkills.getItems().addAll(picked);
        });

        VBox arrows = new VBox(15, addBtn, removeBtn);
        arrows.setAlignment(Pos.CENTER);

        HBox skillsRow = new HBox(20,
            new VBox(5, new Label("Available Skills"), availableSkills),
            arrows,
            new VBox(5, new Label("Selected Skills"), selectedSkills)
        );
        skillsRow.setAlignment(Pos.CENTER_LEFT);
        skillsRow.setPadding(new Insets(10));

        TitledPane pane = new TitledPane("Skills", skillsRow);
        pane.setCollapsible(false);
        return pane;
    }

    // ============================================================
    // SECTION 3 – Cover Letter
    // ============================================================
    private TitledPane buildCoverLetterSection(Stage stage) {
        coverLetter = new TextArea();
        coverLetter.setPromptText("Your cover letter will appear here after uploading...");
        coverLetter.setPrefHeight(160);
        coverLetter.setWrapText(true);

        Button uploadBtn = new Button("Upload Cover Letter");
        uploadBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select Cover Letter File");
            fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
            );
            File file = fc.showOpenDialog(stage);
            if (file != null) {
                try {
                    String content = new String(Files.readAllBytes(file.toPath()));
                    coverLetter.setText(content);
                } catch (IOException ex) {
                    showAlert(AlertType.ERROR, "Error", "Could not read the file.");
                }
            }
        });

        VBox box = new VBox(10, uploadBtn, coverLetter);
        box.setPadding(new Insets(10));

        TitledPane pane = new TitledPane("Cover Letter", box);
        pane.setCollapsible(false);
        return pane;
    }

    // ============================================================
    // SECTION 4 – Appearance (Slider + ColorPicker)
    // ============================================================
    private TitledPane buildAppearanceSection() {
        // Font size slider for cover letter
        fontSlider = new Slider(10, 30, 14);
        fontSlider.setShowTickLabels(true);
        fontSlider.setShowTickMarks(true);
        fontSlider.setMajorTickUnit(5);
        fontSlider.setPrefWidth(300);

        // Real-time update of cover letter font size
        fontSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            coverLetter.setStyle("-fx-font-size:" + newVal.intValue() + "px;");
        });

        Label sliderLabel = new Label("Cover Letter Font Size:");

        // Background color picker
        bgColorPicker = new ColorPicker(Color.WHITE);
        bgColorPicker.setOnAction(e -> {
            Color c = bgColorPicker.getValue();
            String hex = String.format("#%02x%02x%02x",
                (int)(c.getRed()   * 255),
                (int)(c.getGreen() * 255),
                (int)(c.getBlue()  * 255));
            root.setStyle(root.getStyle() + "-fx-background-color:" + hex + ";");
        });

        Label colorLabel = new Label("Background Color:");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);
        grid.setPadding(new Insets(10));
        grid.add(sliderLabel,  0, 0);
        grid.add(fontSlider,   1, 0);
        grid.add(colorLabel,   0, 1);
        grid.add(bgColorPicker,1, 1);

        TitledPane pane = new TitledPane("Appearance", grid);
        pane.setCollapsible(false);
        return pane;
    }

    // ============================================================
    // SAVE BUTTON
    // ============================================================
    private HBox buildSaveButton(Stage stage) {
        Button saveBtn = new Button("Submit Application");
        saveBtn.setPrefWidth(180);
        saveBtn.setStyle("-fx-font-size:14px; -fx-font-weight:bold;" +
                         "-fx-background-color:#2e86c1; -fx-text-fill:white;");

        saveBtn.setOnAction(e -> handleSave());

        HBox box = new HBox(saveBtn);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setPadding(new Insets(10, 0, 10, 0));
        return box;
    }

    // ============================================================
    // VALIDATION + SAVE LOGIC
    // ============================================================
    private void handleSave() {
        // ── Validate ──
        if (tfName.getText().isBlank()) {
            showAlert(AlertType.WARNING, "Validation Error", "Full name must not be empty.");
            return;
        }
        if (tfAddress.getText().isBlank()) {
            showAlert(AlertType.WARNING, "Validation Error", "Address must not be empty.");
            return;
        }
        if (tfPhone.getText().isBlank()) {
            showAlert(AlertType.WARNING, "Validation Error", "Phone number must not be empty.");
            return;
        }
        // Phone: only digits, spaces, dashes, and +
        if (!tfPhone.getText().matches("[\\d\\s\\-\\+]+")) {
            showAlert(AlertType.WARNING, "Validation Error", "Phone number contains invalid characters.");
            return;
        }
        if (maritalGroup.getSelectedToggle() == null) {
            showAlert(AlertType.WARNING, "Validation Error", "Please select a marital status.");
            return;
        }
        if (birthdate.getValue() == null) {
            showAlert(AlertType.WARNING, "Validation Error", "Please select a birthdate.");
            return;
        }
        if (selectedSkills.getItems().isEmpty()) {
            showAlert(AlertType.WARNING, "Validation Error", "Please select at least one skill.");
            return;
        }
        if (coverLetter.getText().isBlank()) {
            showAlert(AlertType.WARNING, "Validation Error", "Cover letter must not be empty.");
            return;
        }
        if (selectedImagePath == null) {
            showAlert(AlertType.WARNING, "Validation Error", "Please upload a profile image.");
            return;
        }

        // ── Build content ──
        RadioButton selectedMarital = (RadioButton) maritalGroup.getSelectedToggle();
        String maritalStatus = selectedMarital.getText();

        StringBuilder sb = new StringBuilder();
        sb.append("===== Job Application =====\n\n");
        sb.append("Full Name    : ").append(tfName.getText()).append("\n");
        sb.append("Address      : ").append(tfAddress.getText()).append("\n");
        sb.append("Phone        : ").append(tfPhone.getText()).append("\n");
        sb.append("Marital Status: ").append(maritalStatus).append("\n");
        sb.append("Birthdate    : ").append(birthdate.getValue().toString()).append("\n");
        sb.append("Image Path   : ").append(selectedImagePath).append("\n");
        sb.append("Skills       : ").append(String.join(", ", selectedSkills.getItems())).append("\n\n");
        sb.append("--- Cover Letter ---\n");
        sb.append(coverLetter.getText()).append("\n");

        // ── Save to file – name + random number to avoid duplicates ──
        String safeName = tfName.getText().trim().replaceAll("\\s+", "_");
        int rand = new Random().nextInt(9000) + 1000;
        String fileName = safeName + "_" + rand + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(sb.toString());
            showAlert(AlertType.INFORMATION, "Success",
                "Application saved successfully!\nFile: " + fileName);
        } catch (IOException ex) {
            showAlert(AlertType.ERROR, "Error", "Failed to save file: " + ex.getMessage());
        }
    }

    // ── Helper ──
    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
