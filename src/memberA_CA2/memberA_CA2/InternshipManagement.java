/*
 * InternshipManagement.java
 * Class: DIT/2A/02
 * Student ID: P2535045
 * Student Name: Bhone Theinkha Naing
 *
 * Holds the in-memory arrays of Company and Student objects and provides
 * all the searching / calculating the Enquiry GUI needs.
 *
 * This class does NOT read or write files itself -- it delegates that to
 * FileHandler, so file handling lives in exactly one place.
 */
package memberA_CA2;

public class InternshipManagement {

    private static final int MAX = 100;

    private Company[] companies;
    private Student[] students;
    private int companyCount;
    private int studentCount;

    private FileHandler fileHandler;
    private String startupMessage;   // shown once by the GUI if not empty

    public InternshipManagement() {
        this(FileHandler.DEFAULT_FILE);
    }

    public InternshipManagement(String fileName) {
        companies = new Company[MAX];
        students = new Student[MAX];
        companyCount = 0;
        studentCount = 0;
        startupMessage = "";

        fileHandler = new FileHandler(fileName);
        loadData();
    }

    // ==================================================================
    // Startup: read from file, or seed sample data if the file is missing
    // ==================================================================
    private void loadData() {
        boolean ok = fileHandler.load();

        if (ok && fileHandler.getStudentCount() > 0) {
            companies = fileHandler.getCompanies();
            companyCount = fileHandler.getCompanyCount();
            students = fileHandler.getStudents();
            studentCount = fileHandler.getStudentCount();

            if (fileHandler.hasWarnings()) {
                startupMessage = "Data loaded with some problems:\n\n"
                               + fileHandler.getLoadWarnings();
            }
        } else {
            // File missing or empty (e.g. Member B's Admin system has not
            // been run yet) -- start from sample data and create the file
            // so both subsystems have something to share.
            seedData();
            fileHandler.save(companies, companyCount, students, studentCount);
            startupMessage = "No usable data file was found, so sample data "
                           + "has been created in " + fileHandler.getFileName() + ".";
        }
    }

    /** Sample data, used only when the shared file is not available. */
    private void seedData() {
        companyCount = 0;
        studentCount = 0;

        Company c1 = new Company("TechNova", "Mr Lim", 1200.0);
        Company c2 = new Company("DataForge", "Ms Tan", 1000.0);
        Company c3 = new Company("CloudPeak", "Mr Raj", 1500.0);
        companies[companyCount++] = c1;
        companies[companyCount++] = c2;
        companies[companyCount++] = c3;

        Student s1 = new Student("DIT/FT/2A/01", "S001", "John Tan",
                                 c1, "Backend Developer", 1200.0);
        s1.addPerformanceRating(new PerformanceRating(4, 75));
        s1.addPerformanceRating(new PerformanceRating(2, 89));
        s1.addPerformanceRating(new PerformanceRating(6, 82));

        Student s2 = new Student("DIT/FT/2A/02", "S002", "Sarah Lim",
                                 c2, "Security Analyst", 1000.0);
        s2.addPerformanceRating(new PerformanceRating(4, 63));
        s2.addPerformanceRating(new PerformanceRating(6, 72));

        Student s3 = new Student("DAAA/FT/2B/03", "S003", "Alex Ong",
                                 c1, "Data Analyst", 1250.0);
        s3.addPerformanceRating(new PerformanceRating(5, 55));
        s3.addPerformanceRating(new PerformanceRating(5, 68));

        students[studentCount++] = s1;
        students[studentCount++] = s2;
        students[studentCount++] = s3;
    }

    /** Re-reads the file. Useful after Member B's Admin system has run. */
    public void reload() {
        loadData();
    }

    // ==================================================================
    // Accessors used by the GUI for Previous / Next student navigation
    // ==================================================================

    public int getStudentCount() {
        return studentCount;
    }

    public Student getStudent(int index) {
        if (index < 0 || index >= studentCount) {
            return null;
        }
        return students[index];
    }

    public int getCompanyCount() {
        return companyCount;
    }

    public Company getCompany(int index) {
        if (index < 0 || index >= companyCount) {
            return null;
        }
        return companies[index];
    }

    public String getStartupMessage() {
        return startupMessage;
    }

    // ==================================================================
    // FUNCTION 2 : Search by student name
    // ==================================================================

