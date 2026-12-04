
package memberB;

/**
 * Class:      DIT/2A/02
 * Student ID: P2535128
 * Name:       Pyae Phyo Maung
 
 
Admin subsystem business logic is kept separate from the GUI. 
Methods return null on success or an error message, 
allowing AdminFrame to handle all display and Swing components.
 */

import java.util.ArrayList;
import java.util.Arrays;

public class InternshipManagement {

    // -------------------------------------------------------------------------
    // Data stored as arrays of Student and Company objects.
    // numStudents/numCompanies track the number currently in use.
    // -------------------------------------------------------------------------
    private Company[] companies;
    private Student[] students;
    private int numCompanies;
    private int numStudents;

    // Student currently displayed in the Student Info panel.
    private Student currentStudent;

    // Ratings entered before a student is created, then added during creation.
    // Cleared when the selection changes.
    private ArrayList<Integer> pendingWeeks = new ArrayList<>();
    private ArrayList<Integer> pendingMarks = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Constructor - loads data via FileHandler on startup
    // -------------------------------------------------------------------------
    public InternshipManagement() {
        FileHandler.LoadResult result = FileHandler.loadData();
        companies    = result.companies;
        students     = result.students;
        numCompanies = companies.length;
        numStudents  = students.length;
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public Company[] getCompanies()      { return Arrays.copyOf(companies, numCompanies); }
    public Student[]  getStudents()      { return Arrays.copyOf(students, numStudents);   }
    public int        getNumCompanies()  { return numCompanies; }
    public int        getNumStudents()   { return numStudents;  }
    public Student     getCurrentStudent() { return currentStudent; }

    // =========================================================================
    // Function 1: Create Student Internship Record
    // =========================================================================
    
    // Creates a new student record with validation, attaches pending ratings, and adds to system.
    public String createStudentRecord(String name, String studentID, String course,
                                       String companyName, String role, double allowance) {
        if (isBlank(name))      return "Student name cannot be empty.";
        if (!name.trim().matches("[A-Za-z ]+"))
            return "Student name must contain letters and spaces only.";
        if (isBlank(studentID)) return "Student ID cannot be empty.";
        if (!studentID.trim().matches("P\\d{7}"))
            return "Student ID must start with 'P' followed by exactly 7 digits (e.g. P1234567).";
        if (isBlank(course))    return "Course cannot be empty.";
        if (isBlank(role))      return "Internship role cannot be empty.";

        if (findStudentIndex(studentID.trim()) != -1) {
            return "Student ID \"" + studentID.trim() + "\" already exists.";
        }

        Company company = findCompany(companyName);
        if (company == null) {
            return "Company \"" + companyName + "\" not found. Check the company list.";
        }

        if (allowance < 0) return "Allowance cannot be negative.";

        Student newStudent = new Student(studentID.trim(), name.trim(), course.trim(),
                company, role.trim(), allowance, new int[0], new int[0], 0);

        // Carry over any ratings staged before the student existed
        for (int i = 0; i < pendingWeeks.size(); i++) {
            newStudent.addRating(pendingWeeks.get(i), pendingMarks.get(i));
        }
        pendingWeeks.clear();
        pendingMarks.clear();

        addStudentToArray(newStudent);
        currentStudent = newStudent;
        return null; // success
    }

    // Adds a rating to the current student with validation; 
    //returns error message or null on success.
    public String addRatingToCurrentStudent(int weeksAssessed, int marks) {
        if (currentStudent == null) {
            return "No student selected. Create or search for a student first.";
        }
        if (weeksAssessed <= 0) return "Weeks assessed must be greater than 0.";
        if (marks < 0 || marks > 100) return "Marks must be between 0 and 100.";

        currentStudent.addRating(weeksAssessed, marks);
        return null;
    }

    // Stages a rating (weeks + marks) before student exists; validates input.
    public String addPendingRating(int weeksAssessed, int marks) {
        if (weeksAssessed <= 0) return "Weeks assessed must be greater than 0.";
        if (marks < 0 || marks > 100) return "Marks must be between 0 and 100.";

        pendingWeeks.add(weeksAssessed);
        pendingMarks.add(marks);
        return null;
    }

    // Returns a copy of pendingWeeks as an int array to protect internal data.
    public int[] getPendingWeeks() {
        int[] copy = new int[pendingWeeks.size()];
        for (int i = 0; i < copy.length; i++) copy[i] = pendingWeeks.get(i);
        return copy;
    }
    
    // Returns a copy of pendingMarks as an int array to protect internal data.
    public int[] getPendingMarks() {
        int[] copy = new int[pendingMarks.size()];
        for (int i = 0; i < copy.length; i++) copy[i] = pendingMarks.get(i);
        return copy;
    }
    
    // Calculates and returns the average of pending marks; returns 0.0 if none exist.
    public double getPendingAverageMarks() {
        if (pendingMarks.isEmpty()) return 0.0;
        int total = 0;
        for (int m : pendingMarks) total += m;
        return (double) total / pendingMarks.size();
    }

    // =========================================================================
    // Function 2: Search by Student ID or Name (partial match, case-insensitive)
    // =========================================================================
    
    /**
    * Returns students whose ID or name contains the search keyword.
    * Results populate the Search Results table.
    */
    public Student[] searchStudents(String keyword, boolean searchById) {
        if (isBlank(keyword)) return new Student[0];
        String key = keyword.trim().toLowerCase();

        int count = 0;
        for (int i = 0; i < numStudents; i++) {
            String field = searchById ? students[i].getStudentID() : students[i].getName();
            if (field.toLowerCase().contains(key)) count++;
        }

        Student[] matches = new Student[count];
        int idx = 0;
        for (int i = 0; i < numStudents; i++) {
            String field = searchById ? students[i].getStudentID() : students[i].getName();
            if (field.toLowerCase().contains(key)) {
                matches[idx++] = students[i];
            }
        }
        return matches;
    }

    /** Called when the admin clicks a row in the Search Results table. */
    public void selectStudent(Student s) {
        currentStudent = s;
        pendingWeeks.clear();
        pendingMarks.clear();
    }

    /** Clears the current selection, e.g. after Delete or a failed search. */
    public void clearSelection() {
        currentStudent = null;
        pendingWeeks.clear();
        pendingMarks.clear();
    }

    /** Returns the company's standard allowance, or -1 if not found. */
    public double getCompanyAllowance(String companyName) {
        Company c = findCompany(companyName);
        return (c != null) ? c.getAllowance() : -1;
    }

    // =========================================================================
    // Function 3: Delete Student Internship Record
    // =========================================================================
    /** Deletes whichever student is currently loaded (from Create or Search). */
    public String deleteCurrentStudent() {
        if (currentStudent == null) {
            return "No student selected. Search for a student first.";
        }

        int idx = -1;
        for (int i = 0; i < numStudents; i++) {
            if (students[i] == currentStudent) {
                idx = i;
                break;
            }
        }
        if (idx == -1) return "Student not found in records.";

        // Shift everything after idx one slot left, then shrink the count
        for (int i = idx; i < numStudents - 1; i++) {
            students[i] = students[i + 1];
        }
        students[numStudents - 1] = null;
        numStudents--;
        currentStudent = null;
        return null;
    }

    // =========================================================================
    // Function 4: Exit and Save File
    // =========================================================================
    
    
    // Saves all companies and students via FileHandler; returns true if successful.
    public boolean saveData() {
        return FileHandler.saveToSerializedFile(getCompanies(), getStudents());
    }

    // =========================================================================
    // Private helpers
    // =========================================================================
    
    // Finds a company by name (case-insensitive) from the companies array; returns null if not found.
    private Company findCompany(String name) {
        if (name == null) return null;
        String trimmed = name.trim();
        for (int i = 0; i < numCompanies; i++) {
            if (companies[i].getCompanyName().equalsIgnoreCase(trimmed)) return companies[i];
        }
        return null;
    }

    // Finds student index by ID (case-insensitive); returns -1 if not found.
    private int findStudentIndex(String studentID) {
        for (int i = 0; i < numStudents; i++) {
            if (students[i].getStudentID().equalsIgnoreCase(studentID)) return i;
        }
        return -1;
    }

    // Adds a student to the array, resizing if full.
    private void addStudentToArray(Student s) {
        if (numStudents == students.length) {
            int newCapacity = Math.max(4, students.length * 2);
            students = Arrays.copyOf(students, newCapacity);
        }
        students[numStudents] = s;
        numStudents++;
    }

    // Returns true if string is null or only whitespace.
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}