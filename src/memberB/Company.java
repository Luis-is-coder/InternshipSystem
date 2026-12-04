
package memberB;

/**
 * Class:      DIT/2A/02
 * Student ID: P2535128
 * Name:       Pyae Phyo Maung
 */
import java.io.Serializable;

// Simple class to hold the info for one company. Needs to be Serializable
// because FileHandler saves an array of these straight to a file.
public class Company implements Serializable {

    // Java wants this for serialization
    private static final long serialVersionUID = 1L;

    // -------------------------------------------------------------------------
    // Instance Variables
    // -------------------------------------------------------------------------
    private String companyName;
    private double allowance;   
    private String contactPerson; 

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------
    public Company(String companyName, double allowance, String contactPerson) {
        this.companyName   = companyName;
        this.allowance     = allowance;
        this.contactPerson = contactPerson;
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public String getCompanyName() {
        return companyName;
    }

    public double getAllowance() {
        return allowance;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    // -------------------------------------------------------------------------
    // Setters
    // -------------------------------------------------------------------------
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setAllowance(double allowance) {
        this.allowance = allowance;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    // -------------------------------------------------------------------------
    // toString - just so I can print a Company object and it looks readable
    // instead of the default Object@hashcode thing
    // -------------------------------------------------------------------------
    @Override
    public String toString() {
        return String.format("Company: %-20s | Allowance: $%.2f/month | Contact: %s",
                companyName, allowance, contactPerson);
    }
}