    /** Exact (case-insensitive) name match, or null if there is none. */
    public Student findStudentByName(String name) {
        return getStudent(indexOfStudentByName(name));
    }

    /**
     * Returns the ARRAY POSITION of the matching student, or -1.
     * The GUI needs the position, not just the object, so that Previous /
     * Next continue from wherever the search landed.
     */
    public int indexOfStudentByName(String name) {
        if (name == null) {
            return -1;
        }
        String target = name.trim();
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getStudentName().equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }

    /** Partial-match search, so "john" finds "John Tan". A bonus feature. */
    public int indexOfStudentByPartialName(String name) {
        if (name == null) {
            return -1;
        }
        String target = name.trim().toLowerCase();
        if (target.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getStudentName().toLowerCase().contains(target)) {
                return i;
            }
        }
        return -1;
    }

    // ==================================================================
    // FUNCTION 3 : Search by company name
    // ==================================================================

    public Company findCompanyByName(String name) {
        if (name == null) {
            return null;
        }
        String target = name.trim();
        for (int i = 0; i < companyCount; i++) {
            if (companies[i].getCompanyName().equalsIgnoreCase(target)) {
                return companies[i];
            }
        }
        return null;
    }

    /** How many students are placed at the given company. */
    public int countStudentsAtCompany(Company c) {
        if (c == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < studentCount; i++) {
            if (sameCompany(students[i], c)) {
                count++;
            }
        }
        return count;
    }

    /** Average overall score of every student at the company, 2 dp. */
    public double averageScoreAtCompany(Company c) {
        if (c == null) {
            return 0.0;
        }
        double sum = 0.0;
        int count = 0;
        for (int i = 0; i < studentCount; i++) {
            if (sameCompany(students[i], c)) {
                sum += students[i].calculateOverallScore();
                count++;
            }
        }
        if (count == 0) {
            return 0.0;
        }
        return Math.round((sum / count) * 100.0) / 100.0;
    }

    /**
     * Array position of the FIRST student placed at the company, or -1.
     * Function 3 requires this student to be loaded into the student panel.
     */
    public int indexOfFirstStudentAtCompany(Company c) {
        if (c == null) {
            return -1;
        }
        for (int i = 0; i < studentCount; i++) {
            if (sameCompany(students[i], c)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Compares by NAME rather than by object reference. Reference comparison
     * would break the moment a student were rebuilt from a different load,
     * so this is the safer test.
     */
    private boolean sameCompany(Student s, Company c) {
        if (s == null || s.getCompany() == null || c == null) {
            return false;
        }
        return s.getCompany().getCompanyName()
                .equalsIgnoreCase(c.getCompanyName());
    }

    // ==================================================================
    // BONUS : tabulated view of every internship
    // ==================================================================

    public String buildAllInternships() {
        if (studentCount == 0) {
            return "No internship records available.";
        }

        String div = "+----------+------------------+----------------+------------------+"
                   + "----------------------+------------+-------+\n";
        String fmt = "| %-8s | %-16s | %-14s | %-16s | %-20s | %-10s | %5.2f |\n";

        StringBuilder sb = new StringBuilder();
        sb.append(div);
        sb.append(String.format("| %-8s | %-16s | %-14s | %-16s | %-20s | %-10s | %5s |\n",
                "ID", "Name", "Course", "Company", "Role", "Allowance", "Score"));
        sb.append(div);

        for (int i = 0; i < studentCount; i++) {
            Student s = students[i];
            sb.append(String.format(fmt,
                    trunc(s.getStudentId(), 8),
                    trunc(s.getStudentName(), 16),
                    trunc(s.getCourse(), 14),
                    trunc(s.getCompanyName(), 16),
                    trunc(s.getInternshipRole(), 20),
                    String.format("$%.2f", s.getAllowance()),
                    s.calculateOverallScore()));
        }
        sb.append(div);
        sb.append(String.format("  Total: %d student(s)%n", studentCount));

        return sb.toString();
    }

    /** Cuts a string down to fit a table column, adding ".." if shortened. */
    private String trunc(String s, int maxLen) {
        if (s == null) {
            return "";
        }
        return (s.length() <= maxLen) ? s : s.substring(0, maxLen - 2) + "..";
    }
}