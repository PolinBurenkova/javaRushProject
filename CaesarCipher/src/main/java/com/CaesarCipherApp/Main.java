package com.CaesarCipherApp;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.crypto.Cipher;
import javax.xml.validation.Validator;
import java.io.File;

public class Main extends Application {
    private Cipher cipher;
    private FileManager fileManager;
    private Validator validator;
    private BruteForce bruteForce;
    private StatisticalAnalyzer statisticalAnalyzer;

    private TextArea inputTextArea;
    private TextArea outputTextArea;
    private TextField keyField;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        // Инициализация компонентов
        char[] alphabet = createAlphabet();
        cipher = new Cipher(alphabet);
        fileManager = new FileManager();
        validator = new Validator();
        bruteForce = new BruteForce(alphabet);
        statisticalAnalyzer = new StatisticalAnalyzer(alphabet);

        // Создание GUI
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        // Заголовок
        Label titleLabel = new Label("Шифр Цезаря");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Панель с текстовыми областями
        HBox textBoxes = new HBox(10);
        textBoxes.setPrefHeight(400);

        VBox inputBox = createTextAreaBox("Входной текст:", inputTextArea = new TextArea());
        VBox outputBox = createTextAreaBox("Результат:", outputTextArea = new TextArea());
        outputTextArea.setEditable(false);

        textBoxes.getChildren().addAll(inputBox, outputBox);
        HBox.setHgrow(inputBox, Priority.ALWAYS);
        HBox.setHgrow(outputBox, Priority.ALWAYS);

        // Панель управления
        HBox controlPanel = new HBox(10);
        controlPanel.setAlignment(javafx.geometry.Pos.CENTER);

        keyField = new TextField();
        keyField.setPromptText("Ключ (сдвиг)");
        keyField.setPrefWidth(100);

        Button encryptBtn = new Button("Зашифровать");
        Button decryptBtn = new Button("Расшифровать");
        Button bruteForceBtn = new Button("Brute Force");
        Button statisticalBtn = new Button("Стат. анализ");
        Button loadFileBtn = new Button("Загрузить файл");
        Button saveFileBtn = new Button("Сохранить результат");

        controlPanel.getChildren().addAll(
                keyField, encryptBtn, decryptBtn,
                bruteForceBtn, statisticalBtn,
                loadFileBtn, saveFileBtn
        );

        // Статус
        statusLabel = new Label("Готов к работе");
        statusLabel.setStyle("-fx-text-fill: #333333;");

        // Добавление всех элементов
        root.getChildren().addAll(titleLabel, textBoxes, controlPanel, statusLabel);

        // Обработчики событий
        loadFileBtn.setOnAction(e -> loadFile(primaryStage));
        saveFileBtn.setOnAction(e -> saveFile(primaryStage));
        encryptBtn.setOnAction(e -> handleEncrypt());
        decryptBtn.setOnAction(e -> handleDecrypt());
        bruteForceBtn.setOnAction(e -> handleBruteForce());
        statisticalBtn.setOnAction(e -> handleStatisticalAnalysis());

        // Настройка сцены
        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle("Шифр Цезаря");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createTextAreaBox(String label, TextArea textArea) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(5));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5px;");

        Label lbl = new Label(label);
        textArea.setWrapText(true);
        textArea.setPrefHeight(350);

        box.getChildren().addAll(lbl, textArea);
        VBox.setVgrow(textArea, Priority.ALWAYS);
        return box;
    }

    private char[] createAlphabet() {
        return new char[]{
                'а', 'б', 'в', 'г', 'д', 'е', 'ж', 'з',
                'и', 'й', 'к', 'л', 'м', 'н', 'о', 'п',
                'р', 'с', 'т', 'у', 'ф', 'х', 'ц', 'ч',
                'ш', 'щ', 'ъ', 'ы', 'ь', 'э', 'ю', 'я',
                '.', ',', '«', '»', '"', '\'', ':', '!', '?', ' '
        };
    }

    private void loadFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите текстовый файл");
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try {
                String content = fileManager.readFile(file.getAbsolutePath());
                inputTextArea.setText(content);
                statusLabel.setText("Загружен файл: " + file.getName());
            } catch (Exception e) {
                statusLabel.setText("Ошибка загрузки файла: " + e.getMessage());
            }
        }
    }

    private void saveFile(Stage stage) {
        String content = outputTextArea.getText();
        if (content.isEmpty()) {
            statusLabel.setText("Нет данных для сохранения!");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить результат");
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                fileManager.writeFile(content, file.getAbsolutePath());
                statusLabel.setText("Сохранено в: " + file.getName());
            } catch (Exception e) {
                statusLabel.setText("Ошибка сохранения: " + e.getMessage());
            }
        }
    }

    private void handleEncrypt() {
        try {
            String text = inputTextArea.getText();
            int key = Integer.parseInt(keyField.getText());

            if (!validator.isValidKey(key, cipher.getAlphabet())) {
                statusLabel.setText("Неверный ключ! Допустимый диапазон: 0-" + (cipher.getAlphabet().length - 1));
                return;
            }

            String result;
            result = cipher.encrypt(text, key);
            outputTextArea.setText(result);
            statusLabel.setText("Текст зашифрован с ключом " + key);
        } catch (NumberFormatException e) {
            statusLabel.setText("Введите числовой ключ!");
        }
    }

    private void handleDecrypt() {
        try {
            String text = inputTextArea.getText();
            int key = Integer.parseInt(keyField.getText());

            if (!validator.isValidKey(key, cipher.getAlphabet())) {
                statusLabel.setText("Неверный ключ!");
                return;
            }

            String result = cipher.decrypt(text, key);
            outputTextArea.setText(result);
            statusLabel.setText("Текст расшифрован с ключом " + key);
        } catch (NumberFormatException e) {
            statusLabel.setText("Введите числовой ключ!");
        }
    }

    private void handleBruteForce() {
        String text = inputTextArea.getText();
        if (text.isEmpty()) {
            statusLabel.setText("Введите текст для анализа!");
            return;
        }

        String result = bruteForce.decryptByBruteForce(text);
        outputTextArea.setText(result);
        statusLabel.setText("Расшифровка методом Brute Force выполнена");
    }

    private void handleStatisticalAnalysis() {
        String text = inputTextArea.getText();
        if (text.isEmpty()) {
            statusLabel.setText("Введите текст для анализа!");
            return;
        }

        String result = statisticalAnalyzer.decryptByStatisticalAnalysis(text);
        outputTextArea.setText(result);
        statusLabel.setText("Расшифровка методом статистического анализа выполнена");
    }

    public static void main(String[] args) {
        launch(args);
    }
}