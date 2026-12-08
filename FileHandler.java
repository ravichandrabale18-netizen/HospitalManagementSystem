package hospital;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private final Path folder = Paths.get("data");

    public FileHandler() {
        try {
            Files.createDirectories(folder);
            for (String file : List.of("patients.txt", "doctors.txt", "appointments.txt")) {
                Path p = folder.resolve(file);
                if (!Files.exists(p)) Files.createFile(p);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot create data files: " + e.getMessage());
        }
    }

    public List<Patient> loadPatients() {
        List<Patient> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(folder.resolve("patients.txt"), StandardCharsets.UTF_8)) {
                Patient p = Patient.fromLine(line);
                if (p != null) result.add(p);
            }
            return result;
        } catch (IOException e) { throw new RuntimeException("Cannot read patients: " + e.getMessage()); }
    }

    public void savePatients(List<Patient> patients) {
        List<String> lines = new ArrayList<>();
        for (Patient p : patients) lines.add(p.toLine());
        save("patients.txt", lines);
    }

    public List<Doctor> loadDoctors() {
        List<Doctor> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(folder.resolve("doctors.txt"), StandardCharsets.UTF_8)) {
                Doctor d = Doctor.fromLine(line);
                if (d != null) result.add(d);
            }
            return result;
        } catch (IOException e) { throw new RuntimeException("Cannot read doctors: " + e.getMessage()); }
    }

    public void saveDoctors(List<Doctor> doctors) {
        List<String> lines = new ArrayList<>();
        for (Doctor d : doctors) lines.add(d.toLine());
        save("doctors.txt", lines);
    }

    public List<String> loadAppointments() {
        try { return new ArrayList<>(Files.readAllLines(folder.resolve("appointments.txt"), StandardCharsets.UTF_8)); }
        catch (IOException e) { throw new RuntimeException("Cannot read appointments: " + e.getMessage()); }
    }

    public void saveAppointments(List<String> appointments) { save("appointments.txt", appointments); }

    private void save(String filename, List<String> lines) {
        try {
            Files.write(folder.resolve(filename), lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) { throw new RuntimeException("Cannot save " + filename + ": " + e.getMessage()); }
    }
}
