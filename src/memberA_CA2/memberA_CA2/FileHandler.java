/*
 * FileHandler.java
 * Class: DIT/2A/02
 * Student ID: P2535045
 * Student Name: Bhone Theinkha Naing
 *
 * Dedicated class for ALL file input/output, as required by the assignment.
 * No other class in this project touches the file system.
 *
 * File format (internships.txt) -- as used by Member B's Admin system:
 *
 *   <number of companies>
 *   CompanyName;ContactPerson;MonthlyAllowance          (repeated)
 *   <number of students>
 *   Course;StudentID;Name;CompanyName;Role;NumRatings;Weeks;Marks;...
 *
 * NOTE: this format has no per-student allowance field -- every student uses
 * their company's default allowance. Confirmed with Member B: allowance is
 * set at the company level only, and Function 1's "allowance" field for
 * Member B's Admin system is understood to mean the company's rate is
 * applied automatically rather than entered per student.
 *
 * Blank lines and lines beginning with '#' are ignored, so the file can be
 * commented while testing.
 *
 * SESSION DATA (internship_data.dat): Member B's Admin system reads
 * internships.txt only the very first time, then saves every session's
 * changes to internship_data.dat (Java object serialization) instead. So
 * that this Enquiry system sees the SAME live data B has been editing --
 * not the stale original file -- load() checks for internship_data.dat
 * first, exactly like Member B's own loadData() does, and only falls back
 * to internships.txt if no saved session exists yet.
 *
 * This requires deserializing memberB.Company[] / memberB.Student[]
 * directly (Java serialization needs the exact class that wrote the file),
 * then copying each field across into this package's own Company / Student
 * objects. The two packages' classes are NOT the same shape -- Member B's
 * Student stores ratings as three parallel ArrayLists (weeksAssessed,
 * marks, ratingDates), this package stores them as PerformanceRating[] --
 * so the copy happens field-by-field in fromMemberB() below, not by casting.
 */
package memberA_CA2;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;

public class FileHandler {

    /** Original shared starting data. Member B's Admin system writes this too. */
    public static final String DEFAULT_FILE = "internships.txt";

    /** Session save written by Member B's Admin system on exit. */
    private static final String SESSION_FILE = "internship_data.dat";

    private static final int MAX = 100;
    private static final String SEP = ";";

    private String fileName;

    // Data read from the file
    private Company[] companies;
    private int companyCount;
    private Student[] students;
    private int studentCount;

    // Problems found while reading, so the GUI can warn the user instead of
    // silently losing records.
    private StringBuilder loadWarnings;

    public FileHandler() {
        this(DEFAULT_FILE);
    }

    public FileHandler(String fileName) {
        this.fileName = fileName;
        this.companies = new Company[MAX];
        this.students = new Student[MAX];
        this.companyCount = 0;
        this.studentCount = 0;
        this.loadWarnings = new StringBuilder();
    }

    // ==================================================================
    // READING
    // ==================================================================

    /**
     * Loads the current data, preferring Member B's saved session if one
     * exists (same precedence as Member B's own loadData()), falling back
     * to the original internships.txt otherwise.
     *
     * Returns true if EITHER source was read successfully.
     */
    public boolean load() {
        if (loadFromSessionFile()) {
            return true;
        }
        return loadFromTextFile();
    }

    /**
     * Reads Member B's internship_data.dat, if it exists, and copies its
     * contents into this package's own Company / Student objects.
     * Returns false (and leaves the arrays untouched) if the file doesn't
     * exist or can't be read -- load() then falls back to the text file.
     */
    private boolean loadFromSessionFile() {
        File file = new File(SESSION_FILE);
        if (!file.exists()) {
            return false;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            memberB.Company[] bCompanies = (memberB.Company[]) ois.readObject();
            memberB.Student[] bStudents = (memberB.Student[]) ois.readObject();

            companyCount = 0;
            studentCount = 0;
            loadWarnings.setLength(0);

            for (memberB.Company bc : bCompanies) {
                if (bc == null || companyCount >= MAX) {
                    continue;
                }
                companies[companyCount++] = new Company(
                        bc.getCompanyName(), bc.getContactPerson(), bc.getAllowance());
            }

            for (memberB.Student bs : bStudents) {
                if (bs == null || studentCount >= MAX) {
                    continue;
                }
                students[studentCount++] = fromMemberBStudent(bs);
            }

            return true;

        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            loadWarnings.append("Could not read saved session (")
                        .append(e.getMessage())
                        .append("), falling back to ").append(fileName).append(".\n");
            return false;
        }
    }

