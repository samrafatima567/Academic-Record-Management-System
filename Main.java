import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;


class Rec implements Serializable { private static final long serialVersionUID = 1L; int id; }

abstract class Person extends Rec {
    String name, email;
    abstract String code();
}

class Student extends Person {
    private static final long serialVersionUID = 1L;
    String roll, phone, sec = "A"; int sem, dept, batch;
    Student(int id, String roll, String name, String email, String phone, int sem, int dept) {
        this.id = id; this.roll = roll; this.name = name; this.email = email; this.phone = phone; this.sem = sem; this.dept = dept;
        this.batch = Main.YEAR - (sem - 1) / 2;   // admission year follows from the semester
    }
    String code() { return roll; }
}

class Teacher extends Person {
    String emp; int dept;
    Teacher(int id, String emp, String name, String email, int dept) {
        this.id = id; this.emp = emp; this.name = name; this.email = email; this.dept = dept;
    }
    String code() { return emp; }
}

class Dept extends Rec { String code, name; Dept(int id, String c, String n) { this.id = id; code = c; name = n; } }
class Course extends Rec { private static final long serialVersionUID = 1L; String code, name; int cr, teacher, dept, level;
    Course(int id, String c, String n, int cr, int t) { this.id = id; code = c; name = n; this.cr = cr; teacher = t; }
    Course(int id, String c, String n, int cr, int t, int dept, int level) { this(id, c, n, cr, t); this.dept = dept; this.level = level; } }
class Semester extends Rec { String name, status; Semester(int id, String n, String s) { this.id = id; name = n; status = s; } }
class Offering extends Rec { int course, teacher, sem, max; String sec, status;
    Offering(int id, int c, int t, int sem, String sec, int max, String st) {
        this.id = id; course = c; teacher = t; this.sem = sem; this.sec = sec; this.max = max; status = st; } }
class Room extends Rec { String no, bld, type; int cap;
    Room(int id, String no, String b, int cap, String t) { this.id = id; this.no = no; bld = b; this.cap = cap; type = t; } }
class Enrollment extends Rec { int student, offering; String date;
    Enrollment(int id, int s, String d, int o) { this.id = id; student = s; date = d; offering = o; } }
class Slot extends Rec { int offering, room; String day, from, to;
    Slot(int id, int o, int r, String d, String f, String t) { this.id = id; offering = o; room = r; day = d; from = f; to = t; } }
class Assessment extends Rec { int offering, total; String title, type, date;
    Assessment(int id, int o, String t, String ty, int total, String d) { this.id = id; offering = o; title = t; type = ty; this.total = total; date = d; } }

class Notice extends Rec {
    private static final long serialVersionUID = 1L;
    String title, body, kind, stamp, sec = ""; int author, dept, batch;
    final Set<String> readBy = new HashSet<>();
}

class Material extends Rec {
    private static final long serialVersionUID = 1L;
    String title, desc, type, stamp, link = "", file = "", sec = ""; int author, offering, dept, batch;
}

class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    String username, role; int refId; byte[] salt, hash; int failed;
}

class Item {
    final int id; final String label;
    Item(int id, String label) { this.id = id; this.label = label; }
    public String toString() { return label; }
}

class Overall {
    int present, total, courses, credits; double got, max, gpPoints; int gradedCredits;
    double att()   { return total == 0 ? Double.NaN : 100.0 * present / total; }
    double score() { return max == 0 ? Double.NaN : 100.0 * got / max; }
    double gpa()   { return gradedCredits == 0 ? Double.NaN : gpPoints / gradedCredits; }
}

final class Grades {
    static String grade(double p)  { return p >= 85 ? "A" : p >= 70 ? "B" : p >= 60 ? "C" : p >= 50 ? "D" : "F"; }
    static double points(double p) { return p >= 85 ? 4 : p >= 70 ? 3 : p >= 60 ? 2 : p >= 50 ? 1 : 0; }
}

final class Theme {
    final String name; final boolean dark;
    final Color bg, card, tx, mu, bd, pr, ok, bad, wa, g1, g2;
    Theme(String name, boolean dark, int bg, int card, int tx, int mu, int bd, int pr, int ok, int bad, int wa, int g1, int g2) {
        this.name = name; this.dark = dark;
        this.bg = new Color(bg); this.card = new Color(card); this.tx = new Color(tx); this.mu = new Color(mu); this.bd = new Color(bd);
        this.pr = new Color(pr); this.ok = new Color(ok); this.bad = new Color(bad); this.wa = new Color(wa);
        this.g1 = new Color(g1); this.g2 = new Color(g2);
    }

    static final Theme[] ALL = {

        new Theme("Indigo",  false, 0xf5f6fa, 0xffffff, 0x1d2433, 0x6b7385, 0xe3e6ee, 0x3b5bdb, 0x2f9e44, 0xe03131, 0xf08c00, 0x364fc7, 0x5c7cfa),
        new Theme("Indigo Dark", true,  0x0e121b, 0x181e2c, 0xe8ebf3, 0x939bb0, 0x2a3246, 0x6c8cff, 0x51cf66, 0xff6b6b, 0xffa94d, 0x121a33, 0x3b4a8f),
        new Theme("Blue",    false, 0xf1f5fb, 0xffffff, 0x14263d, 0x5f7189, 0xdce5f2, 0x1971c2, 0x2f9e44, 0xe03131, 0xf08c00, 0x0b3d91, 0x3b82f6),
        new Theme("Blue Dark", true, 0x0b1522, 0x132235, 0xe6eefa, 0x8fa3bd, 0x233752, 0x4dabf7, 0x51cf66, 0xff6b6b, 0xffa94d, 0x0a2a5c, 0x1c6ed5),
        new Theme("Green",   false, 0xf2f9f5, 0xffffff, 0x15281e, 0x5b7767, 0xdaeadf, 0x0c9a6e, 0x2f9e44, 0xe03131, 0xf08c00, 0x08704f, 0x38d9a9),
        new Theme("Green Dark", true, 0x0b1511, 0x13211a, 0xe5f3ea, 0x8aa595, 0x23382d, 0x38d9a9, 0x69db7c, 0xff6b6b, 0xffa94d, 0x063a2a, 0x0c9a6e),
        new Theme("Red",     false, 0xfcf4f4, 0xffffff, 0x2b1a1a, 0x8a6b6b, 0xf0dddd, 0xd9363e, 0x2f9e44, 0x8f1d24, 0xf08c00, 0x9f1c2b, 0xf0686e),
        new Theme("Red Dark", true, 0x170d0e, 0x241618, 0xf5e6e7, 0xb09396, 0x3d2528, 0xf0686e, 0x69db7c, 0xff9a9a, 0xffa94d, 0x4a0f17, 0xc92a3a),
        new Theme("Sky Blue",false, 0xf0f8fd, 0xffffff, 0x0c2a3e, 0x587a90, 0xd6eaf6, 0x0b93d8, 0x2f9e44, 0xe03131, 0xf08c00, 0x0277bd, 0x7dd3fc),
        new Theme("Sky Blue Dark", true, 0x0a1720, 0x112431, 0xe3f1fa, 0x86a6ba, 0x1f3a4c, 0x38bdf8, 0x69db7c, 0xff6b6b, 0xffa94d, 0x053a57, 0x0b93d8),
    };
    static final File FILE = new File("arms_theme.txt");
    static Theme current = ALL[0];

    void apply() {
        UI.BG = bg; UI.CARD = card; UI.TX = tx; UI.MU = mu; UI.BD = bd; UI.PR = pr; UI.OK = ok; UI.BAD = bad; UI.WA = wa;
        UI.G1 = g1; UI.G2 = g2; UI.DARK = dark; current = this;
        UI.ONPR = dark ? new Color(0x0b1020) : Color.WHITE;
        UI.refreshDefaults();
    }

    static void load() {
        Theme pick = ALL[0];
        if (FILE.exists()) {
            try (BufferedReader r = new BufferedReader(new FileReader(FILE))) {
                String n = r.readLine();
                if ("Dark".equals(n)) n = "Indigo Dark";   
                for (Theme t : ALL) if (t.name.equals(n)) pick = t;
            } catch (IOException ignored) { }
        }
        pick.apply();
    }

    static void save() {
        try (PrintWriter w = new PrintWriter(new FileWriter(FILE))) { w.println(current.name); }
        catch (IOException e) { System.err.println("Could not save theme: " + e.getMessage()); }
    }
}

final class Auth {
    static byte[] newSalt() { byte[] s = new byte[16]; new SecureRandom().nextBytes(s); return s; }
    static byte[] hash(String pw, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(pw.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    static void setPassword(Account a, String pw) { a.salt = newSalt(); a.hash = hash(pw, a.salt); }
    static boolean check(Account a, String pw) { return MessageDigest.isEqual(a.hash, hash(pw, a.salt)); }
}

class DB implements Serializable {
    private static final long serialVersionUID = 2L;
    final Map<Integer, Dept> departments = new LinkedHashMap<>();
    final Map<Integer, Teacher> teachers = new LinkedHashMap<>();
    final Map<Integer, Student> students = new LinkedHashMap<>();
    final Map<Integer, Course> courses = new LinkedHashMap<>();
    final Map<Integer, Semester> semesters = new LinkedHashMap<>();
    final Map<Integer, Offering> offerings = new LinkedHashMap<>();
    final Map<Integer, Room> rooms = new LinkedHashMap<>();
    final Map<Integer, Enrollment> enrollments = new LinkedHashMap<>();
    final Map<Integer, Slot> slots = new LinkedHashMap<>();
    final Map<Integer, Assessment> assessments = new LinkedHashMap<>();
    final Map<Integer, Notice> notices = new LinkedHashMap<>();
    final Map<Integer, Material> materials = new LinkedHashMap<>();
    final Map<Integer, TreeMap<String, Character>> att = new HashMap<>();
    final Map<Integer, Map<Integer, Double>> marks = new HashMap<>();
    final Map<String, Account> accounts = new HashMap<>();
    final ArrayDeque<String> activity = new ArrayDeque<>();
    int nextId = 1000;

    int newId() { return nextId++; }
    <T extends Rec> T put(Map<Integer, T> m, T r) { m.put(r.id, r); return r; }

    void log(String msg) {
        activity.addLast(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ENGLISH)) + "  " + msg);
        while (activity.size() > 60) activity.pollFirst();
    }

    String offShort(Offering o) { Course c = courses.get(o.course); return c.code + " · " + c.name; }
    String offName(Offering o) { return offShort(o) + " (" + o.sec + ") – " + semesters.get(o.sem).name; }

    List<Enrollment> enrOf(int offering) {
        List<Enrollment> r = new ArrayList<>();
        for (Enrollment e : enrollments.values()) if (e.offering == offering) r.add(e);
        return r;
    }
    List<Enrollment> enrOfStudent(int student) {
        List<Enrollment> r = new ArrayList<>();
        for (Enrollment e : enrollments.values()) if (e.student == student) r.add(e);
        return r;
    }

    double attPct(int enr) {
        TreeMap<String, Character> m = att.get(enr);
        if (m == null || m.isEmpty()) return Double.NaN;
        int p = 0;
        for (char c : m.values()) if (c == 'P') p++;
        return 100.0 * p / m.size();
    }

    double[] score(int enr) {
        double got = 0, tot = 0;
        Map<Integer, Double> m = marks.get(enr);
        if (m != null) for (Map.Entry<Integer, Double> e : m.entrySet()) {
            Assessment a = assessments.get(e.getKey());
            if (a != null) { got += e.getValue(); tot += a.total; }
        }
        return new double[]{got, tot, tot > 0 ? 100.0 * got / tot : Double.NaN};
    }

    Overall overall(int student) {
        Overall o = new Overall();
        for (Enrollment e : enrOfStudent(student)) {
            Offering off = offerings.get(e.offering); Course c = courses.get(off.course);
            o.courses++; o.credits += c.cr;
            TreeMap<String, Character> m = att.get(e.id);
            if (m != null) for (char ch : m.values()) { o.total++; if (ch == 'P') o.present++; }
            double[] sc = score(e.id);
            o.got += sc[0]; o.max += sc[1];
            if (sc[1] > 0) { o.gpPoints += Grades.points(sc[2]) * c.cr; o.gradedCredits += c.cr; }
        }
        return o;
    }

    Account addAccount(String username, String role, int refId, String password) {
        Account a = new Account();
        a.username = username.toUpperCase(); a.role = role; a.refId = refId;
        Auth.setPassword(a, password);
        accounts.put(a.username, a);
        return a;
    }
}

final class Seeder {
    static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    static final String[][] PERIODS = {{"08:30", "10:00"}, {"10:00", "11:30"}, {"11:30", "13:00"}, {"14:00", "15:30"}, {"15:30", "17:00"}};
    static final String[] FIRST = {"Ayaan", "Zara", "Hassan", "Mahnoor", "Daniyal", "Hira", "Saad", "Laiba", "Moiz", "Areeba", "Talha", "Noor", "Rayyan",
            "Sehrish", "Faizan", "Eman", "Shahzaib", "Mehwish", "Danish", "Anam", "Huzaifa", "Kinza", "Arham", "Maham", "Waqas", "Rida", "Osama", "Sumaiya", "Haris", "Pareesha"};
    static final String[] LAST = {"Memon", "Soomro", "Shaikh", "Lashari", "Chandio", "Abro", "Jatoi", "Siddiqui", "Khan", "Qureshi", "Ansari", "Baloch", "Mirza", "Hashmi", "Farooqui", "Bhatti"};

    static String firstName(String n) { return n.replaceAll("^(Dr|Mr|Ms|Mrs)\\.?\\s+", "").trim().split("\\s+")[0]; }

    static int freeRoom(List<Room> rooms, boolean[][][] busy, int day, int p, String type) {
        for (int i = 0; i < rooms.size(); i++) if (rooms.get(i).type.equals(type) && !busy[i][day][p]) return i;
        return -1;
    }
    static Offering offOf(DB d, String code, String sec) {
        for (Offering o : d.offerings.values()) if (d.courses.get(o.course).code.equals(code) && o.sec.equals(sec)) return o;
        return null;
    }
    static void notice(DB d, int id, String kind, String title, String body, String stamp, int author, int dept, int batch, String sec) {
        Notice n = new Notice(); n.id = id; n.kind = kind; n.title = title; n.body = body; n.stamp = stamp; n.author = author; n.dept = dept; n.batch = batch; n.sec = sec;
        d.put(d.notices, n);
    }
    static void material(DB d, int id, String title, String desc, String type, String link, String code, String sec, String stamp, int dept, int batch, String audSec) {
        Offering o = offOf(d, code, sec);
        Material m = new Material(); m.id = id; m.title = title; m.desc = desc; m.type = type; m.link = link; m.stamp = stamp;
        m.offering = o.id; m.author = o.teacher; m.dept = dept; m.batch = batch; m.sec = audSec;
        d.put(d.materials, m);
    }

