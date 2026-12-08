package hospital;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HospitalManagementApp extends Application {
    private final FileHandler files = new FileHandler();
    private final ObservableList<Patient> patients = FXCollections.observableArrayList();
    private final ObservableList<Doctor> doctors = FXCollections.observableArrayList();
    private final ObservableList<String> appointments = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        patients.setAll(files.loadPatients());
        doctors.setAll(files.loadDoctors());
        appointments.setAll(files.loadAppointments());

        Label title = new Label("HOSPITAL MANAGEMENT SYSTEM");
        title.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Patient records • Doctor directory • Appointments");
        subtitle.setStyle("-fx-text-fill: #e1eff7;");
        VBox header = new VBox(5, title, subtitle);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #176b87;");

        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(tab("Patients", patientPage()), tab("Doctors", doctorPage()),
            tab("Appointments", appointmentPage()), tab("Dashboard", dashboard()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane(tabs);
        root.setTop(header);
        Scene scene = new Scene(root, 1000, 650);
        stage.setTitle("Hospital Management System");
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.show();
    }

    private Tab tab(String name, javafx.scene.Node node) {
        Tab t = new Tab(name); t.setContent(node); return t;
    }

    private VBox page(String heading, String note) {
        Label h = new Label(heading);
        h.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #183b4e;");
        Label n = new Label(note);
        n.setStyle("-fx-text-fill: #5e7180;");
        VBox box = new VBox(5, h, n);
        box.setPadding(new Insets(18));
        return box;
    }

    private VBox patientPage() {
        TextField id = field("Patient ID"), name = field("Full name"), age = field("Age");
        ComboBox<String> gender = new ComboBox<>(FXCollections.observableArrayList("Female", "Male", "Other"));
        gender.setPromptText("Gender");
        TextField phone = field("Phone"), disease = field("Condition / reason");
        TextField search = field("Search ID or name");
        Button add = button("Add patient"), delete = button("Delete selected"), clear = button("Clear");

        HBox r1 = new HBox(8, id, name, age, gender);
        HBox r2 = new HBox(8, phone, disease);
        HBox r3 = new HBox(8, add, delete, clear);
        HBox r4 = new HBox(search);
        for (TextField f : List.of(id, name, age, phone, disease, search)) HBox.setHgrow(f, Priority.ALWAYS);
        HBox.setHgrow(gender, Priority.ALWAYS);
        TableView<Patient> table = new TableView<>(patients);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(column("ID", Patient::getId), column("Name", Patient::getName),
            column("Age", Patient::getAge), column("Gender", Patient::getGender),
            column("Phone", Patient::getPhone), column("Condition", Patient::getDisease));

        add.setOnAction(e -> {
            if (empty(id, name, age, phone, disease) || gender.getValue() == null) {
                alert("Missing details", "Fill in all patient fields."); return;
            }
            try {
                int a = Integer.parseInt(age.getText().trim());
                if (a < 0 || a > 125) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                alert("Invalid age", "Enter an age between 0 and 125."); return;
            }
            if (patients.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id.getText().trim()))) {
                alert("Duplicate ID", "Patient ID already exists."); return;
            }
            patients.add(new Patient(id.getText().trim(), name.getText().trim(), age.getText().trim(),
                gender.getValue(), phone.getText().trim(), disease.getText().trim()));
            files.savePatients(new ArrayList<>(patients));
            clear(id, name, age, phone, disease); gender.setValue(null);
        });
        delete.setOnAction(e -> {
            Patient p = table.getSelectionModel().getSelectedItem();
            if (p == null) { alert("Select patient", "Select a row first."); return; }
            if (confirm("Delete " + p.getName() + "?")) {
                patients.remove(p); files.savePatients(new ArrayList<>(patients));
            }
        });
        clear.setOnAction(e -> { clear(id, name, age, phone, disease); gender.setValue(null); });
        search.textProperty().addListener((o, old, value) -> table.setItems(FXCollections.observableArrayList(
            patients.filtered(p -> p.getId().toLowerCase().contains(value.toLowerCase())
                || p.getName().toLowerCase().contains(value.toLowerCase())))));

        VBox content = new VBox(10, page("Patient management", "Register, search, view, and delete patient records."),
            r1, r2, r3, r4, table);
        content.setPadding(new Insets(0, 18, 18, 18));
        return content;
    }

    private VBox doctorPage() {
        TextField id = field("Doctor ID"), name = field("Doctor name");
        TextField specialization = field("Specialization"), phone = field("Phone");
        Button add = button("Add doctor"), delete = button("Delete selected");
        HBox form = new HBox(8, id, name, specialization, phone);
        for (TextField f : List.of(id, name, specialization, phone)) HBox.setHgrow(f, Priority.ALWAYS);
        TableView<Doctor> table = new TableView<>(doctors);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(column("ID", Doctor::getId), column("Name", Doctor::getName),
            column("Specialization", Doctor::getSpecialization), column("Phone", Doctor::getPhone));

        add.setOnAction(e -> {
            if (empty(id, name, specialization, phone)) { alert("Missing details", "Fill in all doctor fields."); return; }
            if (doctors.stream().anyMatch(d -> d.getId().equalsIgnoreCase(id.getText().trim()))) {
                alert("Duplicate ID", "Doctor ID already exists."); return;
            }
            doctors.add(new Doctor(id.getText().trim(), name.getText().trim(),
                specialization.getText().trim(), phone.getText().trim()));
            files.saveDoctors(new ArrayList<>(doctors)); clear(id, name, specialization, phone);
        });
        delete.setOnAction(e -> {
            Doctor d = table.getSelectionModel().getSelectedItem();
            if (d == null) { alert("Select doctor", "Select a row first."); return; }
            if (confirm("Delete " + d.getName() + "?")) {
                doctors.remove(d); files.saveDoctors(new ArrayList<>(doctors));
            }
        });
        VBox content = new VBox(10, page("Doctor management", "Add and maintain doctor details."),
            form, new HBox(8, add, delete), table);
        content.setPadding(new Insets(0, 18, 18, 18));
        return content;
    }

    private VBox appointmentPage() {
        TextField id = field("Appointment ID");
        ComboBox<String> patient = new ComboBox<>();
        for (Patient p : patients) patient.getItems().add(p.getId() + " - " + p.getName());
        patient.setPromptText("Select patient");
        ComboBox<String> doctor = new ComboBox<>();
        for (Doctor d : doctors) doctor.getItems().add(d.getId() + " - " + d.getName());
        doctor.setPromptText("Select doctor");
        DatePicker date = new DatePicker(LocalDate.now());
        TextField time = field("Time"), reason = field("Reason");
        Button add = button("Schedule"), delete = button("Cancel selected");
        HBox form1 = new HBox(8, id, patient, doctor);
        HBox form2 = new HBox(8, date, time, reason);
        for (javafx.scene.Node n : form1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (javafx.scene.Node n : form2.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        TableView<String> table = new TableView<>(appointments);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<String, String> record = new TableColumn<>("Appointment record");
        record.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue()));
        table.getColumns().add(record);

        add.setOnAction(e -> {
            if (id.getText().isBlank() || patient.getValue() == null || doctor.getValue() == null
                || date.getValue() == null || time.getText().isBlank() || reason.getText().isBlank()) {
                alert("Missing details", "Complete all appointment fields."); return;
            }
            if (appointments.stream().anyMatch(a -> a.startsWith(id.getText().trim() + "|"))) {
                alert("Duplicate ID", "Appointment ID already exists."); return;
            }
            String recordText = String.join("|", clean(id.getText()), clean(patient.getValue()),
                clean(doctor.getValue()), date.getValue().toString(), clean(time.getText()), clean(reason.getText()));
            appointments.add(recordText);
            files.saveAppointments(new ArrayList<>(appointments));
            clear(id, time, reason); date.setValue(LocalDate.now());
        });
        delete.setOnAction(e -> {
            String selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Select appointment", "Select a row first."); return; }
            if (confirm("Cancel this appointment?")) {
                appointments.remove(selected); files.saveAppointments(new ArrayList<>(appointments));
            }
        });
        VBox content = new VBox(10, page("Appointments", "Schedule and cancel appointments for registered patients and doctors."),
            form1, form2, new HBox(8, add, delete), table);
        content.setPadding(new Insets(0, 18, 18, 18));
        return content;
    }

    private VBox dashboard() {
        Label p = new Label(), d = new Label(), a = new Label();
        Runnable update = () -> {
            p.setText("Registered patients: " + patients.size());
            d.setText("Doctors: " + doctors.size());
            a.setText("Appointments: " + appointments.size());
        };
        update.run();
        Button refresh = button("Refresh counts");
        refresh.setOnAction(e -> update.run());
        VBox content = new VBox(16, page("Dashboard", "Current record counts."),
            p, d, a, refresh,
            new Label("Data is saved locally in the data folder. This is an educational demo."));
        content.setPadding(new Insets(0, 18, 18, 18));
        return content;
    }

    private <T> TableColumn<T, String> column(String title, java.util.function.Function<T, String> getter) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(getter.apply(v.getValue())));
        return c;
    }

    private TextField field(String prompt) {
        TextField f = new TextField(); f.setPromptText(prompt); return f;
    }

    private Button button(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #176b87; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 14 9 14;");
        return b;
    }

    private boolean empty(TextField... fields) {
        for (TextField f : fields) if (f.getText() == null || f.getText().trim().isEmpty()) return true;
        return false;
    }

    private void clear(TextField... fields) { for (TextField f : fields) f.clear(); }
    private String clean(String s) { return s.replace("|", "/").replace("\n", " ").trim(); }

    private void alert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }

    private boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirm"); a.setHeaderText(null); a.setContentText(message);
        Optional<ButtonType> result = a.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    @Override
    public void stop() {
        files.savePatients(new ArrayList<>(patients));
        files.saveDoctors(new ArrayList<>(doctors));
        files.saveAppointments(new ArrayList<>(appointments));
    }

    public static void main(String[] args) { launch(args); }
}