    /**
     * Converts one of Member B's Student objects into this package's own
     * Student. The two classes store ratings differently -- Member B keeps
     * three parallel ArrayLists, this package keeps a PerformanceRating[]
     * -- so each rating is rebuilt individually rather than copied wholesale.
     */
    private Student fromMemberBStudent(memberB.Student bs) {
        Company company = findCompanyByName(
                (bs.getCompany() == null) ? null : bs.getCompany().getCompanyName());
        double allowance = (company != null) ? company.getInternshipAllowance()
                                              : bs.getAllowance();

        Student s = new Student(bs.getCourse(), bs.getStudentID(), bs.getName(),
                                 company, bs.getInternshipRole(), allowance);

        int[] weeks = bs.getWeeksAssessed();
        int[] marks = bs.getMarks();
        int count = Math.min(weeks.length, marks.length);
        for (int i = 0; i < count; i++) {
            s.addPerformanceRating(new PerformanceRating(weeks[i], marks[i]));
        }

        return s;
    }

    /**
     * Reads the original internships.txt. Returns true if the file existed
     * and at least the company section could be read; false if the file is
     * missing or unusable.
     *
     * A single bad record is skipped and recorded as a warning -- it does
     * NOT throw away everything else that was read successfully.
     */
    private boolean loadFromTextFile() {
        companyCount = 0;
        studentCount = 0;
        loadWarnings.setLength(0);

        File file = new File(fileName);
        if (!file.exists()) {
            loadWarnings.append("Data file '").append(fileName)
                        .append("' not found.\n");
            return false;
        }

        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(file));

            // ---- Company section ----
            String countLine = nextDataLine(br);
            if (countLine == null) {
                loadWarnings.append("File is empty.\n");
                return false;
            }
            int expectedCompanies = parseIntSafe(countLine, -1);
            if (expectedCompanies < 0) {
                loadWarnings.append("First line should be the number of companies.\n");
                return false;
            }

            for (int i = 0; i < expectedCompanies; i++) {
                String line = nextDataLine(br);
                if (line == null) {
                    loadWarnings.append("File ended early: expected ")
                                .append(expectedCompanies)
                                .append(" companies but found ")
                                .append(companyCount).append(".\n");
                    break;
                }
                readCompanyLine(line, i + 1);
            }

            // ---- Student section ----
            String studentCountLine = nextDataLine(br);
            if (studentCountLine == null) {
                loadWarnings.append("No student section found.\n");
                return companyCount > 0;
            }
            int expectedStudents = parseIntSafe(studentCountLine, -1);
            if (expectedStudents < 0) {
                loadWarnings.append("Expected the number of students after the companies.\n");
                return companyCount > 0;
            }

            for (int i = 0; i < expectedStudents; i++) {
                String line = nextDataLine(br);
                if (line == null) {
                    loadWarnings.append("File ended early: expected ")
                                .append(expectedStudents)
                                .append(" students but found ")
                                .append(studentCount).append(".\n");
                    break;
                }
                readStudentLine(line, i + 1);
            }