    static DB seed() {
        DB d = new DB(); Main.db = d; d.nextId = 5000;
        String[][] dep = {{"SE", "Software Engineering"}, {"CS", "Computer Science"}, {"CY", "Cybersecurity"}, {"AI", "Artificial Intelligence"}};
        for (int i = 0; i < dep.length; i++) d.put(d.departments, new Dept(i + 1, dep[i][0], dep[i][1]));

        Object[][] tch = {
            {1, "Dr. Nadia Ahmed", "nadia@example.com", 2}, {2, "Mr. Ahmed Raza", "ahmed@example.com", 3},
            {3, "Ms. Hina Malik", "hina@example.com", 4}, {4, "Mr. Ali Hassan", "ali.hassan@example.com", 1},
            {5, "Dr. Sana Iqbal", "sana.iqbal@example.com", 1}, {6, "Mr. Bilal Sheikh", "bilal.sheikh@example.com", 1}, {7, "Ms. Maryam Zafar", "maryam.zafar@example.com", 1},
            {8, "Dr. Farhan Siddiqui", "farhan.siddiqui@example.com", 2}, {9, "Ms. Rabia Anwar", "rabia.anwar@example.com", 2}, {10, "Mr. Kamran Yousuf", "kamran.yousuf@example.com", 2},
            {11, "Dr. Zainab Qureshi", "zainab.qureshi@example.com", 3}, {12, "Mr. Hamza Tariq", "hamza.tariq@example.com", 3}, {13, "Ms. Iqra Javed", "iqra.javed@example.com", 3},
            {14, "Dr. Usman Ghani", "usman.ghani@example.com", 4}, {15, "Ms. Sadia Pervaiz", "sadia.pervaiz@example.com", 4}, {16, "Mr. Asad Mehmood", "asad.mehmood@example.com", 4}};
        Map<Integer, List<Integer>> deptTeachers = new HashMap<>();
        for (Object[] t : tch) {
            int no = (Integer) t[0];
            Teacher te = d.put(d.teachers, new Teacher(no, String.format("T%03d", no), (String) t[1], (String) t[2], (Integer) t[3]));
            d.addAccount(te.emp, "Teacher", te.id, firstName(te.name) + "@" + te.emp);
            deptTeachers.computeIfAbsent(te.dept, k -> new ArrayList<>()).add(no);
        }

        String[][][] cat = {
            {{"SEC301", "Software Requirements Engineering", "3"}, {"SEC302", "Object Oriented Analysis and Design", "3"}, {"SEC303", "Data Structures and Algorithms", "4"}, {"SEC304", "Database Systems", "3"},
             {"SEC501", "Software Architecture and Design", "3"}, {"SEC502", "Software Testing and Quality Assurance", "3"}, {"SEC503", "Web Engineering", "3"}, {"SEC504", "Software Project Management", "3"}},
            {{"CSC301", "Database Management System", "3"}, {"CSC302", "Data Structures", "4"}, {"CSC303", "Object Oriented Programming", "3"}, {"CSC304", "Discrete Structures", "3"},
             {"CSC501", "Operating Systems", "4"}, {"CSC502", "Computer Networks", "3"}, {"CSC503", "Theory of Automata", "3"}, {"CSC504", "Analysis of Algorithms", "3"}},
            {{"CYC301", "Network Security", "3"}, {"CYC302", "Cryptography Fundamentals", "3"}, {"CYC303", "Secure Programming", "4"}, {"CYC304", "Database Security", "3"},
             {"CYC501", "Ethical Hacking", "3"}, {"CYC502", "Digital Forensics", "3"}, {"CYC503", "Malware Analysis", "3"}, {"CYC504", "Security Risk Management", "3"}},
            {{"AIC301", "Machine Learning Fundamentals", "4"}, {"AIC302", "Probability and Statistics", "3"}, {"AIC303", "Python for Artificial Intelligence", "3"}, {"AIC304", "Data Structures", "3"},
             {"AIC501", "Deep Learning", "4"}, {"AIC502", "Natural Language Processing", "3"}, {"AIC503", "Computer Vision", "3"}, {"AIC504", "Knowledge Representation", "3"}}};
        Set<Integer> labCourses = new HashSet<>();
        int cid = 1;
        for (int di = 0; di < cat.length; di++) {
            List<Integer> tl = deptTeachers.get(di + 1);
            for (int ci = 0; ci < cat[di].length; ci++) {
                String[] r = cat[di][ci];
                Course c = d.put(d.courses, new Course(cid++, r[0], r[1], Integer.parseInt(r[2]), tl.get(ci % 4), di + 1, ci < 4 ? 3 : 5));
                if (ci % 2 == 0) labCourses.add(c.id);  
            }
        }
        d.put(d.semesters, new Semester(1, "Fall 2026", "Active"));
        d.put(d.semesters, new Semester(2, "Spring 2027", "Upcoming"));

        Object[][] rm = {{"A-101", 45, "Classroom"}, {"A-102", 45, "Classroom"}, {"A-103", 40, "Classroom"}, {"A-104", 40, "Classroom"}, {"A-105", 40, "Classroom"}, {"A-106", 35, "Classroom"},
                {"B-201", 30, "Laboratory"}, {"B-202", 30, "Laboratory"}, {"B-203", 25, "Laboratory"}, {"C-301", 80, "Seminar Hall"}};
        int rid = 1;
        for (Object[] r : rm) d.put(d.rooms, new Room(rid++, (String) r[0], ((String) r[0]).startsWith("A") ? "Main Academic Block" : ((String) r[0]).startsWith("B") ? "Computer Science Block" : "Administration Block", (Integer) r[1], (String) r[2]));

        int oid = 1;
        for (Course c : d.courses.values())
            for (String sec : c.level == 3 ? new String[]{"A", "B"} : new String[]{"A"})
                d.put(d.offerings, new Offering(oid++, c.id, c.teacher, 1, sec, 45, "Open"));

        List<Room> rooms = new ArrayList<>(d.rooms.values());
        boolean[][][] roomBusy = new boolean[rooms.size()][5][5];
        Map<String, boolean[][]> gBusy = new HashMap<>(); Map<Integer, boolean[][]> tBusy = new HashMap<>();
        Map<String, int[]> gLoad = new HashMap<>(); Map<Integer, int[]> tLoad = new HashMap<>();
        List<Offering> ol = new ArrayList<>(d.offerings.values());
        int[] firstDay = new int[ol.size()];
        int slotId = 1;
        for (int s = 0; s < 2; s++)
            for (int k = 0; k < ol.size(); k++) {
                Offering o = ol.get(k); Course c = d.courses.get(o.course);
                String gk = c.dept + "-" + c.level + "-" + o.sec;
                boolean[][] gb = gBusy.computeIfAbsent(gk, x -> new boolean[5][5]), tb = tBusy.computeIfAbsent(o.teacher, x -> new boolean[5][5]);
                int[] gl = gLoad.computeIfAbsent(gk, x -> new int[5]), tl = tLoad.computeIfAbsent(o.teacher, x -> new int[5]);
                String want = s == 1 && labCourses.contains(c.id) ? "Laboratory" : "Classroom", other = want.equals("Laboratory") ? "Classroom" : "Laboratory";
                int best = Integer.MAX_VALUE, bd = -1, bp = -1, br = -1;
                for (int day = 0; day < 5; day++)
                    for (int p = 0; p < 5; p++) {
                        if (gb[day][p] || tb[day][p]) continue;
                        int room = freeRoom(rooms, roomBusy, day, p, want);
                        if (room < 0) room = freeRoom(rooms, roomBusy, day, p, other);
                        if (room < 0) continue;
                        int score = tl[day] * 12 + gl[day] * 8 + (day * 7 + p * 3 + k * 5) % 5;
                        if (s == 1) { if (day == firstDay[k]) score += 100; else if (Math.abs(day - firstDay[k]) < 2) score += 30; }
                        if (score < best) { best = score; bd = day; bp = p; br = room; }
                    }
                if (bd < 0) throw new IllegalStateException("Timetable could not be generated");
                gb[bd][bp] = tb[bd][bp] = roomBusy[br][bd][bp] = true; gl[bd]++; tl[bd]++;
                if (s == 0) firstDay[k] = bd;
                d.put(d.slots, new Slot(slotId++, o.id, rooms.get(br).id, DAYS[bd], PERIODS[bp][0], PERIODS[bp][1]));
            }

        String[] types = {"Quiz", "Assignment", "Midterm", "Project", "Final"};
        String[] names = {"Quiz 1", "Assignment 1", "Midterm", "Project", "Final"};
        int[] totals = {10, 20, 30, 20, 50};
        String[] dates = {"2026-10-15", "2026-10-25", "2026-11-10", "2026-12-05", "2027-01-05"};
        Map<Integer, List<Assessment>> asOf = new HashMap<>();
        int aid = 1;
        for (Offering o : d.offerings.values())
            for (int i = 0; i < 5; i++)
                asOf.computeIfAbsent(o.id, x -> new ArrayList<>()).add(d.put(d.assessments, new Assessment(aid++, o.id, d.courses.get(o.course).code + " " + names[i], types[i], totals[i], dates[i])));

        String[] prog = {"BSSW", "BSCS", "BSCY", "BSAI"};
        Object[][] demo = {
            {1, "25BSSW061", "Samra Fatima", "samra@example.com", "03001234567", 3, 1, "A", "Samra@061"},
            {2, "25BSCS015", "Alisher Chohan", "alisher@example.com", "03011234567", 3, 2, "A", "Alisher@015"},
            {3, "25BSCY017", "Umar Ahmed", "umar@example.com", "03021234567", 3, 3, "A", "Umar@017"},
            {4, "25BSAI022", "Ayesha Khan", "ayesha@example.com", "03031234567", 3, 4, "A", "Ayesha@022"},
            {5, "25BSSW030", "Fatima Noor", "fatima@example.com", "03041234567", 3, 1, "B", "Fatima@030"}};
        Map<String, Integer> cnt = new HashMap<>(); Set<String> emails = new HashSet<>();
        for (Object[] x : demo) {
            Student s = d.put(d.students, new Student((Integer) x[0], (String) x[1], (String) x[2], (String) x[3], (String) x[4], (Integer) x[5], (Integer) x[6]));
            s.sec = (String) x[7]; d.addAccount(s.roll, "Student", s.id, (String) x[8]);
            cnt.merge(s.dept + "-" + s.sem + "-" + s.sec, 1, Integer::sum); emails.add(s.email);
        }
        int sid = 6, n = 0;
        int[][] groups = {{3, 0}, {3, 1}, {5, 0}};
        for (int dept = 1; dept <= 4; dept++)
            for (int[] g : groups) {
                int sem = g[0]; String sec = g[1] == 0 ? "A" : "B", key = dept + "-" + sem + "-" + sec;
                String pre = String.format("%02d", (Main.YEAR - (sem - 1) / 2) % 100) + prog[dept - 1];
                while (cnt.getOrDefault(key, 0) < 5) {
                    String fn = FIRST[n % FIRST.length], ln = LAST[(n * 5 + n / FIRST.length * 3) % LAST.length];
                    int ser = 1; String roll;
                    while (d.accounts.containsKey(roll = pre + String.format("%03d", ser))) ser++;
                    String em = (fn + "." + ln + String.format("%03d", ser)).toLowerCase() + "@example.com";
                    while (!emails.add(em)) em = em.replace("@", "x@");
                    String ph = String.format("03%02d%07d", 10 + n % 9, 1000000 + (n * 7919 + 12345) % 9000000);
                    Student s = d.put(d.students, new Student(sid++, roll, fn + " " + ln, em, ph, sem, dept));
                    s.sec = sec; d.addAccount(roll, "Student", s.id, fn + "@" + roll.substring(roll.length() - 3));
                    cnt.merge(key, 1, Integer::sum); n++;
                }
            }

        Map<Integer, Set<String>> meet = new HashMap<>();
        for (Slot sl : d.slots.values()) meet.computeIfAbsent(sl.offering, k -> new HashSet<>()).add(sl.day);
        double[] demoPresence = {0, .90, .80, .72, .84, .93}, demoAbility = {0, .88, .82, .72, .92, .86};
        int eid = 1;
        for (Student s : d.students.values()) {
            Random sr = new Random(1000L + s.id);
            double presence = s.id <= 5 ? demoPresence[s.id] : .62 + .36 * sr.nextDouble();
            double ability = s.id <= 5 ? demoAbility[s.id] : .50 + .45 * sr.nextDouble();
            for (Offering o : d.offerings.values()) {
                Course c = d.courses.get(o.course);
                if (c.dept != s.dept || c.level != s.sem || !o.sec.equals(s.sec)) continue;
                Enrollment e = d.put(d.enrollments, new Enrollment(eid++, s.id, "2026-10-01", o.id));
                Random rnd = new Random(7L * e.id + 3);
                Map<Integer, Double> m = new HashMap<>();
                List<Assessment> al = asOf.get(o.id);
                for (int k = 0; k < 4; k++) {
                    Assessment a = al.get(k);
                    double frac = Math.max(.2, Math.min(1.0, ability + (rnd.nextDouble() - .5) * .16));
                    m.put(a.id, Math.min(a.total, Math.round(a.total * frac * 2) / 2.0));
                }
                d.marks.put(e.id, m);
                TreeMap<String, Character> att = new TreeMap<>();
                Set<String> days = meet.get(o.id);
                for (LocalDate x = LocalDate.of(2026, 10, 5); !x.isAfter(LocalDate.of(2026, 12, 11)); x = x.plusDays(1))
                    if (days.contains(x.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH)))
                        att.put(x.toString(), rnd.nextDouble() < presence ? 'P' : 'A');
                d.att.put(e.id, att);
            }
        }

        notice(d, 1, "Headline", "Fall 2026 mid-term results are out", "Mid-term marks for every course are now visible on the Results page. Contact your course teacher within 3 working days for any re-check.", "2026-11-20 10:15", 1, 0, 0, "");
        notice(d, 2, "Notification", "Quiz 2 rescheduled", "The Software Requirements Engineering quiz planned for Thursday has moved to Friday, same time and room.", "2026-12-08 09:30", 5, 1, 2025, "A");
        notice(d, 3, "Urgent", "Attendance below 75% - action required", "Students whose attendance is below 75% must meet their course teacher before the final exam datesheet is released.", "2026-12-10 11:00", 4, 0, 2025, "");
        notice(d, 4, "Headline", "AI seminar: Responsible AI", "Guest lecture on Friday 18 Dec in Seminar Hall C-301 at 11:30. Attendance is mandatory for all AI students.", "2026-12-11 14:20", 14, 4, 0, "");
        notice(d, 5, "Notification", "FYP proposal submission", "Batch 2024 students must submit the final year project proposal to their department coordinator by 20 Dec 2026.", "2026-12-09 16:45", 8, 0, 2024, "");
        notice(d, 6, "Notification", "Section B lab make-up session", "A make-up lab for Computer Science Section B (Batch 2025) will be held on Saturday 19 Dec at 10:00 in Lab B-201.", "2026-12-12 12:00", 9, 2, 2025, "B");
        notice(d, 7, "Headline", "Final exams begin on 5 January 2027", "The detailed datesheet will be published next week. Winter break starts on 19 December.", "2026-12-13 09:00", 1, 0, 0, "");

        material(d, 1, "Lecture 1 - Introduction to requirements", "Slides for the first two weeks.", "Slides", "https://example.com/materials/sre-lecture-1", "SEC301", "A", "2026-10-06 12:00", 1, 2025, "A");
        material(d, 2, "ER diagram practice sheet", "Ten practice problems with solutions.", "Assignment", "https://example.com/materials/dbms-er-practice", "CSC301", "A", "2026-10-20 15:30", 2, 2025, "");
        material(d, 3, "Trees cheat sheet", "Traversals, BST and AVL rotations on one page.", "Notes", "https://example.com/materials/ds-trees", "CSC302", "A", "2026-11-02 10:00", 2, 2025, "");
        material(d, 4, "Deep Learning reading list", "Papers and chapters for the semester.", "Reading", "https://example.com/materials/dl-reading", "AIC501", "A", "2026-10-12 09:15", 4, 2024, "");
        material(d, 5, "Ethical hacking lab setup guide", "How to prepare the virtual machines before the first lab.", "Notes", "https://example.com/materials/eh-lab-setup", "CYC501", "A", "2026-10-08 11:45", 3, 2024, "");
        material(d, 6, "Python for AI - Notebook 1", "Warm-up exercises on NumPy and pandas.", "Link", "https://example.com/materials/pyai-notebook-1", "AIC303", "A", "2026-10-14 13:20", 4, 2025, "A");
        material(d, 7, "Inheritance examples", "Annotated Java examples for week 6.", "Notes", "https://example.com/materials/oop-inheritance", "CSC303", "B", "2026-11-05 10:30", 2, 2025, "B");

        material(d, 8, "UML diagrams quick guide", "Class, sequence and use-case diagrams with examples.", "Notes", "https://example.com/materials/ooad-uml", "SEC302", "A", "2026-10-15 10:10", 1, 2025, "A");
        material(d, 9, "Sorting algorithms visualised", "Interactive animations and complexity table.", "Link", "https://example.com/materials/dsa-sorting", "SEC303", "A", "2026-10-22 14:00", 1, 2025, "");
        material(d, 10, "SQL practice set 1", "Joins, grouping and sub-queries with sample schema.", "Assignment", "https://example.com/materials/sql-practice-1", "SEC304", "A", "2026-11-01 09:40", 1, 2025, "A");
        material(d, 11, "Cryptography lecture notes", "Symmetric and public-key ciphers, week 1 to 6.", "Notes", "https://example.com/materials/crypto-notes", "CYC302", "A", "2026-10-18 11:00", 3, 2025, "");
        material(d, 12, "Operating systems reading", "Chapters 3 to 6 of the course textbook.", "Reading", "https://example.com/materials/os-reading", "CSC501", "A", "2026-10-09 16:00", 2, 2024, "A");
        material(d, 13, "Network security lab video", "Recorded walkthrough of the firewall lab.", "Video", "https://example.com/materials/netsec-lab-video", "CYC301", "B", "2026-11-12 12:30", 3, 2025, "B");

        d.log("System started with sample data");
        return d;
    }
}

final class Svc {
    static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    static final Pattern PHONE = Pattern.compile("^03\\d{9}$");
    static final Pattern NAME  = Pattern.compile("^[\\p{L} .'-]{2,60}$");
    static final Pattern ROLL  = Pattern.compile("^[A-Za-z0-9-]{4,20}$");

    static Semester activeSem() {
        for (Semester s : Main.db.semesters.values()) if ("Active".equals(s.status)) return s;
        return Main.db.semesters.values().iterator().next();
    }

    static String nextRoll() {
        String pre = String.format("%02dBSSW", LocalDate.now().getYear() % 100);
        int max = 0;
        for (String k : Main.db.accounts.keySet())
            if (k.startsWith(pre)) try { max = Math.max(max, Integer.parseInt(k.substring(pre.length()))); } catch (NumberFormatException ignored) { }
        return pre + String.format("%03d", max + 1);
    }

    static boolean emailTaken(String email, int exceptStudent) {
        for (Student s : Main.db.students.values()) if (s.id != exceptStudent && s.email.equalsIgnoreCase(email)) return true;
        for (Teacher t : Main.db.teachers.values()) if (t.email.equalsIgnoreCase(email)) return true;
        return false;
    }

    static String checkPassword(String pw, String confirm) {
        if (pw.length() < 6) return "Password must be at least 6 characters.";
        if (!pw.equals(confirm)) return "The two passwords do not match.";
        return null;
    }

    static Student createStudent(String roll, String name, String email, String phone, int sem, int dept, String sec, String pw, boolean autoEnrol) {
        DB db = Main.db;
        roll = roll.toUpperCase();
        Student s = db.put(db.students, new Student(db.newId(), roll, name, email, phone, sem, dept));
        s.sec = sec;
        db.addAccount(roll, "Student", s.id, pw);
        if (autoEnrol) enrolGroup(s);
        db.log("New student account created: " + name + " (" + roll + ")");
        Main.save();
        return s;
    }

    /** @return error text, or null on success */
    static String enroll(Student s, Offering o) {
        DB db = Main.db;
        for (Enrollment e : db.enrOfStudent(s.id)) if (e.offering == o.id) return "Already enrolled in this offering.";
        if (db.enrOf(o.id).size() >= o.max) return "This offering is full.";
        db.put(db.enrollments, new Enrollment(db.newId(), s.id, LocalDate.now().toString(), o.id));
        return null;
    }

    static Teacher createTeacher(String emp, String name, String email, int dept, String pw) {
        DB db = Main.db;
        emp = emp.toUpperCase();
        Teacher t = db.put(db.teachers, new Teacher(db.newId(), emp, name, email, dept));
        db.addAccount(emp, "Teacher", t.id, pw);
        db.log("New teacher added: " + name + " (" + emp + ")");
        Main.save();
        return t;
    }

    /** @return error text, or null on success */
    static String deleteTeacher(Teacher t, Teacher current) {
        DB db = Main.db;
        if (t.id == current.id) return "You cannot delete the account you are signed in with.";
        if (db.teachers.size() <= 1) return "At least one teacher account must remain.";
        for (Course c : db.courses.values()) if (c.teacher == t.id) return "This teacher still teaches " + c.code + ". Delete or reassign that course first.";
        for (Offering o : db.offerings.values()) if (o.teacher == t.id) return "This teacher still has a course offering. Delete that course first.";
        db.teachers.remove(t.id);
        db.accounts.remove(t.emp.toUpperCase());
        db.log("Teacher deleted: " + t.name + " (" + t.emp + ")");
        Main.save();
        return null;
    }

    static void deleteCourse(Course c) {
        DB db = Main.db;
        List<Integer> offs = new ArrayList<>();
        for (Offering o : db.offerings.values()) if (o.course == c.id) offs.add(o.id);
        for (int oid : offs) {
            for (Enrollment e : db.enrOf(oid)) { db.att.remove(e.id); db.marks.remove(e.id); db.enrollments.remove(e.id); }
            db.slots.values().removeIf(sl -> sl.offering == oid);
            db.assessments.values().removeIf(a -> a.offering == oid);
            db.offerings.remove(oid);
        }
        db.courses.remove(c.id);
        db.log("Course deleted: " + c.code);
        Main.save();
    }

