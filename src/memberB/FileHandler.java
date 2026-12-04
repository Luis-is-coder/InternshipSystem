
package memberB;

/**
 * Class:      DIT/2A/02
 * Student ID: P2535128
 * Name:       Pyae Phyo Maung
 */


/*
Dedicated file I/O class

Startup: Load data from internships.txt, or 
from an existing internship_data.dat file to preserve previous edits.

Exit: Save Company[] and Student[] to internship_data.dat using Java object serialization.
*/

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class FileHandler {

    private static final String TEXT_DATA_FILE = "internships.txt";
    private static final String SAVE_FILE      = "internship_data.dat";

    // -------------------------------------------------------------------------
    // Simple container so a single method can hand back both arrays at once
    // -------------------------------------------------------------------------
    public static class LoadResult {
        public Company[] companies;
        public Student[] students;
    }

    // =========================================================================
    // STARTUP LOADING
    // =========================================================================
    
    // Loads data: tries serialized file first, falls back to text file if needed.
    public static LoadResult loadData() {
        LoadResult saved = loadFromSerializedFile();
        if (saved != null) {
            return saved;
        }
        return loadFromTextFile();
    }

    /*
        Reads company and student data from internships.txt
     */
    public static LoadResult loadFromTextFile() {
        LoadResult result = new LoadResult();
        File file = new File(TEXT_DATA_FILE);

        if (!file.exists()) {
            result.companies = new Company[0];
            result.students  = new Student[0];
            return result;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            int numCompanies = Integer.parseInt(br.readLine().trim());
            Company[] companies = new Company[numCompanies];
            for (int i = 0; i < numCompanies; i++) {
                String[] p = br.readLine().split(";");
                String companyName   = p[0].trim();
                String contactPerson = p[1].trim();
                double allowance     = Double.parseDouble(p[2].trim());
                companies[i] = new Company(companyName, allowance, contactPerson);
            }

            int numStudents = Integer.parseInt(br.readLine().trim());
            Student[] students = new Student[numStudents];
            for (int i = 0; i < numStudents; i++) {
                String[] p = br.readLine().split(";");

                String course      = p[0].trim();
                String studentID   = p[1].trim();
                String name        = p[2].trim();
                String companyName = p[3].trim();
                String role        = p[4].trim();
                int numRatings     = Integer.parseInt(p[5].trim());

                Company company = findCompany(companies, companyName);
                double allowance = (company != null) ? company.getAllowance() : 0.0;

                int[] weeks = new int[numRatings];
                int[] marks = new int[numRatings];
                int idx = 6;
                for (int r = 0; r < numRatings; r++) {
                    weeks[r] = Integer.parseInt(p[idx++].trim());
                    marks[r] = Integer.parseInt(p[idx++].trim());
                }

                students[i] = new Student(studentID, name, course, company, role,
                        allowance, weeks, marks, numRatings);
            }

            result.companies = companies;
            result.students  = students;
            return result;

        } catch (IOException | NumberFormatException | NullPointerException e) {
            System.err.println("Error reading " + TEXT_DATA_FILE + ": " + e.getMessage());
            result.companies = new Company[0];
            result.students  = new Student[0];
            return result;
        }
    }
    
    // Finds and returns a company by name (case-insensitive), or null if not found.
    private static Company findCompany(Company[] companies, String name) {
        for (Company c : companies) {
            if (c != null && c.getCompanyName().equalsIgnoreCase(name)) return c;
        }
        return null;
    }

    // =========================================================================
    // SERIALIZED SAVE / LOAD (Function 4: Exit and Save File)
    // =========================================================================

    // Saves companies and students to a serialized file; returns true if successful.
    public static boolean saveToSerializedFile(Company[] companies, Student[] students) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(companies);
            oos.writeObject(students);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
            return false;
        }
    }

    // Loads companies and students from serialized file; returns null if not found or error.
    public static LoadResult loadFromSerializedFile() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            LoadResult result = new LoadResult();
            result.companies = (Company[]) ois.readObject();
            result.students  = (Student[]) ois.readObject();
            return result;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading saved data: " + e.getMessage());
            return null;
        }
    }
}