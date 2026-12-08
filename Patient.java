package hospital;

public class Patient {
    private final String id, name, age, gender, phone, disease;

    public Patient(String id, String name, String age, String gender, String phone, String disease) {
        this.id = id; this.name = name; this.age = age;
        this.gender = gender; this.phone = phone; this.disease = disease;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAge() { return age; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public String getDisease() { return disease; }

    public String toLine() {
        return String.join("|", clean(id), clean(name), clean(age), clean(gender), clean(phone), clean(disease));
    }

    public static Patient fromLine(String line) {
        String[] p = line.split("\\|", -1);
        return p.length == 6 ? new Patient(p[0], p[1], p[2], p[3], p[4], p[5]) : null;
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").trim();
    }
}