    static boolean reaches(int dept, int batch, String sec, Student s) {
        return (dept == 0 || dept == s.dept) && (batch == 0 || batch == s.batch) && (sec == null || sec.isEmpty() || sec.equals(s.sec));
    }
    static int reach(int dept, int batch, String sec) {
        int n = 0;
        for (Student s : Main.db.students.values()) if (reaches(dept, batch, sec, s)) n++;
        return n;
    }
    static String audience(int dept, int batch, String sec) {
        List<String> p = new ArrayList<>();
        p.add(dept == 0 ? "All departments" : Main.db.departments.get(dept).name);
        p.add(batch == 0 ? "All batches" : "Batch " + batch);
        p.add(sec == null || sec.isEmpty() ? "All sections" : "Section " + sec);
        return String.join(" · ", p);
    }
    static List<Notice> noticesFor(Student s) {
        List<Notice> r = new ArrayList<>();
        for (Notice n : Main.db.notices.values()) if (reaches(n.dept, n.batch, n.sec, s)) r.add(n);
        r.sort((a, b) -> { int c = b.stamp.compareTo(a.stamp); return c != 0 ? c : b.id - a.id; });
        return r;
    }
    static List<Material> materialsFor(Student s) {
        List<Material> r = new ArrayList<>();
        for (Material m : Main.db.materials.values()) if (reaches(m.dept, m.batch, m.sec, s)) r.add(m);
        r.sort((a, b) -> { int c = b.stamp.compareTo(a.stamp); return c != 0 ? c : b.id - a.id; });
        return r;
    }
    static int unread(Student s) {
        int n = 0;
        for (Notice x : noticesFor(s)) if (!x.readBy.contains(s.roll.toUpperCase())) n++;
        return n;
    }
    static String stamp() { return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ENGLISH)); }
    static String when(String stamp) {
        try { return LocalDateTime.parse(stamp, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ENGLISH))
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)); } catch (Exception e) { return stamp; }
    }
    static String esc(String t) { return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>"); }

    static int enrolGroup(Student s) {
        DB db = Main.db; Semester act = activeSem(); int n = 0;
        for (Offering o : new ArrayList<>(db.offerings.values())) {
            Course c = db.courses.get(o.course);
            if (o.sem == act.id && "Open".equals(o.status) && c.dept == s.dept && c.level == s.sem && o.sec.equals(s.sec) && enroll(s, o) == null) n++;
        }
        return n;
    }

    static void deleteStudent(Student s) {
        DB db = Main.db;
        for (Enrollment e : db.enrOfStudent(s.id)) { db.att.remove(e.id); db.marks.remove(e.id); db.enrollments.remove(e.id); }
        db.students.remove(s.id);
        db.accounts.remove(s.roll.toUpperCase());
        db.log("Student deleted: " + s.name + " (" + s.roll + ")");
        Main.save();
    }
}
final class UI {
    static Color BG = new Color(0xf5f6fa), CARD = Color.WHITE, TX = new Color(0x1d2433), MU = new Color(0x6b7385),
            BD = new Color(0xe3e6ee), PR = new Color(0x3b5bdb), OK = new Color(0x2f9e44), BAD = new Color(0xe03131), WA = new Color(0xf08c00),
            G1 = new Color(0x364fc7), G2 = new Color(0x5c7cfa);
    static boolean DARK = false;
    static Color ONPR = Color.WHITE;
    static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);
    static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);

    static Font f(int style, float size) { return BASE.deriveFont(style, size); }
    static Color mix(Color c, float a) {
        return new Color(Math.round(CARD.getRed() + (c.getRed() - CARD.getRed()) * a),
                Math.round(CARD.getGreen() + (c.getGreen() - CARD.getGreen()) * a),
                Math.round(CARD.getBlue() + (c.getBlue() - CARD.getBlue()) * a));
    }
    static Color rowBg(boolean selected, int row) {
        return selected ? mix(PR, .12f) : (row % 2 == 1 ? mix(PR, .035f) : CARD);
    }
    static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }
    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
    static String p0(double v) { return Double.isNaN(v) ? "—" : String.format("%.0f%%", v); }
    static String p1(double v) { return Double.isNaN(v) ? "—" : String.format("%.1f%%", v); }
    static String num(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v); }

    static void install() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        for (Object k : Collections.list(UIManager.getDefaults().keys()))
            if (UIManager.get(k) instanceof FontUIResource) UIManager.put(k, new FontUIResource(f(Font.PLAIN, 13)));
        refreshDefaults();
    }
    static void refreshDefaults() {
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageForeground", TX);
        UIManager.put("OptionPane.foreground", TX);
        UIManager.put("Label.foreground", TX);
        UIManager.put("Button.background", CARD);
        UIManager.put("Button.foreground", TX);
        UIManager.put("TextField.selectionBackground", mix(PR, .35f));
        UIManager.put("TextField.selectionForeground", TX);
        UIManager.put("PasswordField.selectionBackground", mix(PR, .35f));
        UIManager.put("PasswordField.selectionForeground", TX);
        UIManager.put("List.background", CARD);
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TX);
    }

    static JLabel label(String t, int style, float size, Color c) {
        JLabel l = new JLabel(t); l.setFont(f(style, size)); l.setForeground(c); return l;
    }

    static void styleField(JTextField t) {
        t.setFont(f(Font.PLAIN, 13)); t.setForeground(TX); t.setBackground(CARD); t.setCaretColor(TX);
        fieldBorder(t, BD);
        t.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { fieldBorder(t, PR); }
            public void focusLost(FocusEvent e) { fieldBorder(t, BD); }
        });
    }
    static void fieldBorder(JComponent c, Color col) {
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(col, 1), new EmptyBorder(7, 10, 7, 10)));
    }
    static JTextField field(int cols) { JTextField t = new JTextField(cols); styleField(t); return t; }
    static JPasswordField pass(int cols) {
        JPasswordField t = new JPasswordField(cols); styleField(t); t.setEchoChar('•'); return t;
    }
    static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items); styleCombo(c); return c;
    }
    static void styleCombo(JComboBox<?> c) {
        c.setUI(new BasicComboBoxUI() {
            protected JButton createArrowButton() {
                BasicArrowButton b = new BasicArrowButton(BasicArrowButton.SOUTH, CARD, CARD, MU, CARD);
                b.setBorder(new EmptyBorder(0, 4, 0, 4)); return b;
            }
            public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean hasFocus) {
                g.setColor(CARD); g.fillRect(r.x, r.y, r.width, r.height);
            }
            public void paintCurrentValue(Graphics g, Rectangle r, boolean hasFocus) {
                @SuppressWarnings("unchecked")
                ListCellRenderer<Object> rd = (ListCellRenderer<Object>) comboBox.getRenderer();
                Component cmp = rd.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
                cmp.setFont(comboBox.getFont()); cmp.setForeground(TX); cmp.setBackground(CARD);
                currentValuePane.paintComponent(g, cmp, comboBox, r.x, r.y, r.width, r.height, false);
            }
        });
        c.setBackground(CARD); c.setForeground(TX); c.setFont(f(Font.PLAIN, 13));
        c.setBorder(new LineBorder(BD, 1));
        FontMetrics fm = c.getFontMetrics(f(Font.PLAIN, 13)); int widest = 0;
        for (int i = 0; i < c.getModel().getSize(); i++) widest = Math.max(widest, fm.stringWidth(String.valueOf(c.getModel().getElementAt(i))));
        c.setPreferredSize(new Dimension(Math.max(120, widest + 66), 34));
        c.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, false);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                setBackground(s ? mix(PR, .12f) : CARD); setForeground(TX); return this;
            }
        });
    }

    static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
    }
    static Tbl table(TableModel m, int... center) {
        Tbl t = new Tbl(m);
        t.setRowHeight(38); t.setShowVerticalLines(false); t.setShowHorizontalLines(true);
        t.setGridColor(BD); t.setIntercellSpacing(new Dimension(0, 1));
        t.setFont(f(Font.PLAIN, 13)); t.setForeground(TX); t.setBackground(CARD);
        t.setSelectionBackground(mix(PR, .10f)); t.setSelectionForeground(TX);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new CellR(SwingConstants.LEFT));
        Set<Integer> cs = new HashSet<>();
        for (int c : center) cs.add(c);
        for (int c : center) t.getColumnModel().getColumn(c).setCellRenderer(new CellR(SwingConstants.CENTER));
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false); h.setResizingAllowed(true);
        h.setDefaultRenderer(new HeadR(cs));
        h.setPreferredSize(new Dimension(100, 38));
        return t;
    }
    static JComponent tableCard(JTable t, boolean hscroll) {
        Card c = new Card(new BorderLayout());
        JLabel empty = label("Nothing to show yet.", Font.PLAIN, 13, MU);
        empty.setBorder(new EmptyBorder(14, 14, 14, 14));
        empty.setVisible(t.getRowCount() == 0);
        c.add(empty, BorderLayout.SOUTH);
        if (hscroll) {
            JScrollPane sp = new JScrollPane(t, ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            sp.setBorder(null); sp.getViewport().setBackground(CARD); slim(sp);
            Runnable fit = () -> sp.setPreferredSize(new Dimension(100, 38 + t.getRowCount() * 39 + 16));
            fit.run();
            t.getModel().addTableModelListener(e -> { empty.setVisible(t.getRowCount() == 0); fit.run(); c.revalidate(); });
            c.add(sp, BorderLayout.CENTER);
        } else {
            t.getModel().addTableModelListener(e -> empty.setVisible(t.getRowCount() == 0));
            c.add(t.getTableHeader(), BorderLayout.NORTH);
            c.add(t, BorderLayout.CENTER);
        }
        return c;
    }
    static void slim(JScrollPane sp) {
        sp.getVerticalScrollBar().setUI(new SlimScroll()); sp.getHorizontalScrollBar().setUI(new SlimScroll());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getVerticalScrollBar().setUnitIncrement(18);
    }

    static Card stat(String value, String caption, Color valueColor) {
        Card c = new Card();
        c.accent = valueColor == TX ? PR : valueColor;
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(new EmptyBorder(14, 20, 14, 16));
        JLabel v = label(value, Font.BOLD, 24, valueColor), cap = label(caption, Font.PLAIN, 12, MU);
        v.setAlignmentX(0f); cap.setAlignmentX(0f);
        c.add(v); c.add(Box.createVerticalStrut(2)); c.add(cap);
        return c;
    }
    static JPanel cards(JComponent... cs) {
        JPanel p = new JPanel(new GridLayout(1, cs.length, 12, 0)); p.setOpaque(false);
        for (JComponent c : cs) p.add(c);
        return p;
    }
    static JPanel bar(JComponent... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); p.setOpaque(false);
        for (JComponent c : cs) p.add(c);
        return p;
    }
    static JPanel searchBar(JComponent grow, JComponent... rest) {
        JPanel p = new JPanel(new GridBagLayout()); p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL; p.add(grow, g);
        g.weightx = 0; g.insets = new Insets(0, 8, 0, 0);
        for (JComponent c : rest) { p.add(c, g); }
        return p;
    }

    static void info(Component o, String msg) { JOptionPane.showMessageDialog(o, msg, "ARMS", JOptionPane.INFORMATION_MESSAGE); }
    static void warn(Component o, String msg) { JOptionPane.showMessageDialog(o, msg, "ARMS", JOptionPane.WARNING_MESSAGE); }
    static boolean confirm(Component o, String msg, String yes) {
        return JOptionPane.showOptionDialog(o, msg, "Please confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                null, new Object[]{yes, "Cancel"}, "Cancel") == 0;
    }
    static JDialog dialog(Component owner, String title) {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(owner), title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setResizable(false); return d;
    }
    static void show(JDialog d, JComponent body, int width, Component owner) {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(CARD);
        root.setBorder(new EmptyBorder(20, 22, 18, 22)); root.add(body);
        d.setContentPane(root); d.pack();
        d.setSize(new Dimension(width, d.getHeight()));
        d.setLocationRelativeTo(owner); d.setVisible(true);
    }

    static JComponent timetable(List<Slot> slots) {
        DB db = Main.db;
        boolean sat = false; for (Slot s : slots) if (s.day.equals("Saturday")) sat = true;
        String[] days = sat ? new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"} : new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        JPanel g = new JPanel(new GridLayout(1, days.length, 8, 0)); g.setOpaque(false);
        for (String day : days) {
            Card c = new Card(new BorderLayout()) {
                public Dimension getPreferredSize() { Dimension d = super.getPreferredSize(); d.height = Math.max(d.height, 120); return d; }
            };
            JLabel h = label(day, Font.BOLD, 12, MU); h.setBorder(new EmptyBorder(10, 10, 6, 10));
            c.add(h, BorderLayout.NORTH);
            JPanel col = new JPanel(); col.setOpaque(false); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
            col.setBorder(new EmptyBorder(0, 8, 8, 8));
            List<Slot> ds = new ArrayList<>();
            for (Slot s : slots) if (s.day.equals(day)) ds.add(s);
            Collections.sort(ds, (a, b) -> a.from.compareTo(b.from));
            for (Slot s : ds) {
                Offering o = db.offerings.get(s.offering); Course co = db.courses.get(o.course);
                Card sc = new Card(); sc.fill = mix(PR, .13f); sc.border = false; sc.r = 8;
                sc.setLayout(new BoxLayout(sc, BoxLayout.Y_AXIS)); sc.setBorder(new EmptyBorder(7, 9, 7, 9));
                JLabel t1 = label(s.from + " – " + s.to, Font.BOLD, 12, TX);
                JLabel t2 = label("<html><div style='width:" + (days.length == 5 ? 126 : 100) + "px'>" + co.code + " " + co.name + "</div></html>", Font.PLAIN, 12, TX);
                JLabel t3 = label("<html><div style='width:" + (days.length == 5 ? 126 : 100) + "px'>" + db.rooms.get(s.room).no + " · Sec " + o.sec + " · " + db.teachers.get(o.teacher).name + "</div></html>", Font.PLAIN, 11, MU);
                t1.setAlignmentX(0f); t2.setAlignmentX(0f); t3.setAlignmentX(0f);
                sc.add(t1); sc.add(t2); sc.add(t3);
                sc.setAlignmentX(0f); sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, sc.getPreferredSize().height));
                col.add(sc); col.add(Box.createVerticalStrut(6));
            }
            if (ds.isEmpty()) { JLabel d = label("—", Font.PLAIN, 13, MU); d.setBorder(new EmptyBorder(0, 2, 0, 0)); col.add(d); }
            JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(col, BorderLayout.NORTH);
            c.add(top, BorderLayout.CENTER);
            g.add(c);
        }
        return g;
    }
}

final class Anim {
    static void run(int ms, java.util.function.DoubleConsumer step, Runnable done) {
        long t0 = System.nanoTime();
        javax.swing.Timer tm = new javax.swing.Timer(15, null);
        tm.addActionListener(e -> {
            double x = Math.min(1, (System.nanoTime() - t0) / (ms * 1e6));
            step.accept(1 - Math.pow(1 - x, 3));          
            if (x >= 1) { tm.stop(); if (done != null) done.run(); }
        });
        tm.start();
    }
}

class Fade extends JPanel {
    float alpha = 1f; int dy = 0;
    Fade(JComponent child, boolean animate) {
        super(new BorderLayout()); setOpaque(false); add(child);
        if (animate) { alpha = 0f; dy = 16; Anim.run(260, v -> { alpha = (float) v; dy = (int) Math.round(16 * (1 - v)); repaint(); }, null); }
    }
    public void paint(Graphics g) {
        if (alpha >= 1f && dy == 0) { super.paint(g); return; }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, alpha))));
        g2.translate(0, dy);
        super.paint(g2); g2.dispose();
    }
}

class Card extends JPanel {
    int r = 12; Color fill = UI.CARD; boolean border = true; Color accent;
    Card() { setOpaque(false); }
    Card(LayoutManager lm) { super(lm); setOpaque(false); }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        g2.setColor(new Color(0, 0, 0, UI.DARK ? 40 : 10)); g2.fillRoundRect(0, 2, getWidth() - 1, getHeight() - 2, r, r);
        g2.setColor(fill); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, r, r); g2.dispose();
    }
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), r, r));
        super.paintChildren(g2);
        if (accent != null) { g2.setColor(accent); g2.fillRect(0, 0, 4, getHeight()); }
        g2.dispose();
        if (border) {
            Graphics2D b = (Graphics2D) g.create(); UI.aa(b);
            b.setColor(UI.BD); b.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, r, r); b.dispose();
        }
    }
}

class Btn extends JButton {
    enum Kind { PRIMARY, GHOST, DANGER }
    final Kind kind; boolean hov;
    Btn(String t, Kind k) {
        super(t); kind = k;
        setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
        setFont(UI.f(Font.PLAIN, 13)); setBorder(new EmptyBorder(8, 14, 8, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
            public void mouseExited(MouseEvent e) { hov = false; repaint(); }
        });
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        boolean en = isEnabled(), h = hov && en; Color bg, fg, bd = null;
        switch (kind) {
            case PRIMARY: bg = en ? (h ? (UI.DARK ? UI.PR.brighter() : UI.PR.darker()) : UI.PR) : UI.mix(UI.PR, .45f); fg = UI.ONPR; break;
            case DANGER:  bg = h ? UI.mix(UI.BAD, .10f) : UI.CARD; fg = UI.BAD; bd = UI.BD; break;
            default:      bg = h ? UI.mix(UI.PR, .08f) : UI.CARD; fg = UI.TX; bd = UI.BD;
        }
        g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (bd != null) { g2.setColor(bd); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10); }
        g2.dispose();
        setForeground(fg); super.paintComponent(g);
    }
}

class Hint extends JTextField {
    final String hint;
    Hint(String hint, int cols) { super(cols); this.hint = hint; UI.styleField(this); }
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
            g2.setColor(UI.MU); g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}

class SlimScroll extends BasicScrollBarUI {
    private JButton zero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
    protected JButton createDecreaseButton(int o) { return zero(); }
    protected JButton createIncreaseButton(int o) { return zero(); }
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        g2.setColor(UI.alpha(UI.MU, 120)); g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8); g2.dispose();
    }
}

class Page extends JPanel {
    static class VStack implements LayoutManager {
        static int gap(Component c) {
            Object g = c instanceof JComponent ? ((JComponent) c).getClientProperty("gap") : null;
            return g instanceof Integer ? (Integer) g : 0;
        }
        public void addLayoutComponent(String n, Component c) { }
        public void removeLayoutComponent(Component c) { }
        public Dimension preferredLayoutSize(Container p) {
            Insets in = p.getInsets(); int w = 0, h = 0;
            for (Component c : p.getComponents()) {
                if (!c.isVisible()) continue;
                Dimension d = c.getPreferredSize(); w = Math.max(w, d.width); h += d.height + gap(c);
            }
            return new Dimension(w + in.left + in.right, h + in.top + in.bottom);
        }
        public Dimension minimumLayoutSize(Container p) {
            Insets in = p.getInsets(); return new Dimension(in.left + in.right, preferredLayoutSize(p).height);
        }
        public void layoutContainer(Container p) {
            Insets in = p.getInsets(); int y = in.top, w = p.getWidth() - in.left - in.right;
            for (Component c : p.getComponents()) {
                if (!c.isVisible()) continue;
                int h = c.getPreferredSize().height;
                c.setBounds(in.left, y, w, h); y += h + gap(c);
            }
        }
    }
    Page() { super(new VStack()); setOpaque(false); setBorder(new EmptyBorder(22, 26, 28, 26)); }
    Page put(JComponent c) { return put(c, 12); }
    Page put(JComponent c, int bottom) {
        c.putClientProperty("gap", bottom);
        super.add(c); return this;
    }
    Page title(String t) { return put(UI.label(t, Font.BOLD, 22, UI.TX), 2); }
    Page sub(String t) { return put(UI.label(t, Font.PLAIN, 13, UI.MU), 16); }
    Page h3(String t) { JLabel l = UI.label(t, Font.BOLD, 15, UI.TX); l.setBorder(new EmptyBorder(8, 0, 0, 0)); return put(l, 8); }
}

class Wrap extends JPanel implements Scrollable {
    Wrap() { super(new BorderLayout()); setOpaque(false); }
    public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
    public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(40, (o == SwingConstants.VERTICAL ? r.height : r.width) - 40); }
    public boolean getScrollableTracksViewportWidth() { return true; }
    public boolean getScrollableTracksViewportHeight() { return false; }
}

class Form extends JPanel {
    int row;
    Form() { super(new GridBagLayout()); setOpaque(false); }
    GridBagConstraints gbc(int top, int bottom) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = row++; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(top, 0, bottom, 0); return g;
    }
    Form add(JLabel l, JComponent c) { add(l, gbc(row == 0 ? 0 : 10, 3)); add(c, gbc(0, 0)); return this; }
    Form add(String label, JComponent c) { return add(UI.label(label, Font.PLAIN, 12, UI.MU), c); }
    Form plain(JComponent c, int top) { add(c, gbc(top, 0)); return this; }
}

class Segment extends JPanel {
    final String[] opts; int sel; java.util.function.IntConsumer onChange;
    Segment(String... o) {
        opts = o; setOpaque(false); setPreferredSize(new Dimension(300, 38));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                int i = Math.min(opts.length - 1, e.getX() * opts.length / Math.max(1, getWidth()));
                if (i != sel) { sel = i; repaint(); if (onChange != null) onChange.accept(i); }
            }
        });
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        int w = getWidth(), h = getHeight(), sw = w / opts.length;
        g2.setColor(UI.mix(UI.MU, .14f)); g2.fillRoundRect(0, 0, w, h, 12, 12);
        g2.setColor(UI.CARD); g2.fillRoundRect(sel * sw + 3, 3, sw - 6, h - 6, 10, 10);
        for (int i = 0; i < opts.length; i++) {
            g2.setFont(UI.f(i == sel ? Font.BOLD : Font.PLAIN, 13)); g2.setColor(i == sel ? UI.PR : UI.MU);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(opts[i], i * sw + (sw - fm.stringWidth(opts[i])) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }
}

class Tbl extends JTable {
    boolean autoFit = true; private boolean pending;
    Tbl(TableModel m) { super(m); }
    public void tableChanged(javax.swing.event.TableModelEvent e) {
        super.tableChanged(e);
        if (!pending) { pending = true; SwingUtilities.invokeLater(() -> { pending = false; fitColumns(); }); }
    }
    public void addNotify() { super.addNotify(); fitColumns(); }
    void fitColumns() {
        if (!autoFit || getColumnCount() == 0) return;
        TableCellRenderer hr = getTableHeader().getDefaultRenderer();
        for (int c = 0; c < getColumnCount(); c++) {
            TableColumn tc = getColumnModel().getColumn(c);
            int w = hr.getTableCellRendererComponent(this, tc.getHeaderValue(), false, false, -1, c).getPreferredSize().width;
            for (int r = 0; r < Math.min(getRowCount(), 150); r++)
                w = Math.max(w, prepareRenderer(getCellRenderer(r, c), r, c).getPreferredSize().width);
            tc.setPreferredWidth(w + 16);
        }
    }
}

class CellR extends DefaultTableCellRenderer {
    CellR(int al) { setHorizontalAlignment(al); }
    public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
        super.getTableCellRendererComponent(t, v, s, false, r, c);
        setBorder(new EmptyBorder(0, 12, 0, 12));
        setBackground(UI.rowBg(s, r)); setForeground(UI.TX); return this;
    }
}

class HeadR implements TableCellRenderer {
    final JLabel l = new JLabel(); final Set<Integer> center;
    HeadR(Set<Integer> c) {
        center = c; l.setOpaque(true); l.setBackground(UI.CARD); l.setForeground(UI.MU); l.setFont(UI.f(Font.BOLD, 11));
        l.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, UI.BD), new EmptyBorder(0, 12, 0, 12)));
    }
    public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
        l.setText(String.valueOf(v).toUpperCase());
        l.setHorizontalAlignment(center.contains(c) ? SwingConstants.CENTER : SwingConstants.LEFT); return l;
    }
}

class Pill extends JLabel {
    Color bg = UI.BD;
    Pill() { setOpaque(false); setFont(UI.f(Font.BOLD, 11)); setBorder(new EmptyBorder(3, 10, 3, 10)); }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); g2.dispose();
        super.paintComponent(g);
    }
}

class PillR extends JPanel implements TableCellRenderer {
    final Pill pill = new Pill();
    PillR() {
        super(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(0, 12, 0, 0); g.anchor = GridBagConstraints.WEST; g.weightx = 1;
        add(pill, g);
    }
    static Color colorFor(String s) {
        switch (s) {
            case "Present": case "OK": case "A": case "B": case "Open": case "Active": return UI.OK;
            case "C": case "D": return UI.WA;
            case "Absent": case "Short": case "F": return UI.BAD;
            default: return UI.MU;
        }
    }
    public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
        String txt = String.valueOf(v); Color col = colorFor(txt);
        pill.setText(txt); pill.setForeground(col); pill.bg = UI.mix(col, .18f);
        setBackground(UI.rowBg(s, r)); return this;
    }
}

class BarR extends JComponent implements TableCellRenderer {
    double v = Double.NaN; Color rowBg = UI.CARD; final boolean byThreshold;
    BarR(boolean byThreshold) { this.byThreshold = byThreshold; }
    public Dimension getPreferredSize() { return new Dimension(170, 30); }
    public Component getTableCellRendererComponent(JTable t, Object val, boolean s, boolean f, int r, int c) {
        v = val instanceof Double ? (Double) val : Double.NaN; rowBg = UI.rowBg(s, r); return this;
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        int w = getWidth(), h = getHeight();
        g2.setColor(rowBg); g2.fillRect(0, 0, w, h);
        g2.setFont(UI.f(Font.BOLD, 12)); FontMetrics fm = g2.getFontMetrics();
        int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
        if (Double.isNaN(v)) { g2.setColor(UI.MU); g2.drawString("—", 12, ty); g2.dispose(); return; }
        int tw = 44, bx = 12, bw = Math.max(20, w - bx - 12 - tw), by = h / 2 - 4;
        g2.setColor(UI.BD); g2.fillRoundRect(bx, by, bw, 8, 8, 8);
        Color c = byThreshold ? (v >= 75 ? UI.OK : v >= 60 ? UI.WA : UI.BAD) : UI.PR;
        g2.setColor(c); g2.fillRoundRect(bx, by, (int) Math.round(bw * Math.min(100, v) / 100.0), 8, 8, 8);
        g2.setColor(UI.TX); g2.drawString(String.format("%.0f%%", v), bx + bw + 8, ty);
        g2.dispose();
    }
}

