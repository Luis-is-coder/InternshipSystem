/*
 * Student.java
 * Class: DIT/2A/02
 * Student ID: P2535045
 * Student Name: Bhone Theinkha Naing
 *
 * Represents one student on internship, including the company they are
 * placed at and all of their performance ratings.
 */
package memberA_CA2;

public class Student {

    // Field order matches a student line in internships.txt.
    private String course;
    private String studentId;
    private String studentName;
    private Company company;
    private String internshipRole;
    private double allowance;              // monthly allowance for THIS student

    private PerformanceRating[] performanceRatings;
    private int ratingCount;               // how many array slots are in use

    private static final int MAX_RATINGS = 20;

    /**
     * Full constructor -- the allowance is given explicitly (this is what the
     * file loader and Member B's Admin system use).
     */
    public Student(String course, String studentId, String studentName,
                   Company company, String internshipRole, double allowance) {
        this.course = course;
        this.studentId = studentId;
        this.studentName = studentName;
        this.company = company;
        this.internshipRole = internshipRole;
        this.allowance = allowance;
        this.performanceRatings = new PerformanceRating[MAX_RATINGS];
        this.ratingCount = 0;
    }

    /**
     * Convenience constructor -- falls back to the company's default
     * allowance when no student-specific amount is supplied.
     */
    public Student(String course, String studentId, String studentName,
                   Company company, String internshipRole) {
        this(course, studentId, studentName, company, internshipRole,
             (company == null) ? 0.0 : company.getInternshipAllowance());
    }

    // ----- Getters -----
    public String getCourse() {
        return course;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public Company getCompany() {
        return company;
    }

    public String getInternshipRole() {
        return internshipRole;
    }

    public double getAllowance() {
        return allowance;
    }

    /** Company name, or "-" when the student has no company assigned. */
    public String getCompanyName() {
        return (company == null) ? "-" : company.getCompanyName();
    }

    // ----- Setters -----
    public void setCourse(String course) {
        this.course = course;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public void setInternshipRole(String internshipRole) {
        this.internshipRole = internshipRole;
    }

    public void setAllowance(double allowance) {
        this.allowance = allowance;
    }

    // ------------------------------------------------------------------
    // Performance ratings
    // ------------------------------------------------------------------

    /** Adds a rating if there is still room. Returns false if the array is full. */
    public boolean addPerformanceRating(PerformanceRating rating) {
        if (rating == null || ratingCount >= MAX_RATINGS) {
            return false;
        }
        performanceRatings[ratingCount] = rating;
        ratingCount++;
        return true;
    }

    /** How many ratings this student currently has. */
    public int getRatingCount() {
        return ratingCount;
    }

    /**
     * Returns a single rating by position. The GUI's Previous / Next buttons
     * in the Ratings panel use this to step through rating periods.
     * Returns null if the index is out of range.
     */
    public PerformanceRating getRating(int index) {
        if (index < 0 || index >= ratingCount) {
            return null;
        }
        return performanceRatings[index];
    }

    /**
     * Calculates the overall internship score:
     *     Overall = Sum(gradePoint_i x weeks_i) / Sum(weeks_i)
     * rounded to 2 decimal places.
     */
    public double calculateOverallScore() {
        if (ratingCount == 0) {
            return 0.0;
        }
        int weightedPointSum = 0;
        int totalWeeks = 0;
        for (int i = 0; i < ratingCount; i++) {
            PerformanceRating r = performanceRatings[i];
            weightedPointSum += r.toGradePoint() * r.getWeeksAssessed();
            totalWeeks += r.getWeeksAssessed();
        }
        if (totalWeeks == 0) {
            return 0.0;
        }
        double score = (double) weightedPointSum / totalWeeks;
        return Math.round(score * 100.0) / 100.0;   // 2 decimal places
    }

    /** One-line summary of every rating, e.g. "4wk/75, 2wk/89". */
    public String ratingsAsString() {
        if (ratingCount == 0) {
            return "No ratings";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ratingCount; i++) {
            sb.append(performanceRatings[i].getWeeksAssessed())
              .append("wk/")
              .append(performanceRatings[i].getMarks());
            if (i < ratingCount - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return studentName + " (" + studentId + ")";
    }
}