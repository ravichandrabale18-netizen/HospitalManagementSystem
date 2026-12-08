package hospital;

public class Doctor {
    private final String id, name, specialization, phone;

    public Doctor(String id, String name, String specialization, String phone) {
        this.id = id; this.name = name; this.specialization = specialization; this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getPhone() { return phone; }

    public String toLine() {
        return String.join("|", clean(id), clean(name), clean(specialization), clean(phone));
    }

    public static Doctor fromLine(String line) {
        String[] p = line.split("\\|", -1);
        return p.length == 4 ? new Doctor(p[0], p[1], p[2], p[3]) : null;
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").trim();
    }
}