class ChipR extends JComponent implements TableCellRenderer {
    String v = ""; Color rowBg = UI.CARD;
    public Dimension getPreferredSize() { return new Dimension(68, 30); }
    public Component getTableCellRendererComponent(JTable t, Object val, boolean s, boolean f, int r, int c) {
        v = String.valueOf(val); rowBg = UI.rowBg(false, r); return this;
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        int w = getWidth(), h = getHeight();
        g2.setColor(rowBg); g2.fillRect(0, 0, w, h);
        Color fg = v.equals("P") ? UI.OK : v.equals("A") ? UI.BAD : UI.MU;
        Color bg = v.equals("P") || v.equals("A") ? UI.mix(fg, .18f) : UI.BD;
        g2.setColor(bg); g2.fillRoundRect((w - 34) / 2, (h - 24) / 2, 34, 24, 8, 8);
        g2.setFont(UI.f(Font.BOLD, 12)); g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(v, (w - fm.stringWidth(v)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}

class Shell extends JPanel {
    static class Nav { String key; Supplier<JComponent> build; NavBtn btn; }
    final Map<String, Nav> items = new LinkedHashMap<>();
    final JPanel navBox = new JPanel(); final JScrollPane sp = new JScrollPane();
    String cur;

    class NavBtn extends JButton {
        boolean sel, hov; int badge; float pulse;
        NavBtn(String t) {
            super(t); setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT); setBorder(new EmptyBorder(10, 14, 10, 14));
            setFont(UI.f(Font.PLAIN, 13)); setForeground(UI.MU);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(0f); setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                public void mouseExited(MouseEvent e) { hov = false; repaint(); }
            });
        }
        void select(boolean s) { sel = s; setFont(UI.f(s ? Font.BOLD : Font.PLAIN, 13)); setForeground(s ? UI.PR : UI.MU); repaint(); }
        protected void paintComponent(Graphics g) {
            if (sel || hov) {
                Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
                g2.setColor(sel ? UI.mix(UI.PR, .14f) : UI.mix(UI.PR, .06f)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (sel) { g2.setColor(UI.PR); g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4); }
                g2.dispose();
            }
            super.paintComponent(g);
            if (badge > 0) {
                Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
                String t = badge > 99 ? "99+" : String.valueOf(badge);
                g2.setFont(UI.f(Font.BOLD, 11)); FontMetrics fm = g2.getFontMetrics();
                int w = Math.max(20, fm.stringWidth(t) + 12), h = 18, x = getWidth() - w - 10, y = (getHeight() - h) / 2;
                int grow = (int) Math.round(3 * pulse);
                g2.setColor(UI.mix(UI.BAD, .25f * pulse)); g2.fillRoundRect(x - grow, y - grow, w + 2 * grow, h + 2 * grow, h + 2 * grow, h + 2 * grow);
                g2.setColor(UI.BAD); g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(Color.WHITE); g2.drawString(t, x + (w - fm.stringWidth(t)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    static JComponent avatar(String name) {
        String[] parts = name.replaceAll("^(Dr|Mr|Ms|Mrs)\\.?\\s+", "").trim().split("\\s+");
        String ini = ("" + parts[0].charAt(0) + (parts.length > 1 ? parts[parts.length - 1].charAt(0) : "")).toUpperCase();
        return new JComponent() {
            { setPreferredSize(new Dimension(36, 36)); setMinimumSize(new Dimension(36, 36)); setMaximumSize(new Dimension(36, 36)); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
                g2.setPaint(new GradientPaint(0, 0, UI.G1, 36, 36, UI.G2)); g2.fillOval(0, 0, 35, 35);
                g2.setFont(UI.f(Font.BOLD, 13)); g2.setColor(Color.WHITE); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ini, (36 - fm.stringWidth(ini)) / 2, (36 + fm.getAscent() - fm.getDescent()) / 2); g2.dispose();
            }
        };
    }

    Shell(String userName, String userSub, Runnable logout, Runnable themes) {
        super(new BorderLayout());
        JPanel side = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                g.setColor(UI.CARD); g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UI.BD); g.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
            }
        };
        side.setPreferredSize(new Dimension(224, 100)); side.setBorder(new EmptyBorder(18, 12, 14, 12));
        JPanel brand = new JPanel(); brand.setOpaque(false); brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.setBorder(new EmptyBorder(0, 6, 18, 0));
        JComponent logo = new JComponent() {
            { setPreferredSize(new Dimension(38, 38)); setMinimumSize(new Dimension(38, 38)); setMaximumSize(new Dimension(38, 38)); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
                g2.setPaint(new GradientPaint(0, 0, UI.G1, 38, 38, UI.G2)); g2.fillRoundRect(0, 0, 37, 37, 12, 12);
                g2.setFont(UI.f(Font.BOLD, 20)); g2.setColor(Color.WHITE); FontMetrics fm = g2.getFontMetrics();
                g2.drawString("A", (38 - fm.stringWidth("A")) / 2, (38 + fm.getAscent() - fm.getDescent()) / 2); g2.dispose();
            }
        };
        JPanel bt = new JPanel(); bt.setOpaque(false); bt.setLayout(new BoxLayout(bt, BoxLayout.Y_AXIS));
        JLabel t = UI.label("ARMS", Font.BOLD, 18, UI.TX), s = UI.label("Academic Records", Font.PLAIN, 12, UI.MU);
        t.setAlignmentX(0f); s.setAlignmentX(0f); bt.add(t); bt.add(s);
        brand.add(logo); brand.add(Box.createHorizontalStrut(10)); brand.add(bt);
        side.add(brand, BorderLayout.NORTH);
        navBox.setOpaque(false); navBox.setLayout(new BoxLayout(navBox, BoxLayout.Y_AXIS));
        JPanel navTop = new JPanel(new BorderLayout()); navTop.setOpaque(false); navTop.add(navBox, BorderLayout.NORTH);
        side.add(navTop, BorderLayout.CENTER);

        JPanel user = new JPanel(); user.setOpaque(false); user.setLayout(new BoxLayout(user, BoxLayout.Y_AXIS));
        user.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, UI.BD), new EmptyBorder(12, 6, 0, 6)));
        JLabel un = UI.label("<html><div style='width:130px'>" + userName + "</div></html>", Font.BOLD, 13, UI.TX), us = UI.label(userSub, Font.PLAIN, 12, UI.MU);
        JPanel who = new JPanel(new BorderLayout(10, 0)); who.setOpaque(false); who.setAlignmentX(0f);
        JPanel wt = new JPanel(); wt.setOpaque(false); wt.setLayout(new BoxLayout(wt, BoxLayout.Y_AXIS));
        un.setAlignmentX(0f); us.setAlignmentX(0f); wt.add(un); wt.add(us);
        who.add(avatar(userName), BorderLayout.WEST); who.add(wt, BorderLayout.CENTER);
        who.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        Btn th = new Btn("Theme · " + Theme.current.name, Btn.Kind.GHOST); th.addActionListener(e -> themes.run());
        Btn out = new Btn("Log out", Btn.Kind.GHOST); out.addActionListener(e -> logout.run());
        th.setAlignmentX(0f); out.setAlignmentX(0f);
        th.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36)); out.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        user.add(who); user.add(Box.createVerticalStrut(10)); user.add(th); user.add(Box.createVerticalStrut(6)); user.add(out);
        side.add(user, BorderLayout.SOUTH);
        add(side, BorderLayout.WEST);

        sp.setBorder(null); sp.getViewport().setBackground(UI.BG); sp.setBackground(UI.BG); UI.slim(sp);
        add(sp, BorderLayout.CENTER);
    }

    void add(String key, String label, Supplier<JComponent> build) {
        Nav n = new Nav(); n.key = key; n.build = build; n.btn = new NavBtn(label);
        n.btn.addActionListener(e -> show(key));
        items.put(key, n); navBox.add(n.btn); navBox.add(Box.createVerticalStrut(2));
    }

    void badge(String key, int n) {
        Nav nv = items.get(key); if (nv == null) return;
        boolean grew = n > nv.btn.badge; nv.btn.badge = n; nv.btn.repaint();
        if (grew) Anim.run(900, v -> { nv.btn.pulse = (float) Math.sin(v * Math.PI); nv.btn.repaint(); }, () -> { nv.btn.pulse = 0; nv.btn.repaint(); });
    }

    void show(String key) {
        boolean same = key.equals(cur);
        int keep = same ? sp.getVerticalScrollBar().getValue() : 0;
        cur = key;
        for (Nav n : items.values()) n.btn.select(n.key.equals(key));
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        Wrap w = new Wrap(); w.add(new Fade(items.get(key).build.get(), !same), BorderLayout.NORTH);
        sp.setViewportView(w); sp.revalidate();
        SwingUtilities.invokeLater(() -> sp.getVerticalScrollBar().setValue(keep));
    }
}

class LoginPanel extends JPanel {
    final App app;
    final Segment seg = new Segment("Student", "Teacher");
    final JLabel userLbl = UI.label("Roll number", Font.PLAIN, 12, UI.MU);
    final JTextField user = UI.field(20);
    final JPasswordField pass = UI.pass(20);
    final JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
    final Btn signBtn = new Btn("Sign in", Btn.Kind.PRIMARY);
    final Map<String, Integer> fails = new HashMap<>();
    final Map<String, Long> locked = new HashMap<>();
    javax.swing.Timer lockTimer;

    LoginPanel(App app) {
        this.app = app;
        setLayout(new GridBagLayout());
        JPanel left = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UI.G1, getWidth(), getHeight(), UI.G2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 22)); UI.aa(g2);
                g2.fillOval(-120, getHeight() - 260, 380, 380); g2.fillOval(getWidth() - 180, -90, 300, 300);
                g2.dispose();
            }
        };
        left.setLayout(new GridBagLayout());
        JPanel lc = new JPanel(); lc.setOpaque(false); lc.setLayout(new BoxLayout(lc, BoxLayout.Y_AXIS));
        JLabel big = UI.label("ARMS", Font.BOLD, 46, Color.WHITE);
        JLabel tag = UI.label("Academic Record Management System", Font.PLAIN, 17, new Color(255, 255, 255, 230));
        lc.add(big); lc.add(tag); lc.add(Box.createVerticalStrut(30));
        for (String f : new String[]{"•  Attendance records, class by class", "•  Exam and assessment results", "•  Personal information and timetable", "•  Separate secure account for every student"}) {
            JLabel l = UI.label(f, Font.PLAIN, 14, new Color(255, 255, 255, 220)); l.setBorder(new EmptyBorder(4, 0, 4, 0)); lc.add(l);
        }
        lc.add(Box.createVerticalStrut(34));
        lc.add(UI.label("Session 2026–2027  ·  Fall 2026", Font.PLAIN, 12, new Color(255, 255, 255, 170)));
        for (Component c : lc.getComponents()) ((JComponent) c).setAlignmentX(0f);
        left.add(lc);

        JPanel right = new JPanel(new GridBagLayout()); right.setBackground(UI.BG);
        Card card = new Card(new BorderLayout()); card.setBorder(new EmptyBorder(30, 32, 28, 32));
        card.setPreferredSize(new Dimension(410, 484));
        Form f = new Form();
        f.plain(UI.label("Sign in", Font.BOLD, 26, UI.TX), 0);
        f.plain(UI.label("Use the account details issued to you.", Font.PLAIN, 13, UI.MU), 2);
        f.plain(seg, 18);
        f.add(userLbl, user); f.add("Password", pass);
        JCheckBox show = new JCheckBox("Show password"); show.setOpaque(false); show.setForeground(UI.MU); show.setFont(UI.f(Font.PLAIN, 12));
        show.setFocusPainted(false);
        show.addActionListener(e -> pass.setEchoChar(show.isSelected() ? (char) 0 : '•'));
        f.plain(show, 6);
        f.plain(err, 8);
        signBtn.setPreferredSize(new Dimension(100, 42));
        f.plain(signBtn, 4);
        JLabel or = UI.label("New student?", Font.PLAIN, 12, UI.MU); or.setHorizontalAlignment(SwingConstants.CENTER);
        f.plain(or, 20);
        Btn reg = new Btn("Register a new student account", Btn.Kind.GHOST); reg.setPreferredSize(new Dimension(100, 40));
        f.plain(reg, 6);
        card.add(f, BorderLayout.NORTH);
        Btn themeBtn = new Btn("Theme · " + Theme.current.name, Btn.Kind.GHOST);
        themeBtn.addActionListener(e -> app.chooseTheme(this));
        GridBagConstraints rg = new GridBagConstraints();
        rg.gridx = 0; rg.gridy = 0; rg.weightx = 1; rg.anchor = GridBagConstraints.NORTHEAST; rg.insets = new Insets(18, 0, 0, 22);
        right.add(themeBtn, rg);
        rg = new GridBagConstraints();
        rg.gridx = 0; rg.gridy = 1; rg.weightx = 1; rg.weighty = 1; rg.anchor = GridBagConstraints.CENTER; rg.insets = new Insets(0, 0, 40, 0);
        right.add(card, rg);

        GridBagConstraints g = new GridBagConstraints(); g.fill = GridBagConstraints.BOTH; g.weighty = 1;
        g.weightx = .42; g.gridx = 0; add(left, g);
        g.weightx = .58; g.gridx = 1; add(right, g);
        left.setBorder(new EmptyBorder(0, 56, 0, 30));

        seg.onChange = i -> { userLbl.setText(i == 0 ? "Roll number" : "Employee ID"); user.setText(""); err.setText(" "); };
        signBtn.addActionListener(e -> attempt());
        pass.addActionListener(e -> attempt());
        user.addActionListener(e -> pass.requestFocusInWindow());
        reg.addActionListener(e -> {
            Student s = StudentDialog.open(this, false);
            if (s != null) {
                seg.sel = 0; seg.repaint(); userLbl.setText("Roll number"); user.setText(s.roll); pass.setText(""); err.setText(" ");
                pass.requestFocusInWindow();
            }
        });
    }

    void attempt() {
        DB db = Main.db;
        String role = seg.sel == 0 ? "Student" : "Teacher";
        String u = user.getText().trim().toUpperCase(), p = new String(pass.getPassword());
        if (u.isEmpty() || p.isEmpty()) { err.setText("Please enter your " + (seg.sel == 0 ? "roll number" : "employee ID") + " and password."); return; }
        Long until = locked.get(u);
        if (until != null && until > System.currentTimeMillis()) { startLock(until); return; }
        Account a = db.accounts.get(u);
        if (a != null && a.role.equals(role) && Auth.check(a, p)) {
            int prior = a.failed; a.failed = 0; fails.remove(u); locked.remove(u);
            db.log(role + " logged in: " + a.username); Main.save();
            err.setText(" "); app.enter(a, prior);
            return;
        }
        if (a != null) { a.failed++; Main.save(); }
        int n = fails.merge(u, 1, Integer::sum);
        pass.setText("");
        if (n >= 3) {
            fails.put(u, 0); long end = System.currentTimeMillis() + 10_000; locked.put(u, end); startLock(end);
        } else {
            err.setText("Invalid ID or password. " + (3 - n) + " attempt" + (3 - n == 1 ? "" : "s") + " left.");
        }
    }

    void startLock(long until) {
        signBtn.setEnabled(false);
        if (lockTimer != null) lockTimer.stop();
        lockTimer = new javax.swing.Timer(200, null);
        lockTimer.addActionListener(e -> {
            long left = (until - System.currentTimeMillis() + 999) / 1000;
            if (left <= 0) { lockTimer.stop(); signBtn.setEnabled(true); err.setText(" "); }
            else err.setText("Too many failed attempts. Try again in " + left + "s.");
        });
        lockTimer.setInitialDelay(0); lockTimer.start();
    }

    void reset() {
        if (lockTimer != null) lockTimer.stop();
        signBtn.setEnabled(true); pass.setText(""); err.setText(" "); user.setText(""); seg.sel = 0; seg.repaint(); userLbl.setText("Roll number");
        locked.clear(); fails.clear();
    }
}

final class ThemeDialog {
    static class Swatch extends JComponent {
        final Theme t; boolean sel, hov;
        Swatch(Theme t) {
            this.t = t; setPreferredSize(new Dimension(132, 118));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                public void mouseExited(MouseEvent e) { hov = false; repaint(); }
            });
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
            int w = getWidth(), h = getHeight(), ph = h - 28;
            g2.setColor(t.bg); g2.fillRoundRect(0, 0, w - 1, ph, 12, 12);
            Shape old = g2.getClip(); g2.clip(new RoundRectangle2D.Float(0, 0, w - 1, ph, 12, 12));
            g2.setColor(t.card); g2.fillRect(0, 0, 30, ph);
            g2.setColor(t.bd); g2.fillRect(30, 0, 1, ph);
            g2.setColor(t.pr); g2.fillRoundRect(6, 10, 18, 6, 4, 4);
            g2.setColor(UI.alpha(t.mu, 150)); g2.fillRoundRect(6, 24, 18, 4, 4, 4); g2.fillRoundRect(6, 33, 18, 4, 4, 4);
            g2.setColor(t.tx); g2.fillRoundRect(40, 10, 44, 6, 4, 4);
            g2.setColor(t.card); g2.fillRoundRect(40, 24, 38, 22, 8, 8); g2.fillRoundRect(82, 24, 38, 22, 8, 8);
            g2.setColor(t.pr); g2.fillRect(40, 24, 3, 22);
            g2.setColor(t.ok); g2.fillRoundRect(86, 30, 22, 5, 4, 4);
            g2.setColor(t.pr); g2.fillRoundRect(40, ph - 22, 34, 12, 6, 6);
            g2.setColor(t.wa); g2.fillOval(84, ph - 21, 10, 10);
            g2.setColor(t.bad); g2.fillOval(98, ph - 21, 10, 10);
            g2.setClip(old);
            g2.setStroke(new BasicStroke(sel ? 2.5f : 1f));
            g2.setColor(sel ? UI.PR : hov ? UI.mix(UI.PR, .5f) : UI.BD);
            g2.drawRoundRect(sel ? 1 : 0, sel ? 1 : 0, w - (sel ? 3 : 1), ph - (sel ? 2 : 0), 12, 12);
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(UI.f(sel ? Font.BOLD : Font.PLAIN, 13)); g2.setColor(sel ? UI.PR : UI.TX);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(t.name, (w - fm.stringWidth(t.name)) / 2, ph + 19);
            if (sel) {   // check mark badge
                g2.setColor(UI.PR); g2.fillOval(w - 24, 6, 18, 18);
                g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(w - 19, 15, w - 16, 18); g2.drawLine(w - 16, 18, w - 11, 11);
            }
            g2.dispose();
        }
    }

    /** @return the theme to apply, or null when cancelled */
    static Theme open(Component owner) {
        JDialog d = UI.dialog(owner, "Choose theme");
        Theme[] pick = {Theme.current}, out = {null};
        JPanel grid = new JPanel(new GridLayout(0, 5, 12, 12)); grid.setOpaque(false);
        List<Swatch> sws = new ArrayList<>();
        List<Theme> ordered = new ArrayList<>();
        for (Theme t : Theme.ALL) if (!t.dark) ordered.add(t);   
        for (Theme t : Theme.ALL) if (t.dark) ordered.add(t);    
        for (Theme t : ordered) {
            Swatch s = new Swatch(t); s.sel = t == Theme.current; sws.add(s); grid.add(s);
            s.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { pick[0] = t; for (Swatch x : sws) { x.sel = x.t == t; x.repaint(); } }
                public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) { out[0] = t; d.dispose(); } }
            });
        }
        Btn ok = new Btn("Apply theme", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> { out[0] = pick[0]; d.dispose(); });
        Form f = new Form();
        f.plain(UI.label("Appearance", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label("Light themes on top, matching dark versions below. Your choice is remembered next time.", Font.PLAIN, 12, UI.MU), 2);
        f.plain(grid, 16);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT);
        f.plain(btns, 16);
        UI.show(d, f, 770, owner);
        return out[0];
    }
}