            return true;

        } catch (IOException e) {
            loadWarnings.append("Could not read '").append(fileName)
                        .append("': ").append(e.getMessage()).append("\n");
            return false;

        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException ignore) {
                    // nothing useful to do if closing fails
                }
            }
        }
    }

    /** Parses one company line. Bad lines are skipped with a warning. */
    private void readCompanyLine(String line, int lineNo) {
        if (companyCount >= MAX) {
            loadWarnings.append("Company limit of ").append(MAX)
                        .append(" reached; extra companies ignored.\n");
            return;
        }
        String[] parts = line.split(SEP);
        if (parts.length < 3) {
            loadWarnings.append("Company ").append(lineNo)
                        .append(": expected 3 fields, skipped.\n");
            return;
        }
        double allowance = parseDoubleSafe(parts[2], -1);
        if (allowance < 0) {
            loadWarnings.append("Company ").append(lineNo)
                        .append(" (").append(parts[0].trim())
                        .append("): bad allowance, defaulted to 0.\n");
            allowance = 0.0;
        }
        companies[companyCount] = new Company(parts[0].trim(), parts[1].trim(), allowance);
        companyCount++;
    }

    /**
     * Parses one student line together with all of its rating pairs.
     * Format: Course;StudentID;Name;CompanyName;Role;NumRatings;Weeks;Marks;...
     * There is no allowance field -- the student's allowance is always the
     * company's default (see class comment above).
     */
    private void readStudentLine(String line, int lineNo) {
        if (studentCount >= MAX) {
            loadWarnings.append("Student limit of ").append(MAX)
                        .append(" reached; extra students ignored.\n");
            return;
        }
        String[] parts = line.split(SEP);
        if (parts.length < 6) {
            loadWarnings.append("Student ").append(lineNo)
                        .append(": expected at least 6 fields, skipped.\n");
            return;
        }

        String course     = parts[0].trim();
        String studentId  = parts[1].trim();
        String name       = parts[2].trim();
        String coName     = parts[3].trim();
        String role       = parts[4].trim();

        Company company = findCompanyByName(coName);
        if (company == null) {
            loadWarnings.append("Student ").append(lineNo)
                        .append(" (").append(name)
                        .append("): company '").append(coName)
                        .append("' does not exist, skipped.\n");
            return;
        }

        // No allowance column in this format -- use the company's default.
        double allowance = company.getInternshipAllowance();

        Student s = new Student(course, studentId, name, company, role, allowance);

        int numRatings = parseIntSafe(parts[5], 0);
        int index = 6;
        for (int i = 0; i < numRatings; i++) {
            if (index + 1 >= parts.length) {
                loadWarnings.append("Student ").append(lineNo)
                            .append(" (").append(name)
                            .append("): missing rating data, ")
                            .append(i).append(" of ").append(numRatings)
                            .append(" read.\n");
                break;
            }
            int weeks = parseIntSafe(parts[index], -1);
            int marks = parseIntSafe(parts[index + 1], -1);
            index += 2;

            if (weeks <= 0 || marks < 0 || marks > 100) {
                loadWarnings.append("Student ").append(lineNo)
                            .append(" (").append(name)
                            .append("): rating ").append(i + 1)
                            .append(" out of range, skipped.\n");
                continue;
            }
            s.addPerformanceRating(new PerformanceRating(weeks, marks));
        }

        students[studentCount] = s;
        studentCount++;
    }

    // ==================================================================
    // WRITING
    // ==================================================================

    /**
     * Writes the supplied arrays back to the data file in the agreed format.
     * Member B's Admin system calls the equivalent method on exit; Member A
     * uses it only to create the file when it does not yet exist.
     */
    public boolean save(Company[] coList, int coCount, Student[] stList, int stCount) {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(fileName));

            pw.println(coCount);
            for (int i = 0; i < coCount; i++) {
                Company c = coList[i];
                pw.println(c.getCompanyName() + SEP
                         + c.getContactPerson() + SEP
                         + String.format("%.2f", c.getInternshipAllowance()));
            }

            pw.println(stCount);
            for (int i = 0; i < stCount; i++) {
                Student s = stList[i];
                StringBuilder sb = new StringBuilder();
                sb.append(s.getCourse()).append(SEP)
                  .append(s.getStudentId()).append(SEP)
                  .append(s.getStudentName()).append(SEP)
                  .append(s.getCompanyName()).append(SEP)
                  .append(s.getInternshipRole()).append(SEP)
                  .append(s.getRatingCount());
                  // No allowance column written -- this format has none.
                  // Student.getAllowance() still works in memory; it just
                  // isn't persisted, so it resets to the company default
                  // on every reload until Member B's format gains a field.

                for (int r = 0; r < s.getRatingCount(); r++) {
                    PerformanceRating pr = s.getRating(r);
                    sb.append(SEP).append(pr.getWeeksAssessed())
                      .append(SEP).append(pr.getMarks());
                }
                pw.println(sb.toString());
            }

            return !pw.checkError();

        } catch (IOException e) {
            return false;

        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

    // ==================================================================
    // Accessors for the loaded data
    // ==================================================================

    public Company[] getCompanies() {
        return companies;
    }

    public int getCompanyCount() {
        return companyCount;
    }

    public Student[] getStudents() {
        return students;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public String getFileName() {
        return fileName;
    }

    /** Empty string when the file loaded cleanly. */
    public String getLoadWarnings() {
        return loadWarnings.toString();
    }

    public boolean hasWarnings() {
        return loadWarnings.length() > 0;
    }

    // ==================================================================
    // Small private helpers
    // ==================================================================

    /** Returns the next line that is not blank and not a '#' comment. */
    private String nextDataLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                return line;
            }
        }
        return null;
    }

    /** Used while reading, before the manager object exists. */
    private Company findCompanyByName(String name) {
        if (name == null) {
            return null;
        }
        for (int i = 0; i < companyCount; i++) {
            if (companies[i].getCompanyName().equalsIgnoreCase(name.trim())) {
                return companies[i];
            }
        }
        return null;
    }

    private int parseIntSafe(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private double parseDoubleSafe(String text, double fallback) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}