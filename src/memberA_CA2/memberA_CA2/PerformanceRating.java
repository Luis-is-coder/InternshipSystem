/*
 * PerformanceRating.java
 * Class: DIT/2A/02
 * Student ID: P2535045
 * Student Name: Bhone Theinkha Naing
 *
 * Represents ONE rating period of an internship: how many weeks were
 * assessed, and the marks awarded for that period.
 */
package memberA_CA2;

public class PerformanceRating {

    private int weeksAssessed;   // number of weeks this rating covers
    private int marks;           // raw marks awarded, 0 - 100

    /**
     * NOTE: the parameter order is (weeksAssessed, marks) -- weeks first.
     * This matches the order the values appear in internships.txt, which
     * removes the risk of silently swapping them while reading the file.
     */
    public PerformanceRating(int weeksAssessed, int marks) {
        this.weeksAssessed = weeksAssessed;
        this.marks = marks;
    }

    public int getWeeksAssessed() {
        return weeksAssessed;
    }

    public int getMarks() {
        return marks;
    }

    public void setWeeksAssessed(int weeksAssessed) {
        this.weeksAssessed = weeksAssessed;
    }

    public void setMarks(int marks) {
        this.marks = marks;
    }

    /**
     * Converts raw marks into grade points using the table from the brief:
     *   80 and above      -> 4
     *   70 to below 80    -> 3
     *   60 to below 70    -> 2
     *   50 to below 60    -> 1
     *   below 50          -> 0
     */
    public int toGradePoint() {
        if (marks >= 80) {
            return 4;
        }
        if (marks >= 70) {
            return 3;
        }
        if (marks >= 60) {
            return 2;
        }
        if (marks >= 50) {
            return 1;
        }
        return 0;
    }

    /**
     * A short label describing this rating, handy for the ratings panel
     * and for colour-coding later.
     */
    public String getGradeDescription() {
        switch (toGradePoint()) {
            case 4:  return "Excellent";
            case 3:  return "Good";
            case 2:  return "Satisfactory";
            case 1:  return "Pass";
            default: return "Fail";
        }
    }

    @Override
    public String toString() {
        return weeksAssessed + " week(s), " + marks + " marks (GP "
               + toGradePoint() + ")";
    }
}