final class StudentDialog {
    static Student open(Component owner, boolean byTeacher) {
        DB db = Main.db;
        JDialog d = UI.dialog(owner, byTeacher ? "Add student" : "Student registration");
        Student[] out = new Student[1];
        JTextField roll = UI.field(18), name = UI.field(18), email = UI.field(18), phone = UI.field(18);
        roll.setText(Svc.nextRoll());
        Item[] depts = new Item[db.departments.size()]; int i = 0;
        for (Dept x : db.departments.values()) depts[i++] = new Item(x.id, x.name);
        JComboBox<Item> dept = UI.combo(depts);
        String[] sems = {"1", "2", "3", "4", "5", "6", "7", "8"};
        JComboBox<String> sem = UI.combo(sems); sem.setSelectedIndex(2);
        JComboBox<String> sec = UI.combo(new String[]{"A", "B"});
        JPasswordField pw = UI.pass(18), pw2 = UI.pass(18);
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn ok = new Btn(byTeacher ? "Add student" : "Create my account", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);

        Form f = new Form();
        f.plain(UI.label(byTeacher ? "Add a student" : "Create your student account", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label(byTeacher ? "The student can sign in with the roll number and password below."
                : "Your roll number is generated for you. You will use it to sign in.", Font.PLAIN, 12, UI.MU), 2);
        if (byTeacher) f.add("Roll number", roll);
        f.add("Full name", name); f.add("Email", email); f.add("Phone (03XXXXXXXXX)", phone);
        f.add("Department", dept); f.add("Semester", sem); f.add("Section", sec);
        f.add(byTeacher ? "Initial password" : "Password (min. 6 characters)", pw); f.add("Confirm password", pw2);
        f.plain(err, 10);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT);
        f.plain(btns, 6);

        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            String r = byTeacher ? roll.getText().trim().toUpperCase() : Svc.nextRoll();
            String n = name.getText().trim().replaceAll("\\s+", " "), em = email.getText().trim(), ph = phone.getText().trim().replaceAll("[\\s-]", "");
            String msg = null;
            if (byTeacher && !Svc.ROLL.matcher(r).matches()) msg = "Roll number: 4–20 letters, digits or dashes.";
            else if (byTeacher && db.accounts.containsKey(r)) msg = "That roll number is already in use.";
            else if (!Svc.NAME.matcher(n).matches()) msg = "Enter the full name (letters only).";
            else if (!Svc.EMAIL.matcher(em).matches()) msg = "Enter a valid email address.";
            else if (Svc.emailTaken(em, -1)) msg = "That email is already registered.";
            else if (!Svc.PHONE.matcher(ph).matches()) msg = "Phone must look like 03001234567.";
            else msg = Svc.checkPassword(new String(pw.getPassword()), new String(pw2.getPassword()));
            if (msg != null) { err.setText(msg); return; }
            out[0] = Svc.createStudent(r, n, em, ph, Integer.parseInt((String) sem.getSelectedItem()),
                    ((Item) dept.getSelectedItem()).id, (String) sec.getSelectedItem(), new String(pw.getPassword()), true);
            d.dispose();
            if (!byTeacher)
                UI.info(owner, "Registration successful!\n\nYour roll number (login ID) is:  " + out[0].roll
                        + "\n\nSign in with this roll number and the password you just chose.\nYou have been enrolled in the " + Svc.activeSem().name + " courses of your department, semester and section.");
        });
        UI.show(d, f, 400, owner);
        return out[0];
    }
}

final class TeacherDialog {
    static Teacher open(Component owner) {
        DB db = Main.db;
        JDialog d = UI.dialog(owner, "Add teacher");
        Teacher[] out = new Teacher[1];
        JTextField emp = UI.field(18), name = UI.field(18), email = UI.field(18);
        int n = 1; String id;
        do { id = String.format("T%03d", n++); } while (db.accounts.containsKey(id));
        emp.setText(id);
        Item[] depts = new Item[db.departments.size()]; int i = 0;
        for (Dept x : db.departments.values()) depts[i++] = new Item(x.id, x.name);
        JComboBox<Item> dept = UI.combo(depts);
        JPasswordField pw = UI.pass(18), pw2 = UI.pass(18);
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn ok = new Btn("Add teacher", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);
        Form f = new Form();
        f.plain(UI.label("Add a teacher", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label("The teacher signs in with the employee ID and password below.", Font.PLAIN, 12, UI.MU), 2);
        f.add("Employee ID", emp); f.add("Full name", name); f.add("Email", email); f.add("Department", dept);
        f.add("Initial password (min. 6 characters)", pw); f.add("Confirm password", pw2);
        f.plain(err, 10);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT); f.plain(btns, 6);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            String id2 = emp.getText().trim().toUpperCase(), nm = name.getText().trim().replaceAll("\\s+", " "), em = email.getText().trim();
            String msg;
            if (!Svc.ROLL.matcher(id2).matches()) msg = "Employee ID: 4–20 letters, digits or dashes.";
            else if (db.accounts.containsKey(id2)) msg = "That ID is already in use.";
            else if (!Svc.NAME.matcher(nm).matches()) msg = "Enter the full name (letters only).";
            else if (!Svc.EMAIL.matcher(em).matches()) msg = "Enter a valid email address.";
            else if (Svc.emailTaken(em, -1)) msg = "That email is already registered.";
            else msg = Svc.checkPassword(new String(pw.getPassword()), new String(pw2.getPassword()));
            if (msg != null) { err.setText(msg); return; }
            out[0] = Svc.createTeacher(id2, nm, em, ((Item) dept.getSelectedItem()).id, new String(pw.getPassword()));
            d.dispose();
        });
        UI.show(d, f, 400, owner);
        return out[0];
    }
}

final class Csv {
    static String q(Object v) {
        String t = String.valueOf(v);
        return t.contains(",") || t.contains("\"") || t.contains("\n") ? "\"" + t.replace("\"", "\"\"") + "\"" : t;
    }
    static void export(Component owner, String fileName, javax.swing.table.TableModel m) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export to CSV");
        fc.setSelectedFile(new File(fileName));
        if (fc.showSaveDialog(owner) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getPath() + ".csv");
        if (f.exists() && !UI.confirm(owner, f.getName() + " already exists. Replace it?", "Replace")) return;
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            w.print('\uFEFF');
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < m.getColumnCount(); c++) sb.append(c == 0 ? "" : ",").append(q(m.getColumnName(c)));
            w.println(sb);
            for (int r = 0; r < m.getRowCount(); r++) {
                sb.setLength(0);
                for (int c = 0; c < m.getColumnCount(); c++) sb.append(c == 0 ? "" : ",").append(q(m.getValueAt(r, c)));
                w.println(sb);
            }
            UI.info(owner, "Saved " + m.getRowCount() + " row" + (m.getRowCount() == 1 ? "" : "s") + " to\n" + f.getAbsolutePath());
        } catch (IOException ex) { UI.warn(owner, "Could not save the file: " + ex.getMessage()); }
    }
}

class Tag extends JComponent {
    final String text; final Color c;
    Tag(String text, Color c) {
        this.text = text; this.c = c; setFont(UI.f(Font.BOLD, 11));
        FontMetrics fm = getFontMetrics(getFont()); Dimension d = new Dimension(fm.stringWidth(text) + 18, 20);
        setPreferredSize(d); setMaximumSize(d); setMinimumSize(d);
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
        g2.setColor(UI.mix(c, .16f)); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.setColor(c); g2.setFont(getFont()); FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2); g2.dispose();
    }
}

final class Toast {
    static void show(Component any, String msg) {
        JRootPane rp = SwingUtilities.getRootPane(any); if (rp == null) return;
        JComponent glass = new JComponent() {
            float a = 0f; int rise = 24;
            { setOpaque(false);
              Anim.run(260, v -> { a = (float) v; rise = (int) (24 * (1 - v)); repaint(); }, () ->
                  new javax.swing.Timer(2400, e -> { ((javax.swing.Timer) e.getSource()).stop();
                      Anim.run(400, v -> { a = (float) (1 - v); repaint(); }, () -> { setVisible(false); rp.setGlassPane(new JPanel()); rp.getGlassPane().setVisible(false); }); }) {{ setRepeats(false); start(); }}); }
            public boolean contains(int x, int y) { return false; }   // clicks pass through
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); UI.aa(g2);
                g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, a))));
                g2.setFont(UI.f(Font.BOLD, 13)); FontMetrics fm = g2.getFontMetrics();
                int w = fm.stringWidth(msg) + 44, h = 40, x = (getWidth() - w) / 2, y = getHeight() - 70 + rise;
                g2.setColor(new Color(0, 0, 0, 40)); g2.fillRoundRect(x, y + 3, w, h, 14, 14);
                g2.setColor(UI.DARK ? UI.mix(UI.PR, .35f) : new Color(0x1f2937)); g2.fillRoundRect(x, y, w, h, 14, 14);
                g2.setColor(UI.OK); g2.fillOval(x + 14, y + h / 2 - 4, 8, 8);
                g2.setColor(Color.WHITE); g2.drawString(msg, x + 30, y + (h + fm.getAscent() - fm.getDescent()) / 2); g2.dispose();
            }
        };
        rp.setGlassPane(glass); glass.setVisible(true); rp.repaint();
    }
}

final class Comms {
    static final File DIR = new File("arms_files");
    static final String[] KINDS = {"Headline", "Notification", "Urgent"};
    static Color kindColor(String k) { return "Urgent".equals(k) ? UI.BAD : "Headline".equals(k) ? UI.PR : UI.WA; }

    static JTextArea area(int rows) {
        JTextArea t = new JTextArea(rows, 20); t.setLineWrap(true); t.setWrapStyleWord(true);
        t.setFont(UI.f(Font.PLAIN, 13)); t.setForeground(UI.TX); t.setBackground(UI.CARD); t.setCaretColor(UI.TX);
        t.setBorder(new EmptyBorder(7, 10, 7, 10)); return t;
    }
    static JScrollPane boxed(JTextArea t) {
        JScrollPane sp = new JScrollPane(t); sp.setBorder(new LineBorder(UI.BD, 1)); UI.slim(sp); return sp;
    }
    static Item[] deptItems() {
        List<Item> l = new ArrayList<>(); l.add(new Item(0, "All departments"));
        for (Dept d : Main.db.departments.values()) l.add(new Item(d.id, d.name));
        return l.toArray(new Item[0]);
    }
    static Item[] batchItems() {
        TreeSet<Integer> b = new TreeSet<>(); for (Student s : Main.db.students.values()) b.add(s.batch);
        List<Item> l = new ArrayList<>(); l.add(new Item(0, "All batches"));
        for (int y : b) l.add(new Item(y, "Batch " + y));
        return l.toArray(new Item[0]);
    }
    static String[] secItems() {
        TreeSet<String> b = new TreeSet<>(); for (Student s : Main.db.students.values()) b.add(s.sec);
        List<String> l = new ArrayList<>(); l.add("All sections"); for (String x : b) l.add("Section " + x);
        return l.toArray(new String[0]);
    }
    static String secOf(JComboBox<String> c) { return c.getSelectedIndex() <= 0 ? "" : ((String) c.getSelectedItem()).substring(8); }
    static void pickSec(JComboBox<String> c, String sec) {
        for (int i = 0; i < c.getItemCount(); i++) if (c.getItemAt(i).equals("Section " + sec)) { c.setSelectedIndex(i); return; }
        c.setSelectedIndex(0);
    }
    static void pickItem(JComboBox<Item> c, int id) {
        for (int i = 0; i < c.getItemCount(); i++) if (c.getItemAt(i).id == id) { c.setSelectedIndex(i); return; }
        c.setSelectedIndex(0);
    }
    static JComponent audience(JComboBox<Item> dept, JComboBox<Item> batch, JComboBox<String> sec, JLabel reach) {
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0)); row.setOpaque(false);
        for (Object[] x : new Object[][]{{"Department", dept}, {"Batch", batch}, {"Section", sec}}) {
            Form f = new Form(); f.add((String) x[0], (JComponent) x[1]); row.add(f);
        }
        Runnable upd = () -> {
            int n = Svc.reach(((Item) dept.getSelectedItem()).id, ((Item) batch.getSelectedItem()).id, secOf(sec));
            reach.setText("This will reach " + n + " student" + (n == 1 ? "" : "s") + ".");
            reach.setForeground(n == 0 ? UI.BAD : UI.OK);
        };
        dept.addActionListener(e -> upd.run()); batch.addActionListener(e -> upd.run()); sec.addActionListener(e -> upd.run());
        upd.run(); return row;
    }

    static String store(File src, int id) throws IOException {
        DIR.mkdirs();
        File dst = new File(DIR, id + "_" + src.getName().replaceAll("[^A-Za-z0-9._-]", "_"));
        java.nio.file.Files.copy(src.toPath(), dst.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return dst.getName();
    }
    static void open(Component owner, Material m) {
        try {
            if (!m.link.isEmpty()) { Desktop.getDesktop().browse(new java.net.URI(m.link)); return; }
            File f = new File(DIR, m.file);
            if (!f.exists()) { UI.warn(owner, "The file is no longer available on this computer."); return; }
            Desktop.getDesktop().open(f);
        } catch (Exception ex) {
            UI.info(owner, m.link.isEmpty() ? "Could not open the file automatically.\nIt is stored at:\n" + new File(DIR, m.file).getAbsolutePath()
                    : "Could not open the browser.\nLink: " + m.link);
        }
    }
    static void saveCopy(Component owner, Material m) {
        File f = new File(DIR, m.file);
        if (!f.exists()) { UI.warn(owner, "The file is no longer available on this computer."); return; }
        JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new File(m.file.substring(m.file.indexOf('_') + 1)));
        if (fc.showSaveDialog(owner) != JFileChooser.APPROVE_OPTION) return;
        try { java.nio.file.Files.copy(f.toPath(), fc.getSelectedFile().toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); Toast.show(owner, "File saved"); }
        catch (IOException ex) { UI.warn(owner, "Could not save the file: " + ex.getMessage()); }
    }

    static JComponent noticeCard(Notice n, boolean isNew) {
        DB db = Main.db;
        Card c = new Card(new BorderLayout(0, 6)); c.setBorder(new EmptyBorder(14, 18, 14, 18)); c.accent = kindColor(n.kind);
        JPanel top = new JPanel(); top.setOpaque(false); top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
        top.add(new Tag(n.kind, kindColor(n.kind)));
        if (isNew) { top.add(Box.createHorizontalStrut(6)); top.add(new Tag("NEW", UI.OK)); }
        top.add(Box.createHorizontalGlue()); top.add(UI.label(Svc.when(n.stamp), Font.PLAIN, 12, UI.MU));
        JPanel mid = new JPanel(); mid.setOpaque(false); mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        JLabel t = UI.label(n.title, Font.BOLD, 15, UI.TX), b = UI.label("<html><div style='width:640px'>" + Svc.esc(n.body) + "</div></html>", Font.PLAIN, 13, UI.TX);
        t.setAlignmentX(0f); b.setAlignmentX(0f); mid.add(t); mid.add(Box.createVerticalStrut(4)); mid.add(b);
        Teacher a = db.teachers.get(n.author);
        JLabel f = UI.label("From " + (a == null ? "Administration" : a.name) + "  ·  " + Svc.audience(n.dept, n.batch, n.sec), Font.PLAIN, 12, UI.MU);
        c.add(top, BorderLayout.NORTH); c.add(mid, BorderLayout.CENTER); c.add(f, BorderLayout.SOUTH);
        return c;
    }

    static JComponent materialCard(Component owner, Material m) {
        DB db = Main.db;
        Offering o = db.offerings.get(m.offering); Course co = o == null ? null : db.courses.get(o.course);
        Card c = new Card(new BorderLayout(14, 0)); c.setBorder(new EmptyBorder(14, 18, 14, 18)); c.accent = UI.PR;
        JPanel mid = new JPanel(); mid.setOpaque(false); mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        JPanel top = new JPanel(); top.setOpaque(false); top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS)); top.setAlignmentX(0f);
        top.add(new Tag(m.type, UI.PR)); top.add(Box.createHorizontalStrut(8));
        top.add(UI.label(co == null ? "" : co.code + " · " + co.name, Font.PLAIN, 12, UI.MU));
        JLabel t = UI.label(m.title, Font.BOLD, 15, UI.TX); t.setAlignmentX(0f); t.setBorder(new EmptyBorder(6, 0, 2, 0));
        JLabel d = UI.label("<html><div style='width:520px'>" + Svc.esc(m.desc) + "</div></html>", Font.PLAIN, 13, UI.TX); d.setAlignmentX(0f);
        Teacher a = db.teachers.get(m.author);
        JLabel f = UI.label((a == null ? "" : a.name + "  ·  ") + Svc.when(m.stamp) + "  ·  " + (m.link.isEmpty() ? "File: " + m.file.substring(m.file.indexOf('_') + 1) : "Web link"), Font.PLAIN, 12, UI.MU);
        f.setAlignmentX(0f); f.setBorder(new EmptyBorder(6, 0, 0, 0));
        mid.add(top); mid.add(t); mid.add(d); mid.add(f);
        JPanel right = new JPanel(); right.setOpaque(false); right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        Btn open = new Btn(m.link.isEmpty() ? "Open file" : "Open link", Btn.Kind.PRIMARY); open.addActionListener(e -> open(owner, m));
        right.add(Box.createVerticalGlue()); right.add(open);
        if (!m.file.isEmpty()) { Btn sv = new Btn("Save copy", Btn.Kind.GHOST); sv.addActionListener(e -> saveCopy(owner, m)); right.add(Box.createVerticalStrut(6)); right.add(sv); }
        right.add(Box.createVerticalGlue());
        c.add(mid, BorderLayout.CENTER); c.add(right, BorderLayout.EAST);
        return c;
    }
}

class StudentUI {
    final App app; final Student s; Shell shell;
    StudentUI(App app, Student s) { this.app = app; this.s = s; }

    Shell build() {
        shell = new Shell(s.name, "Student · " + s.roll, app::logout, () -> app.chooseTheme(shell));
        shell.add("dash", "Dashboard", this::dash);
        shell.add("att", "Attendance", this::att);
        shell.add("res", "Results", this::res);
        shell.add("tt", "Timetable", this::tt);
        shell.add("not", "Notices", this::notices);
        shell.add("mat", "Study Material", this::materials);
        shell.add("prof", "My Profile", this::prof);
        shell.show("dash");
        shell.badge("not", Svc.unread(s));
        return shell;
    }

