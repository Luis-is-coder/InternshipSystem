
package memberB;

/**
 * Class:      DIT/2A/02
 * Student ID: P2535128
 * Name:       Pyae Phyo Maung
 */

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    // -------------------------------------------------------------------------
    // Instance Variables
    // -------------------------------------------------------------------------
    private String             studentID;
    private String             name;
    private String             course;
    private Company            company;
    private String             internshipRole;
    private double             allowance;     // monthly allowance in SGD
    private ArrayList<Integer> weeksAssessed; // weeks for each rating period
    private ArrayList<Integer> marks;         // marks for each rating period
    private ArrayList<String>  ratingDates;   // date each rating period was recorded (yyyy-MM-dd)

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------
    public Student(String studentID, String name, String course,
                   Company company, String internshipRole, double allowance,
                   int[] weeksAssessed, int[] marks, int numRatings) {
        this.studentID      = studentID;
        this.name           = name;
        this.course         = course;
        this.company        = company;
        this.internshipRole = internshipRole;
        this.allowance      = allowance;

        // Use ArrayLists so rating periods can grow without a fixed size limit
        this.weeksAssessed = new ArrayList<>();
        this.marks         = new ArrayList<>();
        this.ratingDates   = new ArrayList<>();
        for (int i = 0; i < numRatings; i++) {
            this.weeksAssessed.add(weeksAssessed[i]);
            this.marks.add(marks[i]);
            // Ratings loaded from internships.txt have no recorded date -
            // "Imported" marks them as pre-existing rather than added via the GUI
            this.ratingDates.add("Imported");
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public String  getStudentID()      { return studentID; }
    public String  getName()           { return name; }
    public String  getCourse()         { return course; }
    public Company getCompany()        { return company; }
    public double  getAllowance()      { return allowance; }
    public String  getInternshipRole() { return internshipRole; }
    public int     getNumRatings()     { return weeksAssessed.size(); }

    // Returns a copy of weeksAssessed as an int array to protect internal data.
    public int[] getWeeksAssessed() {
        int[] weeksAssessedCopy = new int[weeksAssessed.size()];
        for (int i = 0; i < weeksAssessed.size(); i++) weeksAssessedCopy[i] = weeksAssessed.get(i);
        return weeksAssessedCopy;
    }

    // Returns a copy of marks as an int array to protect internal data.
    public int[] getMarks() {
        int[] marksCopy = new int[marks.size()];
        for (int i = 0; i < marks.size(); i++) marksCopy[i] = marks.get(i);
        return marksCopy;
    }

    // Returns ratingDates as a String array.
    public String[] getRatingDates() {
        return ratingDates.toArray(new String[0]);
    }

    // -------------------------------------------------------------------------
    // Setters
    // -------------------------------------------------------------------------
    public void setStudentID(String studentID)   { this.studentID      = studentID; }
    public void setName(String name)             { this.name           = name; }
    public void setCourse(String course)         { this.course         = course; }
    public void setCompany(Company company)      { this.company        = company; }
    public void setAllowance(double allowance)   { this.allowance      = allowance; }
    public void setInternshipRole(String role)   { this.internshipRole = role; }


    // Adds a rating with weeks, mark, and current date to the student record.
    public void addRating(int weeks, int mark) {
        weeksAssessed.add(weeks);
        marks.add(mark);
        ratingDates.add(LocalDate.now().toString());
    }

    // -------------------------------------------------------------------------
    // Convert marks to grade points (GP scale: 0-4)
    // -------------------------------------------------------------------------
    private int toGradePoint(int mark) {
        if (mark >= 80) return 4;
        if (mark >= 70) return 3;
        if (mark >= 60) return 2;
        if (mark >= 50) return 1;
        return 0;
    }

    // Computes weighted overall score based on grade points and weeks assessed.
    public double computeOverallScore() {
        int    totalWeeks      = 0;
        double weightedGPTotal = 0;

        for (int i = 0; i < weeksAssessed.size(); i++) {
            int gp          = toGradePoint(marks.get(i));
            weightedGPTotal += (double) gp * weeksAssessed.get(i);
            totalWeeks      += weeksAssessed.get(i);
        }

        if (totalWeeks == 0) return 0.0; // avoid division by zero
        return weightedGPTotal / totalWeeks;
    }

    // Calculates and returns the average of all marks; returns 0.0 if none exist.
    public double getAverageMarks() {
        if (marks.isEmpty()) return 0.0;
        int total = 0;
        for (int m : marks) total += m;
        return (double) total / marks.size();
    }

    // Builds a detailed string summary of the student record with ratings and overall score.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Student ID:    %s%n", studentID));
        sb.append(String.format("Name:          %s%n", name));
        sb.append(String.format("Course:        %s%n", course));
        sb.append(String.format("Company:       %s%n", company.getCompanyName()));
        sb.append(String.format("Role:          %s%n", internshipRole));
        sb.append(String.format("Allowance:     $%.2f/month%n", allowance));
        sb.append(String.format("Rating periods: %d%n", weeksAssessed.size()));
        for (int i = 0; i < weeksAssessed.size(); i++) {
            sb.append(String.format("  Period %d: %d weeks, %d marks (GP: %d) [%s]%n",
                i + 1, weeksAssessed.get(i), marks.get(i), toGradePoint(marks.get(i)), ratingDates.get(i)));
        }
        sb.append(String.format("Overall Score: %.2f%n", computeOverallScore()));
        return sb.toString();
    }
}