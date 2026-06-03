package hu.unideb.inf.studytrackerapp.controller;

import hu.unideb.inf.studytrackerapp.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * A Study Tracker alkalmazás vezérlője.
 * Az összes felhasználói interakciót kezeli..
 */
public class StudyTrackerController implements Initializable {


    //Felső réteg, a tanulási session megadásához kapcsolódó input mezők.
    @FXML
    private TextField subjectTextField;

    @FXML
    private TextField minutesTextField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Button addSessionButton;

    //Középső réteg, a hozzáadott tanulási sessionok táblázatos megjelenítéséért felel.
    @FXML
    private TableView<StudySession> sessionsTable;

    @FXML
    private TableColumn<StudySession, String> subjectColumn;

    @FXML
    private TableColumn<StudySession, Integer> minutesColumn;

    @FXML
    private TableColumn<StudySession, LocalDate> dateColumn;

    @FXML
    private Button deleteButton;

    //Alsó réteg, a hozzáadott tárgyak különböző statisztikai megjelenítésekért felel, illetve a JSON mentésért és betöltésért.
    @FXML
    private Label totalMinutesLabel;

    @FXML
    private Label mostStudiedLabel;

    @FXML
    private PieChart distributionChart;

    @FXML
    private Button saveButton;

    @FXML
    private Button loadButton;




    private StudyTrackerModel model;

    private ObservableList<StudySession> observableSessions;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new StudyTrackerModel();
        
        // Létrehozunk egy üres, observable listát.
        observableSessions = FXCollections.observableArrayList();

        setupTableView();
        setupDatePicker();

        updateUIFromModel();
    }

    /**
     * A táblázat oszlopainak beállítása.
     */
    private void setupTableView() {
        // Táblázat oszlopainak összekapcsolása a StudySession class különböző paramétereivel.
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject"));
        minutesColumn.setCellValueFactory(new PropertyValueFactory<>("minutes"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        sessionsTable.setItems(observableSessions);
    }

    /**
     * Legyen a mai dátum az alapértelmezett.
     * Indokolt, mivel ideális esetben egy mai session-t szeretnénk hozzáadni.
     * Ettől függetlenül a kód nem utasítja el a mainál korábbi dátumokat, ha utólagosan logolnánk.
     */
    private void setupDatePicker() {
        datePicker.setValue(LocalDate.now());
    }

    /**
     * Az Add Session megnyomásakor fut le.
     * Lekéri, és ellenőrzi, hogy ki van-e töltve minden, illetve az adatok helyességét is.
     */
    @FXML
    private void onAddSessionClicked() {
        try {
            // Értékek lekérése az input mezőkből
            String subject = subjectTextField.getText().trim();
            String minutesStr = minutesTextField.getText().trim();
            LocalDate date = datePicker.getValue();

            if (subject.isEmpty()) {
                showAlert("Hiba", "Kérjük, adjon meg egy tantárgy nevet!");
                return;
            }

            if (minutesStr.isEmpty()) {
                showAlert("Hiba", "Kérjük, adja meg a percek számát!");
                return;
            }

            int minutes;
            try {
                minutes = Integer.parseInt(minutesStr);
            } catch (NumberFormatException e) {
                showAlert("Hiba", "A percek egész szám kell, hogy legyen!");
                return;
            }

            if (date == null) {
                showAlert("Hiba", "Kérjük, válasszon egy dátumot!");
                return;
            }

            // Új session létrehozása, és hozzáadása a listához. Meghívja a StudyTrackerModel addSession() metódusát.
            StudySession newSession = new StudySession(subject, minutes, date);
            model.addSession(newSession);

            // Táblázat frissítése
            observableSessions.clear();
            observableSessions.addAll(model.getSessions());

            // Input mezők tartalmának törlése
            clearInputFields();
            
            // Statisztika és diagram frissítése
            updateStatistics();
            updatePieChart();

        } catch (NegativeTimeException e) {
            showAlert("Hiba", "A percek száma nagyobb kell legyen mint 0!");
        }
    }

    /**
     * A Delete Selected megnyomásakor fut le.
     */
    @FXML
    private void onDeleteSelectedClicked() {
        // Kiválasztott sor lekérése
        StudySession selectedSession = sessionsTable.getSelectionModel().getSelectedItem();
        
        // Ellenőrzi, hogy van-e kiválasztva
        if (selectedSession == null) {
            showAlert("Hiba", "Kérjük, válasszon ki egy munkamenetet!");
            return;
        }

        // Eltávolítás
        model.removeSession(selectedSession);
        observableSessions.remove(selectedSession);

        // Statisztika és diagram frissítése
        updateStatistics();
        updatePieChart();
    }

    /**
     * A Save to JSON gomb megnyomásakor fut le.
     */
    @FXML
    private void onSaveClicked() {
        try {
            model.saveToJson();
            showAlert("Siker", "Munkamenetek sikeresen mentve!");
        } catch (IOException e) {
            showAlert("Hiba", "Mentés sikertelen: " + e.getMessage());
        }
    }

    /**
     * A Load from JSON gomb megnyomásakor fut le.
     */
    @FXML
    private void onLoadClicked() {
        try {
            model.loadFromJson();
            updateUIFromModel();
            showAlert("Siker", "Munkamenetek sikeresen betöltve!");
        } catch (IOException e) {
            showAlert("Hiba", "Betöltés sikertelen: " + e.getMessage());
        }
    }

    /**
     * A kezelőfelület frissítése a model adataiból
     */
    private void updateUIFromModel() {
        observableSessions.clear();
        observableSessions.addAll(model.getSessions());
        updateStatistics();
        updatePieChart();
    }

    /**
     * A statisztikák frissítése
     */
    private void updateStatistics() {
        // Összes perc lekérése
        int totalMinutes = model.getTotalMinutes();
        totalMinutesLabel.setText(totalMinutes + " perc");

        // Legtöbbet tanult tantárgy lekérése
        String mostStudied = model.getMostStudiedSubject();
        if (mostStudied != null) {
            mostStudiedLabel.setText(mostStudied);
        } else {
            mostStudiedLabel.setText("N/A");
        }
    }

    /**
     * A kördiagram frissítése
     */
    private void updatePieChart() {
        // Régi adatok törlése
        distributionChart.getData().clear();

        // Eloszlás lekérése a modellből
        Map<String, Integer> distribution = model.getSubjectDistribution();
        
        // Tortadiagram adatok létrehozása
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        // Minden tantárgy hozzáadása a diagramhoz
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            pieData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        // Adatok és cím beállítása
        distributionChart.setData(pieData);
        distributionChart.setTitle("Tanulási Eloszlás");
    }

    private void clearInputFields() {
        subjectTextField.clear();
        minutesTextField.clear();
        datePicker.setValue(LocalDate.now());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