    JComponent dash() {
        DB db = Main.db; Page p = new Page();
        Overall o = db.overall(s.id);
        p.title("Welcome, " + s.name.split(" ")[0]);
        p.sub(s.roll + "  ·  " + db.departments.get(s.dept).name + "  ·  Semester " + s.sem + "  ·  " + Svc.activeSem().name + " (Session " + Main.SESSION + ")");
        Color ac = Double.isNaN(o.att()) ? UI.TX : o.att() >= 75 ? UI.OK : UI.BAD;
        p.put(UI.cards(UI.stat(UI.p0(o.att()), "Overall attendance", ac),
                UI.stat(UI.p1(o.score()), "Overall score" + (Double.isNaN(o.score()) ? "" : " · grade " + Grades.grade(o.score())), UI.TX),
                UI.stat(Double.isNaN(o.gpa()) ? "—" : String.format("%.2f", o.gpa()), "Semester GPA (out of 4.00)", UI.PR),
                UI.stat(String.valueOf(o.courses), "Courses · " + o.credits + " credit hours", UI.TX)), 16);

        List<Enrollment> es = db.enrOfStudent(s.id);
        List<String> low = new ArrayList<>();
        for (Enrollment e : es) { double a = db.attPct(e.id); if (!Double.isNaN(a) && a < 75) low.add(db.courses.get(db.offerings.get(e.offering).course).name + " (" + UI.p0(a) + ")"); }
        if (!low.isEmpty()) {
            Card w = new Card(new BorderLayout()); w.fill = UI.mix(UI.WA, .12f); w.setBorder(new EmptyBorder(12, 16, 12, 16));
            w.add(UI.label("<html><b>Attendance warning.</b> Below the 75% minimum in: " + String.join(", ", low) + ".</html>", Font.PLAIN, 13, UI.TX));
            p.put(w, 16);
        }

        List<Notice> heads = new ArrayList<>();
        for (Notice n : Svc.noticesFor(s)) if (!"Notification".equals(n.kind) && heads.size() < 3) heads.add(n);
        if (!heads.isEmpty()) {
            p.h3("Latest headlines");
            for (Notice n : heads) {
                JComponent c = Comms.noticeCard(n, !n.readBy.contains(s.roll.toUpperCase()));
                c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                c.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { shell.show("not"); } });
                p.put(c, 8);
            }
        }
        p.h3("My courses");
        DefaultTableModel m = UI.model("Course", "Teacher", "Credits", "Attendance", "Score", "Grade");
        for (Enrollment e : es) {
            Offering off = db.offerings.get(e.offering); double[] sc = db.score(e.id);
            m.addRow(new Object[]{db.offShort(off), db.teachers.get(off.teacher).name, db.courses.get(off.course).cr, db.attPct(e.id),
                    UI.p1(sc[2]), Double.isNaN(sc[2]) ? "—" : Grades.grade(sc[2])});
        }
        JTable t = UI.table(m, 2, 4);
        t.getColumnModel().getColumn(3).setCellRenderer(new BarR(true));
        t.getColumnModel().getColumn(5).setCellRenderer(new PillR());
        p.put(UI.tableCard(t, false), 16);

        p.h3("Today's classes · " + LocalDate.now().format(UI.LONG));
        String today = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        DefaultTableModel tm = UI.model("Time", "Course", "Room", "Teacher");
        Set<Integer> mine = new HashSet<>(); for (Enrollment e : es) mine.add(e.offering);
        List<Slot> ts = new ArrayList<>();
        for (Slot sl : db.slots.values()) if (mine.contains(sl.offering) && sl.day.equals(today)) ts.add(sl);
        Collections.sort(ts, (a, b) -> a.from.compareTo(b.from));
        for (Slot sl : ts) { Offering off = db.offerings.get(sl.offering);
            tm.addRow(new Object[]{sl.from + " – " + sl.to, db.offShort(off), db.rooms.get(sl.room).no, db.teachers.get(off.teacher).name}); }
        JTable tt = UI.table(tm);
        p.put(UI.tableCard(tt, false));
        return p;
    }

    JComponent att() {
        DB db = Main.db; Page p = new Page();
        p.title("Attendance"); p.sub("Your attendance record, class by class. The minimum required attendance is 75%.");
        List<Enrollment> es = db.enrOfStudent(s.id);

        p.h3("Summary by course");
        DefaultTableModel sm = UI.model("Course", "Teacher", "Classes", "Present", "Absent", "Attendance", "Status");
        for (Enrollment e : es) {
            Offering off = db.offerings.get(e.offering); TreeMap<String, Character> m = db.att.get(e.id);
            int tot = m == null ? 0 : m.size(), pr = 0;
            if (m != null) for (char c : m.values()) if (c == 'P') pr++;
            double pc = db.attPct(e.id);
            sm.addRow(new Object[]{db.offShort(off), db.teachers.get(off.teacher).name, tot, pr, tot - pr, pc,
                    Double.isNaN(pc) ? "—" : pc >= 75 ? "OK" : "Short"});
        }
        JTable st = UI.table(sm, 2, 3, 4);
        st.getColumnModel().getColumn(5).setCellRenderer(new BarR(true));
        st.getColumnModel().getColumn(6).setCellRenderer(new PillR());
        p.put(UI.tableCard(st, false), 16);

        p.h3("Attendance list");
        Item[] ci = new Item[es.size() + 1]; ci[0] = new Item(0, "All courses");
        for (int i = 0; i < es.size(); i++) ci[i + 1] = new Item(es.get(i).offering, db.offShort(db.offerings.get(es.get(i).offering)));
        JComboBox<Item> cf = UI.combo(ci);
        JComboBox<String> sf = UI.combo(new String[]{"All statuses", "Present", "Absent"});
        JLabel count = UI.label(" ", Font.PLAIN, 12, UI.MU);
        DefaultTableModel lm = UI.model("Sr", "Date", "Course", "Teacher", "Status");
        JTable lt = UI.table(lm, 0);
        lt.getColumnModel().getColumn(0).setMaxWidth(60);
        lt.getColumnModel().getColumn(4).setCellRenderer(new PillR());
        Runnable fill = () -> {
            lm.setRowCount(0);
            int cid = ((Item) cf.getSelectedItem()).id; String stf = (String) sf.getSelectedItem();
            List<Object[]> rows = new ArrayList<>();
            for (Enrollment e : es) {
                if (cid != 0 && e.offering != cid) continue;
                TreeMap<String, Character> m = db.att.get(e.id); if (m == null) continue;
                Offering off = db.offerings.get(e.offering);
                for (Map.Entry<String, Character> en : m.entrySet()) {
                    String status = en.getValue() == 'P' ? "Present" : "Absent";
                    if (!stf.equals("All statuses") && !stf.equals(status)) continue;
                    rows.add(new Object[]{en.getKey(), db.offShort(off), db.teachers.get(off.teacher).name, status});
                }
            }
            Collections.sort(rows, (a, b) -> { int c = ((String) b[0]).compareTo((String) a[0]); return c != 0 ? c : ((String) a[1]).compareTo((String) b[1]); });
            int n = 1;
            for (Object[] r : rows) lm.addRow(new Object[]{n++, LocalDate.parse((String) r[0]).format(UI.LONG), r[1], r[2], r[3]});
            count.setText(rows.size() + " record" + (rows.size() == 1 ? "" : "s"));
        };
        fill.run();
        cf.addActionListener(e -> fill.run()); sf.addActionListener(e -> fill.run());
        Btn exa = new Btn("Export CSV", Btn.Kind.GHOST);
        exa.addActionListener(e -> Csv.export(shell, s.roll + "_attendance.csv", lm));
        JPanel fb = UI.bar(cf, sf, count, exa);
        p.put(fb, 10);
        p.put(UI.tableCard(lt, false));
        return p;
    }

    JComponent res() {
        DB db = Main.db; Page p = new Page();
        p.title("Examination results"); p.sub("Marks for every quiz, assignment, midterm, project and final. Grade scale: A ≥ 85 · B ≥ 70 · C ≥ 60 · D ≥ 50 · F below 50.");
        List<Enrollment> es = db.enrOfStudent(s.id); Overall o = db.overall(s.id);
        p.put(UI.cards(UI.stat(UI.p1(o.score()), "Overall percentage", UI.TX),
                UI.stat(Double.isNaN(o.score()) ? "—" : Grades.grade(o.score()), "Overall grade", Double.isNaN(o.score()) ? UI.TX : o.score() >= 70 ? UI.OK : o.score() >= 50 ? UI.WA : UI.BAD),
                UI.stat(Double.isNaN(o.gpa()) ? "—" : String.format("%.2f", o.gpa()), "Semester GPA (out of 4.00)", UI.PR),
                UI.stat(String.valueOf(o.credits), "Credit hours", UI.TX)), 16);

        p.h3("Result summary");
        DefaultTableModel sm = UI.model("Course", "Credits", "Obtained", "Total", "Percentage", "Grade", "Grade points");
        Btn exr = new Btn("Export transcript (CSV)", Btn.Kind.GHOST);
        exr.addActionListener(e -> Csv.export(shell, s.roll + "_transcript.csv", sm));
        p.put(UI.bar(exr), 10);
        for (Enrollment e : es) {
            Offering off = db.offerings.get(e.offering); double[] sc = db.score(e.id);
            boolean has = sc[1] > 0;
            sm.addRow(new Object[]{db.offShort(off), db.courses.get(off.course).cr, has ? UI.num(sc[0]) : "—", has ? UI.num(sc[1]) : "—",
                    UI.p1(sc[2]), has ? Grades.grade(sc[2]) : "—", has ? String.format("%.1f", Grades.points(sc[2])) : "—"});
        }
        JTable st = UI.table(sm, 1, 2, 3, 4, 6);
        st.getColumnModel().getColumn(5).setCellRenderer(new PillR());
        p.put(UI.tableCard(st, false), 16);

        p.h3("Assessment details");
        if (es.isEmpty()) { p.put(UI.label("You are not enrolled in any course yet.", Font.PLAIN, 13, UI.MU)); return p; }
        Item[] ci = new Item[es.size()];
        for (int i = 0; i < es.size(); i++) ci[i] = new Item(es.get(i).id, db.offShort(db.offerings.get(es.get(i).offering)));
        JComboBox<Item> cb = UI.combo(ci);
        DefaultTableModel dm = UI.model("Assessment", "Type", "Date", "Total marks", "Obtained", "Percentage", "Status");
        JTable dt = UI.table(dm, 3, 4, 5);
        dt.getColumnModel().getColumn(6).setCellRenderer(new PillR());
        Runnable fill = () -> {
            dm.setRowCount(0);
            Enrollment e = db.enrollments.get(((Item) cb.getSelectedItem()).id);
            Map<Integer, Double> mk = db.marks.get(e.id);
            for (Assessment a : db.assessments.values()) {
                if (a.offering != e.offering) continue;
                Double v = mk == null ? null : mk.get(a.id);
                dm.addRow(new Object[]{a.title, a.type, LocalDate.parse(a.date).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)),
                        a.total, v == null ? "—" : UI.num(v), v == null ? "—" : UI.p1(100.0 * v / a.total), v == null ? "Pending" : "OK"});
            }
        };
        fill.run(); cb.addActionListener(e -> fill.run());
        p.put(UI.bar(cb), 10);
        p.put(UI.tableCard(dt, false));
        return p;
    }

    JComponent tt() {
        DB db = Main.db; Page p = new Page();
        p.title("Weekly timetable"); p.sub("Your classes for " + Svc.activeSem().name + ".");
        Set<Integer> mine = new HashSet<>();
        for (Enrollment e : db.enrOfStudent(s.id)) mine.add(e.offering);
        List<Slot> sl = new ArrayList<>();
        for (Slot x : db.slots.values()) if (mine.contains(x.offering)) sl.add(x);
        p.put(UI.timetable(sl));
        return p;
    }

    JComponent notices() {
        Page p = new Page();
        p.title("Notices & headlines"); p.sub("Messages from your teachers for " + Svc.audience(s.dept, s.batch, s.sec) .replace("All ", "") + " — newest first.");
        List<Notice> all = Svc.noticesFor(s);
        String me = s.roll.toUpperCase();
        Set<Integer> fresh = new HashSet<>();
        for (Notice n : all) if (n.readBy.add(me)) fresh.add(n.id);        
        if (!fresh.isEmpty()) Main.save();
        shell.badge("not", 0);
        JComboBox<String> kind = UI.combo(new String[]{"All types", "Headline", "Notification", "Urgent"});
        JPanel list = new JPanel(new Page.VStack()); list.setOpaque(false);
        JLabel count = UI.label(" ", Font.PLAIN, 12, UI.MU);
        Runnable fill = () -> {
            list.removeAll(); int shown = 0;
            for (Notice n : all) {
                if (kind.getSelectedIndex() > 0 && !n.kind.equals(kind.getSelectedItem())) continue;
                JComponent c = Comms.noticeCard(n, fresh.contains(n.id)); c.putClientProperty("gap", 10); list.add(c); shown++;
            }
            if (shown == 0) { JLabel e = UI.label("Nothing here yet.", Font.PLAIN, 13, UI.MU); e.setBorder(new EmptyBorder(8, 2, 0, 0)); list.add(e); }
            count.setText(shown + " of " + all.size() + " shown" + (fresh.isEmpty() ? "" : "  ·  " + fresh.size() + " new"));
            list.revalidate(); list.repaint();
        };
        kind.addActionListener(e -> fill.run()); fill.run();
        p.put(UI.bar(UI.label("Show", Font.PLAIN, 12, UI.MU), kind, count), 12);
        p.put(list);
        return p;
    }

    JComponent materials() {
        DB db = Main.db; Page p = new Page();
        p.title("Study material"); p.sub("Slides, notes, assignments and links shared with your department, batch and section.");
        List<Material> all = Svc.materialsFor(s);
        Hint q = new Hint("Search title or description…", 20);
        List<Item> cs = new ArrayList<>(); cs.add(new Item(0, "All courses"));
        Set<Integer> seen = new HashSet<>();
        for (Material m : all) { Offering o = db.offerings.get(m.offering); if (o != null && seen.add(o.course)) cs.add(new Item(o.course, db.courses.get(o.course).code + " · " + db.courses.get(o.course).name)); }
        JComboBox<Item> course = UI.combo(cs.toArray(new Item[0]));
        JPanel list = new JPanel(new Page.VStack()); list.setOpaque(false);
        Runnable fill = () -> {
            list.removeAll(); int shown = 0; String qq = q.getText().trim().toLowerCase();
            for (Material m : all) {
                Offering o = db.offerings.get(m.offering);
                if (course.getSelectedIndex() > 0 && (o == null || o.course != ((Item) course.getSelectedItem()).id)) continue;
                if (!qq.isEmpty() && !(m.title + " " + m.desc).toLowerCase().contains(qq)) continue;
                JComponent c = Comms.materialCard(shell, m); c.putClientProperty("gap", 10); list.add(c); shown++;
            }
            if (shown == 0) { JLabel e = UI.label(all.isEmpty() ? "No study material has been shared with you yet." : "No material matches your search.", Font.PLAIN, 13, UI.MU); e.setBorder(new EmptyBorder(8, 2, 0, 0)); list.add(e); }
            list.revalidate(); list.repaint();
        };
        q.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
        });
        course.addActionListener(e -> fill.run()); fill.run();
        p.put(UI.searchBar(q, course), 12);
        p.put(list);
        return p;
    }

    JComponent prof() {
        DB db = Main.db; Page p = new Page();
        p.title("My profile"); p.sub("Your personal information and account security.");
        JPanel two = new JPanel(new GridLayout(1, 2, 14, 0)); two.setOpaque(false);

        Card a = new Card(new BorderLayout()); a.setBorder(new EmptyBorder(18, 20, 20, 20));
        Form f = new Form();
        f.plain(UI.label("Personal information", Font.BOLD, 15, UI.TX), 0);
        f.add("Full name", ro(s.name)); f.add("Roll number", ro(s.roll));
        f.add("Department", ro(db.departments.get(s.dept).name));
        f.add("Semester / Session", ro("Semester " + s.sem + "  ·  Session " + Main.SESSION));
        JTextField em = UI.field(18), ph = UI.field(18); em.setText(s.email); ph.setText(s.phone);
        f.add("Email", em); f.add("Phone", ph);
        JLabel msg = UI.label(" ", Font.PLAIN, 12, UI.OK);
        Btn save = new Btn("Save contact details", Btn.Kind.PRIMARY);
        f.plain(msg, 10); f.plain(save, 4);
        save.addActionListener(e -> {
            String e1 = em.getText().trim(), p1 = ph.getText().trim().replaceAll("[\\s-]", "");
            msg.setForeground(UI.BAD);
            if (!Svc.EMAIL.matcher(e1).matches()) { msg.setText("Enter a valid email address."); return; }
            if (Svc.emailTaken(e1, s.id)) { msg.setText("That email is used by another account."); return; }
            if (!Svc.PHONE.matcher(p1).matches()) { msg.setText("Phone must look like 03001234567."); return; }
            s.email = e1; s.phone = p1; db.log(s.roll + " updated contact details"); Main.save();
            msg.setForeground(UI.OK); msg.setText("Saved.");
        });
        a.add(f, BorderLayout.NORTH);

        Card b = new Card(new BorderLayout()); b.setBorder(new EmptyBorder(18, 20, 20, 20));
        Form g = new Form();
        g.plain(UI.label("Change password", Font.BOLD, 15, UI.TX), 0);
        JPasswordField cur = UI.pass(18), n1 = UI.pass(18), n2 = UI.pass(18);
        g.add("Current password", cur); g.add("New password (min. 6 characters)", n1); g.add("Confirm new password", n2);
        JLabel pm = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn pb = new Btn("Update password", Btn.Kind.PRIMARY);
        g.plain(pm, 10); g.plain(pb, 4);
        pb.addActionListener(e -> {
            Account ac = db.accounts.get(s.roll.toUpperCase()); pm.setForeground(UI.BAD);
            String np = new String(n1.getPassword());
            if (!Auth.check(ac, new String(cur.getPassword()))) { pm.setText("Current password is incorrect."); return; }
            String er = Svc.checkPassword(np, new String(n2.getPassword()));
            if (er != null) { pm.setText(er); return; }
            Auth.setPassword(ac, np); db.log(s.roll + " changed password"); Main.save();
            cur.setText(""); n1.setText(""); n2.setText(""); pm.setForeground(UI.OK); pm.setText("Password updated.");
        });
        b.add(g, BorderLayout.NORTH);
        two.add(a); two.add(b);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(two, BorderLayout.NORTH);
        p.put(top);
        return p;
    }

    static JTextField ro(String t) {
        JTextField f = UI.field(18); f.setText(t); f.setEditable(false); f.setBackground(UI.mix(UI.MU, .07f)); f.setFocusable(false); return f;
    }
}

class TeacherUI {
    final App app; final Teacher me; Shell shell;
    int off = 1; Integer sel; int ttPick = 0;
    final Deque<Runnable> undoAtt = new ArrayDeque<>(), undoRes = new ArrayDeque<>();   // stacks
    TeacherUI(App app, Teacher t) { this.app = app; this.me = t; if (!Main.db.offerings.isEmpty()) off = Main.db.offerings.keySet().iterator().next(); }

    Shell build() {
        shell = new Shell(me.name, "Teacher · " + me.emp, app::logout, () -> app.chooseTheme(shell));
        shell.add("dash", "Dashboard", this::dash);
        shell.add("stu", "Students", this::stu);
        shell.add("tea", "Teachers", this::tea);
        shell.add("crs", "Courses", this::crs);
        shell.add("tt", "Timetable", this::tt);
        shell.add("att", "Attendance", this::att);
        shell.add("res", "Results", this::res);
        shell.add("ntc", "Notices", this::ntc);
        shell.add("mat", "Study Material", this::mat);
        shell.add("prof", "My Profile", this::prof);
        shell.show("dash");
        return shell;
    }

    static boolean has(String q, String... f) { return q.isEmpty() || String.join(" ", f).toLowerCase().contains(q.toLowerCase()); }

    JComponent dash() {
        DB db = Main.db; Page p = new Page();
        p.title("Dashboard"); p.sub("Welcome back, " + me.name + ".  ·  Session " + Main.SESSION);
        int pr = 0, tot = 0;
        for (TreeMap<String, Character> m : db.att.values()) for (char c : m.values()) { tot++; if (c == 'P') pr++; }
        Semester sm = Svc.activeSem();
        p.put(UI.cards(UI.stat(String.valueOf(db.students.size()), "Students", UI.TX), UI.stat(String.valueOf(db.teachers.size()), "Teachers", UI.TX),
                UI.stat(String.valueOf(db.courses.size()), "Courses", UI.TX), UI.stat(String.valueOf(db.enrollments.size()), "Enrollments", UI.TX),
                UI.stat(tot == 0 ? "—" : UI.p0(100.0 * pr / tot), "Overall attendance", UI.TX),
                UI.stat(sm.name, "Active semester", UI.PR)), 16);

        p.h3("Average score per course offering");
        DefaultTableModel m = UI.model("Offering", "Enrolled", "Average");
        for (Offering o : db.offerings.values()) {
            List<Enrollment> es = db.enrOf(o.id); if (es.isEmpty()) continue;
            double sum = 0; int n = 0;
            for (Enrollment e : es) { double v = db.score(e.id)[2]; if (!Double.isNaN(v)) { sum += v; n++; } }
            m.addRow(new Object[]{db.offName(o), es.size() + "/" + o.max, n == 0 ? Double.NaN : sum / n});
        }
        JTable t = UI.table(m, 1); t.getColumnModel().getColumn(2).setCellRenderer(new BarR(false));
        p.put(UI.tableCard(t, false), 16);

        PriorityQueue<Object[]> pq = new PriorityQueue<>((a, b) -> Double.compare((Double) b[1], (Double) a[1]));
        for (Student s : db.students.values()) { double sc = db.overall(s.id).score(); if (!Double.isNaN(sc)) pq.add(new Object[]{s, sc}); }
        DefaultTableModel tm = UI.model("#", "Student", "Score", "Grade");
        for (int i = 1; i <= 5 && !pq.isEmpty(); i++) {
            Object[] r = pq.poll(); Student s = (Student) r[0];
            tm.addRow(new Object[]{i, s.name + "  (" + s.roll + ")", UI.p1((Double) r[1]), Grades.grade((Double) r[1])});
        }
        JTable tt = UI.table(tm, 0, 2); tt.getColumnModel().getColumn(0).setMaxWidth(48); tt.getColumnModel().getColumn(3).setCellRenderer(new PillR());

        JPanel act = new JPanel(); act.setOpaque(false); act.setLayout(new BoxLayout(act, BoxLayout.Y_AXIS));
        Card ac = new Card(new BorderLayout()); ac.setBorder(new EmptyBorder(8, 14, 8, 14));
        Iterator<String> it = db.activity.descendingIterator(); int k = 0;
        while (it.hasNext() && k++ < 7) {
            JLabel l = UI.label(it.next(), Font.PLAIN, 12, UI.TX); l.setBorder(new EmptyBorder(5, 0, 5, 0)); l.setAlignmentX(0f); act.add(l);
        }
        ac.add(act, BorderLayout.NORTH);

        JPanel two = new JPanel(new GridLayout(1, 2, 14, 0)); two.setOpaque(false);
        JPanel l1 = new JPanel(new BorderLayout()); l1.setOpaque(false);
        l1.add(UI.label("Top performers", Font.BOLD, 15, UI.TX), BorderLayout.NORTH);
        JPanel w1 = new JPanel(new BorderLayout()); w1.setOpaque(false); w1.setBorder(new EmptyBorder(8, 0, 0, 0)); w1.add(UI.tableCard(tt, false), BorderLayout.NORTH); l1.add(w1);
        JPanel l2 = new JPanel(new BorderLayout()); l2.setOpaque(false);
        l2.add(UI.label("Recent activity", Font.BOLD, 15, UI.TX), BorderLayout.NORTH);
        JPanel w2 = new JPanel(new BorderLayout()); w2.setOpaque(false); w2.setBorder(new EmptyBorder(8, 0, 0, 0)); w2.add(ac, BorderLayout.NORTH); l2.add(w2);
        two.add(l1); two.add(l2);
        JPanel topAlign = new JPanel(new BorderLayout()); topAlign.setOpaque(false); topAlign.add(two, BorderLayout.NORTH);
        p.put(topAlign, 16);

        p.h3("Students per department");
        DefaultTableModel dm = UI.model("Department", "Students", "Teachers");
        for (Dept d : db.departments.values()) {
            int sc = 0, tc = 0;
            for (Student s : db.students.values()) if (s.dept == d.id) sc++;
            for (Teacher x : db.teachers.values()) if (x.dept == d.id) tc++;
            dm.addRow(new Object[]{d.name, sc, tc});
        }
        p.put(UI.tableCard(UI.table(dm, 1, 2), false));
        return p;
    }

