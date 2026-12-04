/*
 * Company.java
 * Class: DIT/2A/02
 * Student ID: P2535045
 * Student Name: Bhone Theinkha Naing
 *
 * Represents one company that offers internship placements.
 */
package memberA_CA2;

public class Company {

    private String companyName;
    private String contactPerson;
    private double internshipAllowance;   // default monthly allowance offered

    /**
     * Parameter order deliberately matches the order of fields in a company
     * line of internships.txt (Name;ContactPerson;Allowance) so that reading
     * and writing the file is easy to follow.
     */
    public Company(String companyName, String contactPerson, double internshipAllowance) {
        this.companyName = companyName;
        this.contactPerson = contactPerson;
        this.internshipAllowance = internshipAllowance;
    }

    // ----- Getters -----
    public String getCompanyName() {
        return companyName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public double getInternshipAllowance() {
        return internshipAllowance;
    }

    // ----- Setters -----
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public void setInternshipAllowance(double internshipAllowance) {
        this.internshipAllowance = internshipAllowance;
    }

    /**
     * Returning the name here means a Company object can be dropped straight
     * into a JComboBox or JList and it will display sensibly.
     */
    @Override
    public String toString() {
        return companyName;
    }
}