    JComponent stu() {
        if (sel != null && Main.db.students.containsKey(sel)) return stuDetail(Main.db.students.get(sel));
        DB db = Main.db; Page p = new Page();
        p.title("Students"); p.sub("Click a row to select a student, double-click to open the full record.");
        Hint q = new Hint("Search name, roll number or email…", 20);
        Btn add = new Btn("+ Add student", Btn.Kind.PRIMARY), view = new Btn("View", Btn.Kind.GHOST),
                edit = new Btn("Edit name", Btn.Kind.GHOST),
                reset = new Btn("Reset password", Btn.Kind.GHOST), del = new Btn("Delete", Btn.Kind.DANGER);
        Btn exp = new Btn("Export CSV", Btn.Kind.GHOST);
        DefaultTableModel m = UI.model("Roll no", "Name", "Email", "Phone", "Sem", "Department", "Batch", "Sec");
        JTable t = UI.table(m, 4, 6, 7);
        JComboBox<Item> fd = UI.combo(Comms.deptItems()), fb = UI.combo(Comms.batchItems());
        JComboBox<String> fs = UI.combo(Comms.secItems());
        JLabel cnt = UI.label(" ", Font.PLAIN, 12, UI.MU);
        Runnable fill = () -> {
            m.setRowCount(0);
            for (Student s : db.students.values())
                if (has(q.getText().trim(), s.name, s.roll, s.email) && Svc.reaches(((Item) fd.getSelectedItem()).id, ((Item) fb.getSelectedItem()).id, Comms.secOf(fs), s))
                    m.addRow(new Object[]{s.roll, s.name, s.email, s.phone, s.sem, db.departments.get(s.dept).name, s.batch, s.sec});
            cnt.setText(m.getRowCount() + " of " + db.students.size() + " students");
        };
        fd.addActionListener(e -> fill.run()); fb.addActionListener(e -> fill.run()); fs.addActionListener(e -> fill.run());
        p.put(UI.searchBar(q, add, view, edit, reset, del, exp), 10);
        p.put(UI.bar(UI.label("Filter", Font.PLAIN, 12, UI.MU), fd, fb, fs, cnt), 10);
        fill.run();
        q.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
        });
        java.util.function.Supplier<Student> chosen = () -> {
            int r = t.getSelectedRow();
            if (r < 0) { UI.warn(shell, "Select a student in the table first."); return null; }
            return db.students.get(db.accounts.get(((String) m.getValueAt(r, 0)).toUpperCase()).refId);
        };
        view.addActionListener(e -> { Student s = chosen.get(); if (s != null) { sel = s.id; shell.show("stu"); } });
        t.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) view.doClick(); }
        });
        add.addActionListener(e -> { if (StudentDialog.open(shell, true) != null) shell.show("stu"); });
        edit.addActionListener(e -> { Student s = chosen.get(); if (s != null) rename(s); });
        reset.addActionListener(e -> { Student s = chosen.get(); if (s != null) resetPw(s); });
        del.addActionListener(e -> { Student s = chosen.get(); if (s != null) delete(s); });
        exp.addActionListener(e -> Csv.export(shell, "students.csv", m));
        p.put(UI.tableCard(t, false));
        return p;
    }

    void delete(Student s) {
        if (UI.confirm(shell, "Delete " + s.name + " (" + s.roll + ")?\nTheir account, enrollments, attendance and results are removed too.", "Delete")) {
            Svc.deleteStudent(s); sel = null; shell.show("stu");
        }
    }

    void rename(Student s) {
        DB db = Main.db;
        JDialog d = UI.dialog(shell, "Edit name");
        JTextField n = UI.field(18); n.setText(s.name);
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn ok = new Btn("Save", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);
        Form f = new Form();
        f.plain(UI.label("Edit student name", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label(s.roll, Font.PLAIN, 12, UI.MU), 2);
        f.add("Full name", n); f.plain(err, 10);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT); f.plain(btns, 6);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            String nm = n.getText().trim().replaceAll("\\s+", " ");
            if (!Svc.NAME.matcher(nm).matches()) { err.setText("Enter the full name (letters only)."); return; }
            db.log(me.emp + " renamed " + s.roll + " from " + s.name + " to " + nm);
            s.name = nm; Main.save(); d.dispose(); shell.show("stu");
        });
        UI.show(d, f, 380, shell);
    }

    void resetPw(Student s) {
        JDialog d = UI.dialog(shell, "Reset password");
        JPasswordField a = UI.pass(18), b = UI.pass(18); JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn ok = new Btn("Set password", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);
        Form f = new Form();
        f.plain(UI.label("Reset password", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label(s.name + " · " + s.roll, Font.PLAIN, 12, UI.MU), 2);
        f.add("New password (min. 6 characters)", a); f.add("Confirm password", b); f.plain(err, 10);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT); f.plain(btns, 6);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            String er = Svc.checkPassword(new String(a.getPassword()), new String(b.getPassword()));
            if (er != null) { err.setText(er); return; }
            Auth.setPassword(Main.db.accounts.get(s.roll.toUpperCase()), new String(a.getPassword()));
            Main.db.log(me.emp + " reset the password of " + s.roll); Main.save(); d.dispose();
            UI.info(shell, "Password updated for " + s.name + ".");
        });
        UI.show(d, f, 380, shell);
    }

    JComponent stuDetail(Student s) {
        DB db = Main.db; Page p = new Page();
        Btn back = new Btn("← Back", Btn.Kind.GHOST), edit = new Btn("Edit name", Btn.Kind.GHOST),
                reset = new Btn("Reset password", Btn.Kind.GHOST), del = new Btn("Delete", Btn.Kind.DANGER);
        back.addActionListener(e -> { sel = null; shell.show("stu"); });
        edit.addActionListener(e -> rename(s));
        reset.addActionListener(e -> resetPw(s)); del.addActionListener(e -> delete(s));
        p.put(UI.bar(back, edit, reset, del), 10);
        p.title(s.name);
        p.put(UI.label(s.email + "  ·  " + s.phone, Font.PLAIN, 13, UI.MU), 14);
        Overall o = db.overall(s.id);
        p.put(UI.cards(UI.stat(s.roll, "Roll no", UI.TX), UI.stat(db.departments.get(s.dept).code, db.departments.get(s.dept).name, UI.TX),
                UI.stat(String.valueOf(s.sem), "Semester", UI.TX), UI.stat(UI.p0(o.att()), "Attendance", UI.TX), UI.stat(UI.p1(o.score()), "Score", UI.TX)), 16);
        p.h3("Enrolled courses");
        DefaultTableModel m = UI.model("Course", "Teacher", "Attendance", "Marks", "Grade");
        for (Enrollment e : db.enrOfStudent(s.id)) {
            Offering off = db.offerings.get(e.offering); double[] sc = db.score(e.id);
            m.addRow(new Object[]{db.offName(off), db.teachers.get(off.teacher).name, db.attPct(e.id),
                    UI.num(sc[0]) + "/" + UI.num(sc[1]), Double.isNaN(sc[2]) ? "—" : Grades.grade(sc[2]) + " (" + UI.p1(sc[2]) + ")"});
        }
        JTable t = UI.table(m, 3); t.getColumnModel().getColumn(2).setCellRenderer(new BarR(true));
        p.put(UI.tableCard(t, false));
        return p;
    }

    JComponent tea() {
        DB db = Main.db; Page p = new Page(); p.title("Teachers"); p.sub("Faculty members and the courses they teach.");
        Hint q = new Hint("Search teachers…", 20);
        Btn addT = new Btn("+ Add teacher", Btn.Kind.PRIMARY), delT = new Btn("Delete", Btn.Kind.DANGER);
        p.put(UI.searchBar(q, addT, delT), 10);
        DefaultTableModel m = UI.model("ID", "Name", "Email", "Department", "Offerings");
        Runnable fill = () -> {
            m.setRowCount(0);
            for (Teacher t : db.teachers.values()) if (has(q.getText().trim(), t.name, t.emp, t.email)) {
                List<String> cs = new ArrayList<>();
                for (Offering o : db.offerings.values()) if (o.teacher == t.id) cs.add(db.courses.get(o.course).code);
                m.addRow(new Object[]{t.emp, t.name, t.email, db.departments.get(t.dept).name, cs.isEmpty() ? "—" : String.join(", ", new LinkedHashSet<>(cs))});
            }
        };
        fill.run();
        q.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { fill.run(); }
        });
        JTable tt = UI.table(m);
        addT.addActionListener(e -> { if (TeacherDialog.open(shell) != null) shell.show("tea"); });
        delT.addActionListener(e -> {
            int r = tt.getSelectedRow();
            if (r < 0) { UI.warn(shell, "Select a teacher in the table first."); return; }
            Teacher t = db.teachers.get(db.accounts.get(((String) m.getValueAt(r, 0)).toUpperCase()).refId);
            if (!UI.confirm(shell, "Delete " + t.name + " (" + t.emp + ")?\nTheir login account is removed too.", "Delete")) return;
            String er = Svc.deleteTeacher(t, me);
            if (er != null) UI.warn(shell, er); else shell.show("tea");
        });
        p.put(UI.tableCard(tt, false));
        return p;
    }

    JComponent crs() {
        DB db = Main.db; Page p = new Page();
        Btn add = new Btn("+ Add course", Btn.Kind.PRIMARY), delc = new Btn("Delete course", Btn.Kind.DANGER);
        p.title("Courses & offerings"); p.sub("Courses taught this session and the sections open for enrolment.");
        p.put(UI.bar(add, delc), 10);
        DefaultTableModel cm = UI.model("Code", "Course", "Credits", "Teacher");
        List<Course> clist = new ArrayList<>(db.courses.values());
        for (Course c : clist) cm.addRow(new Object[]{c.code, c.name, c.cr, db.teachers.get(c.teacher).name});
        JTable ct = UI.table(cm, 2);
        p.put(UI.tableCard(ct, false), 16);

        p.h3("Offerings");
        Btn enrol = new Btn("+ Enrol student into selected offering", Btn.Kind.GHOST);
        p.put(UI.bar(enrol), 10);
        DefaultTableModel om = UI.model("Offering", "Teacher", "Enrolled", "Status");
        List<Offering> ol = new ArrayList<>(db.offerings.values());
        for (Offering o : ol) om.addRow(new Object[]{db.offName(o), db.teachers.get(o.teacher).name, db.enrOf(o.id).size() + "/" + o.max, o.status});
        JTable ot = UI.table(om, 2); ot.getColumnModel().getColumn(3).setCellRenderer(new PillR());
        p.put(UI.tableCard(ot, false));

        add.addActionListener(e -> addCourse());
        delc.addActionListener(e -> {
            int r = ct.getSelectedRow();
            if (r < 0) { UI.warn(shell, "Select a course in the table first."); return; }
            Course c = clist.get(r);
            if (UI.confirm(shell, "Delete " + c.code + " · " + c.name + "?\nIts offerings, timetable slots, assessments, enrollments, attendance and marks are removed too.", "Delete")) {
                Svc.deleteCourse(c);
                if (!db.offerings.containsKey(off)) off = db.offerings.isEmpty() ? -1 : db.offerings.keySet().iterator().next();
                shell.show("crs");
            }
        });
        enrol.addActionListener(e -> {
            int r = ot.getSelectedRow();
            if (r < 0) { UI.warn(shell, "Select an offering in the table first."); return; }
            enrolDialog(ol.get(r));
        });
        return p;
    }

    void addCourse() {
        DB db = Main.db;
        JDialog d = UI.dialog(shell, "Add course");
        JTextField code = UI.field(18), name = UI.field(18);
        JComboBox<String> cr = UI.combo(new String[]{"1", "2", "3", "4"}); cr.setSelectedItem("3");
        Item[] ts = new Item[db.teachers.size()]; int i = 0;
        for (Teacher t : db.teachers.values()) ts[i++] = new Item(t.id, t.name);
        JComboBox<Item> tc = UI.combo(ts);
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn ok = new Btn("Add course", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);
        Form f = new Form();
        f.plain(UI.label("Add a course", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label("An open section A is created for " + Svc.activeSem().name + ".", Font.PLAIN, 12, UI.MU), 2);
        f.add("Course code (e.g. CSC304)", code); f.add("Course name", name); f.add("Credit hours", cr); f.add("Teacher", tc); f.plain(err, 10);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT); f.plain(btns, 6);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            String c = code.getText().trim().toUpperCase(), n = name.getText().trim();
            if (c.isEmpty() || n.isEmpty()) { err.setText("Course code and name are required."); return; }
            for (Course x : db.courses.values()) {
                if (x.code.equalsIgnoreCase(c)) { err.setText("That course code is already taken."); return; }
                if (x.name.equalsIgnoreCase(n)) { err.setText("That course name is already taken."); return; }
            }
            Course co = db.put(db.courses, new Course(db.newId(), c, n, Integer.parseInt((String) cr.getSelectedItem()), ((Item) tc.getSelectedItem()).id));
            db.put(db.offerings, new Offering(db.newId(), co.id, co.teacher, Svc.activeSem().id, "A", 40, "Open"));
            db.log(me.emp + " added course " + c); Main.save(); d.dispose(); shell.show("crs");
        });
        UI.show(d, f, 380, shell);
    }

    void enrolDialog(Offering o) {
        DB db = Main.db;
        Set<Integer> in = new HashSet<>(); for (Enrollment e : db.enrOf(o.id)) in.add(e.student);
        List<Item> free = new ArrayList<>();
        for (Student s : db.students.values()) if (!in.contains(s.id)) free.add(new Item(s.id, s.name + " (" + s.roll + ")"));
        if (free.isEmpty()) { UI.info(shell, "All students are already enrolled in this offering."); return; }
        JDialog d = UI.dialog(shell, "Enrol student");
        JComboBox<Item> cb = UI.combo(free.toArray(new Item[0]));
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn ok = new Btn("Enrol", Btn.Kind.PRIMARY), cancel = new Btn("Cancel", Btn.Kind.GHOST);
        Form f = new Form();
        f.plain(UI.label("Enrol student", Font.BOLD, 18, UI.TX), 0);
        f.plain(UI.label(db.offShort(o), Font.PLAIN, 12, UI.MU), 2);
        f.add("Student", cb); f.plain(err, 10);
        JPanel btns = UI.bar(cancel, ok); ((FlowLayout) btns.getLayout()).setAlignment(FlowLayout.RIGHT); f.plain(btns, 6);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            Student s = db.students.get(((Item) cb.getSelectedItem()).id);
            String er = Svc.enroll(s, o);
            if (er != null) { err.setText(er); return; }
            db.log(me.emp + " enrolled " + s.roll + " in " + db.courses.get(o.course).code); Main.save(); d.dispose(); shell.show("crs");
        });
        UI.show(d, f, 380, shell);
    }

    JComponent tt() {
        DB db = Main.db; Page p = new Page();
        p.title("Weekly timetable"); p.sub("Pick a teacher, department or class to see its week.");
        List<String> labels = new ArrayList<>(); List<java.util.function.Predicate<Slot>> rules = new ArrayList<>();
        labels.add("My timetable · " + me.name); rules.add(sl -> db.offerings.get(sl.offering).teacher == me.id);
        for (Teacher t : db.teachers.values()) if (t.id != me.id) {
            labels.add("Teacher · " + t.name + " (" + db.departments.get(t.dept).code + ")"); int tid = t.id;
            rules.add(sl -> db.offerings.get(sl.offering).teacher == tid);
        }
        for (Dept dp : db.departments.values()) {
            labels.add("Department · " + dp.name); int did = dp.id;
            rules.add(sl -> db.courses.get(db.offerings.get(sl.offering).course).dept == did);
            for (int sem : new int[]{3, 5}) for (String sc : new String[]{"A", "B"}) {
                boolean exists = false;
                for (Offering o : db.offerings.values()) { Course c = db.courses.get(o.course); if (c.dept == did && c.level == sem && o.sec.equals(sc)) exists = true; }
                if (!exists) continue;
                labels.add("Class · " + dp.code + " · Semester " + sem + " · Section " + sc); int fs = sem; String fsc = sc;
                rules.add(sl -> { Offering o = db.offerings.get(sl.offering); Course c = db.courses.get(o.course); return c.dept == did && c.level == fs && o.sec.equals(fsc); });
            }
        }
        labels.add("All classes"); rules.add(sl -> true);
        JComboBox<String> pick = UI.combo(labels.toArray(new String[0]));
        pick.setSelectedIndex(Math.max(0, Math.min(ttPick, labels.size() - 1)));
        JLabel info = UI.label(" ", Font.PLAIN, 12, UI.MU);
        JPanel holder = new JPanel(new BorderLayout()); holder.setOpaque(false);
        Runnable draw = () -> {
            ttPick = pick.getSelectedIndex();
            List<Slot> sl = new ArrayList<>(); Set<String> days = new TreeSet<>();
            for (Slot x : db.slots.values()) if (rules.get(ttPick).test(x)) { sl.add(x); days.add(x.day); }
            info.setText(sl.size() + " sessions a week on " + days.size() + " day" + (days.size() == 1 ? "" : "s") + "  ·  " + String.format("%.1f", sl.size() * 1.5) + " contact hours");
            holder.removeAll(); holder.add(UI.timetable(sl)); holder.revalidate(); holder.repaint();
        };
        pick.addActionListener(e -> draw.run());
        p.put(UI.bar(pick, info), 12);
        draw.run();
        p.put(holder, 16);
        p.h3("Rooms");
        DefaultTableModel m = UI.model("Room", "Building", "Capacity", "Type");
        for (Room r : db.rooms.values()) m.addRow(new Object[]{r.no, r.bld, r.cap, r.type});
        p.put(UI.tableCard(UI.table(m, 2), false));
        return p;
    }

    JComboBox<Item> offCombo(String viewKey) {
        DB db = Main.db;
        Item[] it = new Item[db.offerings.size()]; int i = 0, pick = 0;
        for (Offering o : db.offerings.values()) { if (o.id == off) pick = i; it[i++] = new Item(o.id, db.offName(o)); }
        JComboBox<Item> cb = UI.combo(it); if (it.length > 0) cb.setSelectedIndex(pick);
        cb.addActionListener(e -> { off = ((Item) cb.getSelectedItem()).id; shell.show(viewKey); });
        return cb;
    }

    JComponent att() {
        DB db = Main.db; Page p = new Page();
        p.title("Attendance"); p.sub("Click a cell to cycle Present → Absent → blank. Every change is saved immediately.");
        JTextField nd = UI.field(9); nd.setText(LocalDate.now().toString());
        Btn add = new Btn("+ Add class date", Btn.Kind.PRIMARY), undo = new Btn("Undo last change (" + undoAtt.size() + ")", Btn.Kind.GHOST);
        undo.setEnabled(!undoAtt.isEmpty());
        p.put(UI.bar(offCombo("att"), UI.label("Date", Font.PLAIN, 12, UI.MU), nd, add, undo), 12);

        List<Enrollment> es = db.enrOf(off);
        TreeSet<String> ds = new TreeSet<>();
        for (Enrollment e : es) if (db.att.get(e.id) != null) ds.addAll(db.att.get(e.id).keySet());
        List<String> dl = new ArrayList<>(ds);
        String[] cols = new String[dl.size() + 2]; cols[0] = "Student";
        for (int i = 0; i < dl.size(); i++) cols[i + 1] = LocalDate.parse(dl.get(i)).format(UI.SHORT);
        cols[cols.length - 1] = "%";
        DefaultTableModel m = UI.model(cols);
        for (Enrollment e : es) {
            Object[] row = new Object[cols.length]; row[0] = db.students.get(e.student).name;
            TreeMap<String, Character> a = db.att.get(e.id);
            for (int i = 0; i < dl.size(); i++) { Character c = a == null ? null : a.get(dl.get(i)); row[i + 1] = c == null ? "–" : String.valueOf(c); }
            row[cols.length - 1] = UI.p0(db.attPct(e.id)); m.addRow(row);
        }
        int[] center = new int[cols.length - 1]; for (int i = 0; i < center.length; i++) center[i] = i + 1;
        Tbl t = UI.table(m, center);
        t.autoFit = false;
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        t.getColumnModel().getColumn(0).setPreferredWidth(190);
        for (int i = 1; i <= dl.size(); i++) { t.getColumnModel().getColumn(i).setPreferredWidth(68); t.getColumnModel().getColumn(i).setCellRenderer(new ChipR()); }
        t.getColumnModel().getColumn(cols.length - 1).setPreferredWidth(60);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        t.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent ev) {
                int r = t.rowAtPoint(ev.getPoint()), c = t.columnAtPoint(ev.getPoint());
                if (r < 0 || c < 1 || c > dl.size()) return;
                Enrollment e = es.get(r); String date = dl.get(c - 1);
                TreeMap<String, Character> a = db.att.computeIfAbsent(e.id, k -> new TreeMap<>());
                Character old = a.get(date), nw = old == null ? Character.valueOf('P') : old == 'P' ? Character.valueOf('A') : null;
                if (nw == null) a.remove(date); else a.put(date, nw);
                undoAtt.push(() -> { TreeMap<String, Character> x = db.att.computeIfAbsent(e.id, k -> new TreeMap<>()); if (old == null) x.remove(date); else x.put(date, old); });
                Main.save();
                m.setValueAt(nw == null ? "–" : String.valueOf(nw), r, c);
                m.setValueAt(UI.p0(db.attPct(e.id)), r, cols.length - 1);
                undo.setText("Undo last change (" + undoAtt.size() + ")"); undo.setEnabled(true);
            }
        });
        add.addActionListener(ev -> {
            LocalDate d;
            try { d = LocalDate.parse(nd.getText().trim()); } catch (Exception ex) { UI.warn(shell, "Enter the date as yyyy-MM-dd, for example 2026-12-10."); return; }
            if (es.isEmpty()) { UI.warn(shell, "No students are enrolled in this offering."); return; }
            String date = d.toString(); List<Integer> added = new ArrayList<>();
            for (Enrollment e : es) { TreeMap<String, Character> a = db.att.computeIfAbsent(e.id, k -> new TreeMap<>()); if (!a.containsKey(date)) { a.put(date, 'P'); added.add(e.id); } }
            if (added.isEmpty()) { UI.info(shell, "That class date already exists."); return; }
            undoAtt.push(() -> { for (int id : added) { TreeMap<String, Character> x = db.att.get(id); if (x != null) x.remove(date); } });
            db.log(me.emp + " added class date " + date + " for " + db.courses.get(db.offerings.get(off).course).code);
            Main.save(); shell.show("att");
        });
        undo.addActionListener(ev -> { if (!undoAtt.isEmpty()) { undoAtt.pop().run(); Main.save(); shell.show("att"); } });
        p.put(UI.tableCard(t, true));
        return p;
    }

    JComponent ntc() {
        DB db = Main.db; Page p = new Page();
        p.title("Notices & headlines"); p.sub("Send a headline or notification to a department, batch and section. Students see it at once.");
        Card c = new Card(new BorderLayout()); c.setBorder(new EmptyBorder(18, 20, 18, 20));
        Form f = new Form();
        f.plain(UI.label("New message", Font.BOLD, 15, UI.TX), 0);
        JComboBox<String> kind = UI.combo(Comms.KINDS);
        JTextField title = UI.field(30); JTextArea body = Comms.area(4);
        f.add("Type", kind); f.add("Title", title); f.add("Message", Comms.boxed(body));
        JComboBox<Item> dept = UI.combo(Comms.deptItems()), batch = UI.combo(Comms.batchItems()); JComboBox<String> sec = UI.combo(Comms.secItems());
        JLabel reach = UI.label(" ", Font.BOLD, 12, UI.OK);
        f.plain(UI.label("Send to", Font.BOLD, 13, UI.TX), 14);
        f.plain(Comms.audience(dept, batch, sec, reach), 4);
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn send = new Btn("Send message", Btn.Kind.PRIMARY);
        JPanel row = new JPanel(new BorderLayout(12, 0)); row.setOpaque(false);
        JPanel l = new JPanel(); l.setOpaque(false); l.setLayout(new BoxLayout(l, BoxLayout.Y_AXIS)); l.add(reach); l.add(err);
        row.add(l, BorderLayout.CENTER); row.add(send, BorderLayout.EAST);
        f.plain(row, 8);
        send.addActionListener(e -> {
            String ti = title.getText().trim(), bo = body.getText().trim();
            int did = ((Item) dept.getSelectedItem()).id, bt = ((Item) batch.getSelectedItem()).id; String sc = Comms.secOf(sec);
            if (ti.length() < 3) { err.setText("Please enter a title (at least 3 characters)."); return; }
            if (bo.length() < 5) { err.setText("Please write the message."); return; }
            int n = Svc.reach(did, bt, sc);
            if (n == 0) { err.setText("No student matches this department, batch and section."); return; }
            Notice nt = new Notice(); nt.id = db.newId(); nt.kind = (String) kind.getSelectedItem(); nt.title = ti; nt.body = bo;
            nt.stamp = Svc.stamp(); nt.author = me.id; nt.dept = did; nt.batch = bt; nt.sec = sc;
            db.put(db.notices, nt); db.log(me.name + " sent a " + nt.kind.toLowerCase() + " to " + Svc.audience(did, bt, sc));
            Main.save(); shell.show("ntc"); Toast.show(shell, "Sent to " + n + " student" + (n == 1 ? "" : "s"));
        });
        c.add(f); p.put(c, 16);

        p.h3("Sent messages");
        DefaultTableModel m = UI.model("Sent", "Type", "Title", "Audience", "Reach", "From");
        List<Notice> ns = new ArrayList<>(db.notices.values());
        ns.sort((a, b) -> { int x = b.stamp.compareTo(a.stamp); return x != 0 ? x : b.id - a.id; });
        for (Notice n : ns) { Teacher a = db.teachers.get(n.author);
            m.addRow(new Object[]{Svc.when(n.stamp), n.kind, n.title, Svc.audience(n.dept, n.batch, n.sec), Svc.reach(n.dept, n.batch, n.sec), a == null ? "—" : a.name}); }
        JTable t = UI.table(m, 1, 4);
        Btn del = new Btn("Delete selected", Btn.Kind.DANGER);
        del.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0) { UI.warn(shell, "Select a message in the table first."); return; }
            Notice n = ns.get(r);
            if (n.author != me.id) { UI.warn(shell, "You can only delete messages that you sent."); return; }
            if (UI.confirm(shell, "Delete \"" + n.title + "\"? Students will no longer see it.", "Delete")) {
                db.notices.remove(n.id); Main.save(); shell.show("ntc"); Toast.show(shell, "Message deleted");
            }
        });
        p.put(UI.bar(del), 8);
        p.put(UI.tableCard(t, false));
        return p;
    }

    JComponent mat() {
        DB db = Main.db; Page p = new Page();
        p.title("Study material"); p.sub("Share slides, notes, assignments or links with the students of a course.");
        List<Offering> mine = new ArrayList<>();
        for (Offering o : db.offerings.values()) if (o.teacher == me.id) mine.add(o);
        if (mine.isEmpty()) mine.addAll(db.offerings.values());
        Item[] its = new Item[mine.size()];
        for (int i = 0; i < its.length; i++) its[i] = new Item(mine.get(i).id, db.offShort(mine.get(i)));
        Card c = new Card(new BorderLayout()); c.setBorder(new EmptyBorder(18, 20, 18, 20));
        Form f = new Form();
        f.plain(UI.label("Upload material", Font.BOLD, 15, UI.TX), 0);
        JComboBox<Item> off = UI.combo(its);
        JComboBox<String> type = UI.combo(new String[]{"Slides", "Notes", "Assignment", "Reading", "Video", "Link", "Other"});
        JTextField title = UI.field(30), link = UI.field(30); JTextArea desc = Comms.area(3);
        File[] chosen = new File[1];
        JLabel fileLbl = UI.label("No file attached", Font.PLAIN, 12, UI.MU);
        Btn attach = new Btn("Attach file…", Btn.Kind.GHOST);
        attach.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(shell) != JFileChooser.APPROVE_OPTION) return;
            File x = fc.getSelectedFile();
            if (x.length() > 25L * 1024 * 1024) { UI.warn(shell, "Please choose a file smaller than 25 MB."); return; }
            chosen[0] = x; fileLbl.setText(x.getName());
        });
        JPanel fr = new JPanel(new BorderLayout(10, 0)); fr.setOpaque(false); fr.add(attach, BorderLayout.WEST); fr.add(fileLbl, BorderLayout.CENTER);
        f.add("Course (section)", off); f.add("Title", title); f.add("Description", Comms.boxed(desc)); f.add("Type", type);
        f.add("Web link (optional, https://…)", link); f.add("Or attach a file", fr);
        JComboBox<Item> dept = UI.combo(Comms.deptItems()), batch = UI.combo(Comms.batchItems()); JComboBox<String> sec = UI.combo(Comms.secItems());
        JLabel reach = UI.label(" ", Font.BOLD, 12, UI.OK);
        Runnable preset = () -> {          // the class of the chosen course is the default audience
            Offering o = db.offerings.get(((Item) off.getSelectedItem()).id); Course co = db.courses.get(o.course);
            Comms.pickItem(dept, co.dept); Comms.pickItem(batch, Main.YEAR - (co.level - 1) / 2); Comms.pickSec(sec, o.sec);
        };
        f.plain(UI.label("Visible to", Font.BOLD, 13, UI.TX), 14);
        f.plain(Comms.audience(dept, batch, sec, reach), 4);
        off.addActionListener(e -> preset.run()); preset.run();
        JLabel err = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn up = new Btn("Share with students", Btn.Kind.PRIMARY);
        JPanel row = new JPanel(new BorderLayout(12, 0)); row.setOpaque(false);
        JPanel l = new JPanel(); l.setOpaque(false); l.setLayout(new BoxLayout(l, BoxLayout.Y_AXIS)); l.add(reach); l.add(err);
        row.add(l, BorderLayout.CENTER); row.add(up, BorderLayout.EAST); f.plain(row, 8);
        up.addActionListener(e -> {
            String ti = title.getText().trim(), lk = link.getText().trim();
            int did = ((Item) dept.getSelectedItem()).id, bt = ((Item) batch.getSelectedItem()).id; String sc = Comms.secOf(sec);
            if (ti.length() < 3) { err.setText("Please enter a title (at least 3 characters)."); return; }
            if (lk.isEmpty() && chosen[0] == null) { err.setText("Add a web link or attach a file."); return; }
            if (!lk.isEmpty() && !lk.matches("(?i)^https?://\\S+\\.\\S+$")) { err.setText("The link must start with http:// or https://"); return; }
            int n = Svc.reach(did, bt, sc);
            if (n == 0) { err.setText("No student matches this department, batch and section."); return; }
            Material mt = new Material(); mt.id = db.newId(); mt.title = ti; mt.desc = desc.getText().trim(); mt.type = (String) type.getSelectedItem();
            mt.stamp = Svc.stamp(); mt.offering = ((Item) off.getSelectedItem()).id; mt.author = me.id; mt.dept = did; mt.batch = bt; mt.sec = sc;
            try { if (!lk.isEmpty()) mt.link = lk; else mt.file = Comms.store(chosen[0], mt.id); }
            catch (IOException ex) { err.setText("Could not store the file: " + ex.getMessage()); return; }
            db.put(db.materials, mt); db.log(me.name + " shared \"" + ti + "\" with " + Svc.audience(did, bt, sc));
            Main.save(); shell.show("mat"); Toast.show(shell, "Shared with " + n + " student" + (n == 1 ? "" : "s"));
        });
        c.add(f); p.put(c, 16);

        p.h3("Shared material");
        DefaultTableModel m = UI.model("Shared", "Title", "Course", "Type", "Audience", "Reach", "Content");
        List<Material> ms = new ArrayList<>(db.materials.values());
        ms.sort((a, b) -> { int x = b.stamp.compareTo(a.stamp); return x != 0 ? x : b.id - a.id; });
        for (Material x : ms) { Offering o = db.offerings.get(x.offering);
            m.addRow(new Object[]{Svc.when(x.stamp), x.title, o == null ? "—" : db.offShort(o), x.type, Svc.audience(x.dept, x.batch, x.sec), Svc.reach(x.dept, x.batch, x.sec),
                    x.link.isEmpty() ? x.file.substring(x.file.indexOf('_') + 1) : "Link"}); }
        JTable t = UI.table(m, 3, 5);
        Btn open = new Btn("Open", Btn.Kind.GHOST), del = new Btn("Delete selected", Btn.Kind.DANGER);
        open.addActionListener(e -> { int r = t.getSelectedRow(); if (r < 0) UI.warn(shell, "Select an item in the table first."); else Comms.open(shell, ms.get(r)); });
        del.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0) { UI.warn(shell, "Select an item in the table first."); return; }
            Material x = ms.get(r);
            if (x.author != me.id) { UI.warn(shell, "You can only delete material that you shared."); return; }
            if (UI.confirm(shell, "Remove \"" + x.title + "\" for all students?", "Delete")) {
                db.materials.remove(x.id); if (!x.file.isEmpty()) new File(Comms.DIR, x.file).delete();
                Main.save(); shell.show("mat"); Toast.show(shell, "Material removed");
            }
        });
        p.put(UI.bar(open, del), 8);
        p.put(UI.tableCard(t, false));
        return p;
    }

    JComponent prof() {
        DB db = Main.db; Page p = new Page();
        p.title("My profile"); p.sub("Your account details and password.");
        JPanel two = new JPanel(new GridLayout(1, 2, 14, 0)); two.setOpaque(false);
        Card a = new Card(new BorderLayout()); a.setBorder(new EmptyBorder(18, 20, 20, 20));
        Form f = new Form();
        f.plain(UI.label("Account information", Font.BOLD, 15, UI.TX), 0);
        f.add("Full name", StudentUI.ro(me.name)); f.add("Employee ID", StudentUI.ro(me.emp));
        f.add("Email", StudentUI.ro(me.email)); f.add("Department", StudentUI.ro(db.departments.get(me.dept).name));
        a.add(f, BorderLayout.NORTH);

        Card b = new Card(new BorderLayout()); b.setBorder(new EmptyBorder(18, 20, 20, 20));
        Form g = new Form();
        g.plain(UI.label("Change password", Font.BOLD, 15, UI.TX), 0);
        JPasswordField cur = UI.pass(18), n1 = UI.pass(18), n2 = UI.pass(18);
        g.add("Current password", cur); g.add("New password (min. 6 characters)", n1); g.add("Confirm new password", n2);
        JLabel pm = UI.label(" ", Font.PLAIN, 12, UI.BAD);
        Btn pb = new Btn("Update password", Btn.Kind.PRIMARY);
        g.plain(pm, 10); g.plain(pb, 4);
        pb.addActionListener(e -> {
            Account ac = db.accounts.get(me.emp.toUpperCase()); pm.setForeground(UI.BAD);
            String np = new String(n1.getPassword());
            if (!Auth.check(ac, new String(cur.getPassword()))) { pm.setText("Current password is incorrect."); return; }
            String er = Svc.checkPassword(np, new String(n2.getPassword()));
            if (er != null) { pm.setText(er); return; }
            Auth.setPassword(ac, np); db.log(me.emp + " changed password"); Main.save();
            cur.setText(""); n1.setText(""); n2.setText(""); pm.setForeground(UI.OK); pm.setText("Password updated.");
        });
        b.add(g, BorderLayout.NORTH);
        two.add(a); two.add(b);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(two, BorderLayout.NORTH);
        p.put(top);
        return p;
    }

    class ResModel extends javax.swing.table.AbstractTableModel {
        final List<Enrollment> es; final List<Assessment> as = new ArrayList<>(); final DB db = Main.db;
        Runnable onEdit = () -> { };   // lets the page refresh its Undo button after a mark changes
        ResModel(int offering) {
            es = db.enrOf(offering);
            for (Assessment a : db.assessments.values()) if (a.offering == offering) as.add(a);
        }
        public int getRowCount() { return es.size(); }
        public int getColumnCount() { return as.size() + 4; }
        public Class<?> getColumnClass(int c) { return String.class; }
        public String getColumnName(int c) {
            if (c == 0) return "Student"; if (c <= as.size()) return as.get(c - 1).type + " /" + as.get(c - 1).total;
            return new String[]{"Total", "%", "Grade"}[c - as.size() - 1];
        }
        public boolean isCellEditable(int r, int c) { return c >= 1 && c <= as.size(); }
        public Object getValueAt(int r, int c) {
            Enrollment e = es.get(r);
            if (c == 0) return db.students.get(e.student).name;
            if (c <= as.size()) { Map<Integer, Double> m = db.marks.get(e.id); Double v = m == null ? null : m.get(as.get(c - 1).id); return v == null ? "" : UI.num(v); }
            double[] sc = db.score(e.id);
            int k = c - as.size() - 1;
            if (k == 0) return UI.num(sc[0]) + "/" + UI.num(sc[1]);
            if (k == 1) return Double.isNaN(sc[2]) ? "—" : String.format("%.1f", sc[2]);
            return Double.isNaN(sc[2]) ? "—" : Grades.grade(sc[2]);
        }
        public void setValueAt(Object v, int r, int c) {
            if (c < 1 || c > as.size()) return;
            Enrollment e = es.get(r); Assessment a = as.get(c - 1); String s = String.valueOf(v).trim();
            Map<Integer, Double> m = db.marks.computeIfAbsent(e.id, k -> new HashMap<>());
            Double old = m.get(a.id), nv = null;
            if (!s.isEmpty()) {
                try {
                    double x = Double.parseDouble(s);
                    if (Double.isNaN(x) || Double.isInfinite(x)) throw new NumberFormatException();
                    nv = Math.min(a.total, Math.max(0, Math.round(x * 2) / 2.0));
                } catch (NumberFormatException ex) { Toolkit.getDefaultToolkit().beep(); return; }
            }
            if (Objects.equals(old, nv)) { fireTableRowsUpdated(r, r); return; }
            if (nv == null) m.remove(a.id); else m.put(a.id, nv);
            undoRes.push(() -> { Map<Integer, Double> x = db.marks.computeIfAbsent(e.id, k -> new HashMap<>()); if (old == null) x.remove(a.id); else x.put(a.id, old); });
            Main.save(); fireTableRowsUpdated(r, r); onEdit.run();
        }
    }

    JComponent res() {
        DB db = Main.db; Page p = new Page();
        p.title("Results"); p.sub("Click a mark to edit it, then press Enter. Marks are limited to each assessment's total and saved immediately.");
        Btn undo = new Btn("Undo last change (" + undoRes.size() + ")", Btn.Kind.GHOST); undo.setEnabled(!undoRes.isEmpty());
        p.put(UI.bar(offCombo("res"), undo), 12);
        ResModel rm = new ResModel(off);
        rm.onEdit = () -> { undo.setText("Undo last change (" + undoRes.size() + ")"); undo.setEnabled(!undoRes.isEmpty()); };
        JTable t = UI.table(rm);
        int n = rm.as.size();
        int[] center = new int[n + 3]; for (int i = 0; i < center.length; i++) center[i] = i + 1;
        for (int c : center) t.getColumnModel().getColumn(c).setCellRenderer(new CellR(SwingConstants.CENTER));
        t.getTableHeader().setDefaultRenderer(new HeadR(new HashSet<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8))));
        t.getColumnModel().getColumn(n + 3).setCellRenderer(new PillR());
        JTextField ed = UI.field(4); ed.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultCellEditor dce = new DefaultCellEditor(ed); dce.setClickCountToStart(1);
        t.setDefaultEditor(String.class, dce);
        t.setSurrendersFocusOnKeystroke(true);
        undo.addActionListener(ev -> { if (!undoRes.isEmpty()) { undoRes.pop().run(); Main.save(); shell.show("res"); } });
        p.put(UI.tableCard(t, false), 16);

        p.h3("Assessments");
        DefaultTableModel am = UI.model("Title", "Type", "Marks", "Date");
        for (Assessment a : rm.as) am.addRow(new Object[]{a.title, a.type, a.total, LocalDate.parse(a.date).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))});
        p.put(UI.tableCard(UI.table(am, 2), false));
        return p;
    }
}

class App extends JFrame {
    final CardLayout cl = new CardLayout(); final JPanel root = new JPanel(cl);
    LoginPanel login; Shell shell; Account user; Supplier<Shell> maker;

    App() {
        super("ARMS – Academic Record Management System");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() { public void windowClosing(WindowEvent e) { Main.save(); System.exit(0); } });
        setSize(1240, 780); setMinimumSize(new Dimension(980, 640)); setLocationRelativeTo(null);
        login = new LoginPanel(this); root.add(login, "login");
        setContentPane(root);
        showLogin();
    }

    void showLogin() {
        if (shell != null) { root.remove(shell); shell = null; }
        user = null; maker = null; login.reset(); cl.show(root, "login");
        getRootPane().setDefaultButton(login.signBtn);
        SwingUtilities.invokeLater(() -> login.user.requestFocusInWindow());
    }

    void enter(Account a, int priorFailures) {
        DB db = Main.db; user = a;
        if (shell != null) root.remove(shell);
        if ("Student".equals(a.role)) { StudentUI su = new StudentUI(this, db.students.get(a.refId)); maker = su::build; }
        else { TeacherUI tu = new TeacherUI(this, db.teachers.get(a.refId)); maker = tu::build; }
        shell = maker.get();
        root.add(shell, "app"); cl.show(root, "app"); getRootPane().setDefaultButton(null);
        if (priorFailures > 0)
            SwingUtilities.invokeLater(() -> UI.warn(this, "Alert!\nThere were " + priorFailures + " failed sign-in attempt" + (priorFailures == 1 ? "" : "s")
                    + " on your account since your last login.\nIf that was not you, please change your password now."));
    }

    void chooseTheme(Component owner) {
        Theme t = ThemeDialog.open(owner);
        if (t == null || t == Theme.current) return;
        t.apply(); Theme.save();
        root.setBackground(UI.BG);
        String key = shell != null ? shell.cur : null;
        root.remove(login); login = new LoginPanel(this); root.add(login, "login");
        if (shell != null && maker != null) {
            root.remove(shell); shell = maker.get();
            if (key != null && shell.items.containsKey(key)) shell.show(key);
            root.add(shell, "app"); cl.show(root, "app");
        } else showLogin();
        root.revalidate(); root.repaint();
    }

    void logout() { if (user != null) Main.db.log(user.role + " logged out: " + user.username); Main.save(); showLogin(); }
}

public class Main {
    static final String SESSION = "2026-2027";
    static final int YEAR = 2026;   // year of the active (Fall) semester
    static final File FILE = new File("arms_data.dat");
    static DB db;

    static synchronized void save() {
        try (ObjectOutputStream o = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(FILE)))) { o.writeObject(db); }
        catch (IOException e) { System.err.println("Could not save data: " + e.getMessage()); }
    }

    static DB load() {
        if (FILE.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(FILE)))) { return (DB) in.readObject(); }
            catch (Exception e) { System.err.println("Saved data could not be read (" + e + "); starting with sample data."); }
        }
        DB d = Seeder.seed(); db = d; save(); return d;
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        db = load();
        SwingUtilities.invokeLater(() -> { UI.install(); Theme.load(); new App().setVisible(true); });
    }
}
