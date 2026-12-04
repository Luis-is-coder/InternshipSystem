/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package memberA_CA2;

import java.awt.Color;
import javax.swing.JOptionPane;
import memberB.SoundManager; 
import java.awt.Component;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author nway_
 */
public class EnquiryGUI extends javax.swing.JFrame {
    
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(EnquiryGUI.class.getName());
    
    /** Holds all the data and does all the searching. */
    private InternshipManagement mgr;
 
    /** Which student is currently on screen (position in the array). */
    private int studentIndex = 0;
 
    /** Which rating period of that student is currently on screen. */
    private int ratingIndex = 0;

    /**
     * Creates new form EnquiryGUI
     */
    public EnquiryGUI() {
        initComponents();
        setupSystem();   
    }
    
    /**
     * Runs once at startup: loads the data file and shows the first student.
     */
    private void setupSystem() {
        setTitle("Internship Enquiry System - Member A");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
 
        mgr = new InternshipManagement();
 
        // Warn about anything odd in the data file rather than failing silently.
        if (!mgr.getStartupMessage().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    mgr.getStartupMessage(),
                    "Data File Notice",
                    JOptionPane.WARNING_MESSAGE);
        }
 
        // Default the radio group to "By Student Name" so isSelected() is
        // never ambiguous the first time Search is clicked.
        rdoByStudent.setSelected(true);
 
        if (mgr.getStudentCount() == 0) {
            clearPanels();
            showResult("No student records available.");
        } else {
            studentIndex = 0;
            displayStudent();
            showResult("Loaded " + mgr.getStudentCount() + " student record(s).");
        }
 
        pack();                          // size the window to fit its contents
        setLocationRelativeTo(null);     // centre it on screen
        
        scrollAllInternships.setVisible(false);
        scrollAllInternships.setPreferredSize(new java.awt.Dimension(700, 220));
        scrollAllInternships.setVerticalScrollBarPolicy(
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    }
 
    /**
     * Refreshes EVERY field on the form from the student at studentIndex.
     * All navigation and both search modes work by setting studentIndex
     * and calling this one method, so the screen can never show a mix of
     * two different students.
     */
    private void displayStudent() {
        Student s = mgr.getStudent(studentIndex);
        if (s == null) {
            clearPanels();
            return;
        }
 
        // --- Student panel ---
        txtName.setText(s.getStudentName());
        txtId.setText(s.getStudentId());
        txtCourse.setText(s.getCourse());
        lblStudentPosition.setText("Student " + (studentIndex + 1)
                                 + " of " + mgr.getStudentCount());
 
        // --- Company / internship panel ---
        Company c = s.getCompany();
        txtCompany.setText(s.getCompanyName());
        txtContact.setText((c == null) ? "-" : c.getContactPerson());
        txtRole.setText(s.getInternshipRole());
        txtAllowance.setText(String.format("$%.2f", s.getAllowance()));
        txtOverall.setText(String.format("%.2f", s.calculateOverallScore()));
 
        // --- Ratings panel: always restart at the first rating period ---
        ratingIndex = 0;
        displayRating();
 
        updateStudentButtons();
    }
 
    /** Refreshes the ratings panel from the rating at ratingIndex. */
    private void displayRating() {
        Student s = mgr.getStudent(studentIndex);
 
        if (s == null || s.getRatingCount() == 0) {
            lblRatingTitle.setText("No ratings recorded");
            txtWeeks.setText("");
            txtMarks.setText("");
            txtGrade.setText("");
            txtMarks.setBackground(Color.WHITE);
            btnPrevRating.setEnabled(false);
            btnNextRating.setEnabled(false);
            return;
        }
 
        PerformanceRating r = s.getRating(ratingIndex);
        lblRatingTitle.setText("Rating Period " + (ratingIndex + 1)
                             + " of " + s.getRatingCount());
        txtWeeks.setText(String.valueOf(r.getWeeksAssessed()));
        txtMarks.setText(String.valueOf(r.getMarks()));
        txtGrade.setText(r.toGradePoint() + " - " + r.getGradeDescription());
 
        // Bonus feature: colour-code the marks field by grade.
        txtMarks.setBackground(colourForGrade(r.toGradePoint()));
 
        // Grey out the buttons at each end instead of letting the user
        // click past the ends of the array.
        btnPrevRating.setEnabled(ratingIndex > 0);
        btnNextRating.setEnabled(ratingIndex < s.getRatingCount() - 1);
    }
 
    /** Enables / disables the student navigation buttons at the array ends. */
    private void updateStudentButtons() {
        btnPrevStudent.setEnabled(studentIndex > 0);
        btnNextStudent.setEnabled(studentIndex < mgr.getStudentCount() - 1);
    }
 
    /** Bonus: a background colour for each grade point. */
    private Color colourForGrade(int gradePoint) {
        switch (gradePoint) {
            case 4:  return new Color(198, 239, 206);   // green
            case 3:  return new Color(226, 239, 206);   // light green
            case 2:  return new Color(255, 235, 156);   // yellow
            case 1:  return new Color(255, 214, 165);   // orange
            default: return new Color(255, 199, 206);   // red
        }
    }
    
    /**
     * Fills tblAllInternships with every student's data and turns on
     * click-to-sort column headers. Called once, the first time View All
     * is clicked; re-called on every subsequent click so it always shows
     * the current data.
     */
    private void populateAllInternshipsTable() {
        String[] columns = {"Student ID", "Name", "Course", "Company",
                            "Role", "Allowance", "Score"};
 
        // Custom model so the Allowance and Score columns sort as numbers
        // (12 before 100) instead of as text (100 before 12), and so the
        // table stays read-only like the rest of the enquiry system.
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5 || columnIndex == 6) {   // Allowance, Score
                    return Double.class;
                }
                return String.class;
            }
 
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
 
        for (int i = 0; i < mgr.getStudentCount(); i++) {
            Student s = mgr.getStudent(i);
            model.addRow(new Object[]{
                s.getStudentId(),
                s.getStudentName(),
                s.getCourse(),
                s.getCompanyName(),
                s.getInternshipRole(),
                s.getAllowance(),
                s.calculateOverallScore()
            });
        }
 
        tblAllInternships.setModel(model);
        tblAllInternships.setRowHeight(22);
        tblAllInternships.setAutoCreateRowSorter(true);   // click headers to sort
 
        // Colour the Score column by grade, same bands as the ratings panel.
        tblAllInternships.getColumnModel().getColumn(6)
                .setCellRenderer(new ScoreCellRenderer());
    }
 
    /** Paints the Score cell's background by grade band. */
    private class ScoreCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(javax.swing.JTable table,
                Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
 
            Component cell = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
 
            double score = (value instanceof Double) ? (Double) value : 0.0;
            Color bg = colourForGrade(scoreToGradePoint(score));
 
            cell.setBackground(isSelected ? table.getSelectionBackground() : bg);
            return cell;
        }
    }
 
    /** Converts an overall score back into an approximate grade band for colouring. */
    private int scoreToGradePoint(double score) {
        if (score >= 3.5) return 4;
        if (score >= 2.5) return 3;
        if (score >= 1.5) return 2;
        if (score >= 0.5) return 1;
        return 0;
    }
 
    /**
     * Blanks every information field. Used after a failed search so stale
     * data from the previous student is not left on screen.
     */
    private void clearPanels() {
        txtName.setText("");
        txtId.setText("");
        txtCourse.setText("");
        lblStudentPosition.setText("Student 0 of 0");
 
        txtCompany.setText("");
        txtContact.setText("");
        txtRole.setText("");
        txtAllowance.setText("");
        txtOverall.setText("");
 
        lblRatingTitle.setText("Rating Period 0 of 0");
        txtWeeks.setText("");
        txtMarks.setText("");
        txtGrade.setText("");
        txtMarks.setBackground(Color.WHITE);
 
        btnPrevStudent.setEnabled(false);
        btnNextStudent.setEnabled(false);
        btnPrevRating.setEnabled(false);
        btnNextRating.setEnabled(false);
    }
 
    /** Writes a message into the results label. */
    private void showResult(String message) {
        lblResults.setText(message);
    }
 
    /** Bonus: shows the tabulated view in a monospaced, scrollable dialog. */
    private void showMonospaced(String title, String content) {
        javax.swing.JTextArea area = new javax.swing.JTextArea(content);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(area);
        scroll.setPreferredSize(new java.awt.Dimension(900, 300));
        JOptionPane.showMessageDialog(this, scroll, title,
                JOptionPane.INFORMATION_MESSAGE);
    }
 
    /**
     * FUNCTION 2 : Search by Student Name.
     * Tries an exact match first, then falls back to a partial match so
     * that typing "john" still finds "John Tan".
     */
    private void searchByStudentName(String name) {
        int foundIndex = mgr.indexOfStudentByName(name);
        if (foundIndex < 0) {
            foundIndex = mgr.indexOfStudentByPartialName(name);
        }
 
        if (foundIndex < 0) {
            SoundManager.playError();
            clearPanels();
            showResult("No such student found");
            return;
        }
 
        SoundManager.playSuccess();
        studentIndex = foundIndex;
        displayStudent();
        showResult("Found: " + mgr.getStudent(foundIndex).getStudentName()
                 + " (" + mgr.getStudent(foundIndex).getStudentId() + ")");
    }
 
    /**
     * FUNCTION 3 : Search by Company Name.
     * Loads the first student at that company into the student panel and
     * shows the placement count and average score in the results panel.
     */
    private void searchByCompanyName(String name) {
        Company found = mgr.findCompanyByName(name);
 
        if (found == null) {
            SoundManager.playError();
            clearPanels();
            showResult("Company not found");
            return;
        }
 
        int placed = mgr.countStudentsAtCompany(found);
        double average = mgr.averageScoreAtCompany(found);
 
        if (placed == 0) {
            clearPanels();
            showResult(found.getCompanyName()
                     + " - no students are currently placed here.");
            return;
        }
 
        SoundManager.playSuccess();
        studentIndex = mgr.indexOfFirstStudentAtCompany(found);
        displayStudent();
        showResult(found.getCompanyName() + " - " + placed
                 + " student(s) placed, average overall score "
                 + String.format("%.2f", average));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        pnlTitle = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlStudent = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtCourse = new javax.swing.JTextField();
        lblStudentPosition = new javax.swing.JLabel();
        btnPrevStudent = new javax.swing.JButton();
        btnNextStudent = new javax.swing.JButton();
        pnlRight = new javax.swing.JPanel();
        pnlCompany = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtCompany = new javax.swing.JTextField();
        txtContact = new javax.swing.JTextField();
        txtRole = new javax.swing.JTextField();
        txtAllowance = new javax.swing.JTextField();
        txtOverall = new javax.swing.JTextField();
        pnlRatings = new javax.swing.JPanel();
        txtWeeks = new javax.swing.JTextField();
        txtMarks = new javax.swing.JTextField();
        btnPrevRating = new javax.swing.JButton();
        btnNextRating = new javax.swing.JButton();
        txtGrade = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        lblRatingTitle = new javax.swing.JLabel();
        pnlSearch = new javax.swing.JPanel();
        rdoByStudent = new javax.swing.JRadioButton();
        rdoByCompany = new javax.swing.JRadioButton();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        pnlResults = new javax.swing.JPanel();
        lblResults = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        scrollAllInternships = new javax.swing.JScrollPane();
        tblAllInternships = new javax.swing.JTable();
        pnlActions = new javax.swing.JPanel();
        btnViewAll = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(java.awt.Color.lightGray);

        pnlTitle.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setText("Internship Enquiry System");
        lblTitle.setToolTipText("");

        javax.swing.GroupLayout pnlTitleLayout = new javax.swing.GroupLayout(pnlTitle);
        pnlTitle.setLayout(pnlTitleLayout);
        pnlTitleLayout.setHorizontalGroup(
            pnlTitleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTitleLayout.createSequentialGroup()
                .addGap(316, 316, 316)
                .addComponent(lblTitle)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTitleLayout.setVerticalGroup(
            pnlTitleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTitleLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(lblTitle)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        pnlStudent.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel1.setText("Name");

        txtName.setEditable(false);

        jLabel2.setText("Student ID");

        txtId.setEditable(false);

        jLabel3.setText("Course");

        txtCourse.setEditable(false);

        lblStudentPosition.setText("Student 0 of 0");

        btnPrevStudent.setText("< Previous");
        btnPrevStudent.addActionListener(this::btnPrevStudentActionPerformed);

        btnNextStudent.setText("Next >");
        btnNextStudent.addActionListener(this::btnNextStudentActionPerformed);

        javax.swing.GroupLayout pnlStudentLayout = new javax.swing.GroupLayout(pnlStudent);
        pnlStudent.setLayout(pnlStudentLayout);
        pnlStudentLayout.setHorizontalGroup(
            pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentLayout.createSequentialGroup()
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStudentLayout.createSequentialGroup()
                        .addGap(49, 49, 49)
                        .addComponent(btnPrevStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(pnlStudentLayout.createSequentialGroup()
                            .addGap(35, 35, 35)
                            .addComponent(txtCourse, javax.swing.GroupLayout.DEFAULT_SIZE, 263, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlStudentLayout.createSequentialGroup()
                            .addGap(49, 49, 49)
                            .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel3)
                                .addComponent(jLabel2)))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlStudentLayout.createSequentialGroup()
                            .addGap(53, 53, 53)
                            .addComponent(jLabel1))
                        .addGroup(pnlStudentLayout.createSequentialGroup()
                            .addGap(35, 35, 35)
                            .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtId)
                                .addComponent(txtName)))
                        .addGroup(pnlStudentLayout.createSequentialGroup()
                            .addGap(12, 12, 12)
                            .addComponent(btnNextStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlStudentLayout.createSequentialGroup()
                        .addGap(124, 124, 124)
                        .addComponent(lblStudentPosition)))
                .addContainerGap(109, Short.MAX_VALUE))
        );
        pnlStudentLayout.setVerticalGroup(
            pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentLayout.createSequentialGroup()
                .addContainerGap(23, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(txtCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrevStudent)
                    .addComponent(btnNextStudent))
                .addGap(12, 12, 12)
                .addComponent(lblStudentPosition)
                .addContainerGap())
        );

        pnlCompany.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel5.setText("Company");

        jLabel6.setText("Contact");

        jLabel7.setText("Role");

        jLabel8.setText("Allowance");

        jLabel9.setText("Overall Score");

        txtCompany.setEditable(false);

        txtContact.setEditable(false);

        txtRole.setEditable(false);

        txtAllowance.setEditable(false);

        txtOverall.setEditable(false);

        javax.swing.GroupLayout pnlCompanyLayout = new javax.swing.GroupLayout(pnlCompany);
        pnlCompany.setLayout(pnlCompanyLayout);
        pnlCompanyLayout.setHorizontalGroup(
            pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCompanyLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCompanyLayout.createSequentialGroup()
                        .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtContact, javax.swing.GroupLayout.DEFAULT_SIZE, 169, Short.MAX_VALUE)
                            .addComponent(txtRole)
                            .addComponent(txtCompany, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(pnlCompanyLayout.createSequentialGroup()
                        .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(jLabel9))
                        .addGap(141, 141, 141)
                        .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtAllowance)
                            .addComponent(txtOverall))))
                .addGap(20, 20, 20))
        );
        pnlCompanyLayout.setVerticalGroup(
            pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCompanyLayout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtCompany, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtContact, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtAllowance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCompanyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtOverall, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        pnlRatings.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        txtWeeks.setEditable(false);

        txtMarks.setEditable(false);

        btnPrevRating.setText("< Prev");
        btnPrevRating.addActionListener(this::btnPrevRatingActionPerformed);

        btnNextRating.setText("Next >");
        btnNextRating.addActionListener(this::btnNextRatingActionPerformed);

        txtGrade.setEditable(false);

        jLabel12.setText("Weeks");

        jLabel13.setText("Marks");

        jLabel14.setText("Grade");

        javax.swing.GroupLayout pnlRatingsLayout = new javax.swing.GroupLayout(pnlRatings);
        pnlRatings.setLayout(pnlRatingsLayout);
        pnlRatingsLayout.setHorizontalGroup(
            pnlRatingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRatingsLayout.createSequentialGroup()
                .addGap(112, 112, 112)
                .addComponent(btnPrevRating)
                .addGap(40, 40, 40)
                .addComponent(btnNextRating)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlRatingsLayout.createSequentialGroup()
                .addGroup(pnlRatingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRatingsLayout.createSequentialGroup()
                        .addGap(63, 63, 63)
                        .addComponent(txtWeeks, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtMarks, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtGrade, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlRatingsLayout.createSequentialGroup()
                        .addGap(91, 91, 91)
                        .addComponent(jLabel12)
                        .addGap(64, 64, 64)
                        .addComponent(jLabel13)
                        .addGap(59, 59, 59)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlRatingsLayout.setVerticalGroup(
            pnlRatingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRatingsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlRatingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlRatingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtWeeks, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMarks, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGrade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlRatingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrevRating)
                    .addComponent(btnNextRating))
                .addGap(15, 15, 15))
        );

        jLabel10.setText("Company and internship");

        lblRatingTitle.setText("Rating period 0 of 0");

        javax.swing.GroupLayout pnlRightLayout = new javax.swing.GroupLayout(pnlRight);
        pnlRight.setLayout(pnlRightLayout);
        pnlRightLayout.setHorizontalGroup(
            pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRightLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlRatings, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlRightLayout.createSequentialGroup()
                        .addComponent(pnlCompany, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(12, 12, 12))))
            .addGroup(pnlRightLayout.createSequentialGroup()
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRightLayout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(jLabel10))
                    .addGroup(pnlRightLayout.createSequentialGroup()
                        .addGap(38, 38, 38)
                        .addComponent(lblRatingTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlRightLayout.setVerticalGroup(
            pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRightLayout.createSequentialGroup()
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlCompany, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblRatingTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlRatings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pnlSearch.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        buttonGroup1.add(rdoByStudent);
        rdoByStudent.setText("By Student Name");

        buttonGroup1.add(rdoByCompany);
        rdoByCompany.setText("By Company Name");

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        javax.swing.GroupLayout pnlSearchLayout = new javax.swing.GroupLayout(pnlSearch);
        pnlSearch.setLayout(pnlSearchLayout);
        pnlSearchLayout.setHorizontalGroup(
            pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSearchLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSearchLayout.createSequentialGroup()
                        .addComponent(rdoByStudent)
                        .addGap(30, 30, 30)
                        .addComponent(rdoByCompany)
                        .addGap(289, 289, 289))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSearchLayout.createSequentialGroup()
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 468, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(42, 42, 42)
                        .addComponent(btnSearch)
                        .addGap(76, 76, 76))))
        );
        pnlSearchLayout.setVerticalGroup(
            pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSearchLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdoByStudent)
                    .addComponent(rdoByCompany))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlResults.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblResults.setText("Ready");

        jLabel11.setText("Search Results");

        scrollAllInternships.setToolTipText("");

        tblAllInternships.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "", "", "", "", "", "", ""
            }
        ));
        tblAllInternships.setToolTipText("");
        scrollAllInternships.setViewportView(tblAllInternships);

        javax.swing.GroupLayout pnlResultsLayout = new javax.swing.GroupLayout(pnlResults);
        pnlResults.setLayout(pnlResultsLayout);
        pnlResultsLayout.setHorizontalGroup(
            pnlResultsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResultsLayout.createSequentialGroup()
                .addGroup(pnlResultsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlResultsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(scrollAllInternships))
                    .addGroup(pnlResultsLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlResultsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel11)
                            .addComponent(lblResults, javax.swing.GroupLayout.PREFERRED_SIZE, 445, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 388, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlResultsLayout.setVerticalGroup(
            pnlResultsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResultsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblResults, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollAllInternships, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE))
        );

        pnlActions.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btnViewAll.setText("View All");
        btnViewAll.addActionListener(this::btnViewAllActionPerformed);

        btnExit.setText("Exit");
        btnExit.addActionListener(this::btnExitActionPerformed);

        javax.swing.GroupLayout pnlActionsLayout = new javax.swing.GroupLayout(pnlActions);
        pnlActions.setLayout(pnlActionsLayout);
        pnlActionsLayout.setHorizontalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addGap(76, 76, 76)
                .addComponent(btnViewAll)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnExit)
                .addGap(110, 110, 110))
        );
        pnlActionsLayout.setVerticalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnViewAll)
                    .addComponent(btnExit))
                .addContainerGap())
        );

        jLabel4.setText("Student information");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTitle, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlActions, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlResults, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSearch, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pnlStudent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(32, 32, 32)
                                .addComponent(jLabel4)))
                        .addGap(18, 18, 18)
                        .addComponent(pnlRight, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlStudent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlRight, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addComponent(pnlSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlResults, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNextStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextStudentActionPerformed
        // TODO add your handling code here:
        SoundManager.playClick();
        if (studentIndex < mgr.getStudentCount() - 1) {
            studentIndex++;
            displayStudent();
            showResult("Viewing student " + (studentIndex + 1)
                     + " of " + mgr.getStudentCount() + ".");
        }
    }//GEN-LAST:event_btnNextStudentActionPerformed

    private void btnViewAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewAllActionPerformed
        // TODO add your handling code here:
        SoundManager.playClick();
 
        if (mgr.getStudentCount() == 0) {
            showResult("No internship records to display.");
            return;
        }
 
        populateAllInternshipsTable();
        scrollAllInternships.setVisible(true);
        showResult("Showing all " + mgr.getStudentCount()
                 + " internship(s). Click a column heading to sort.");
 
        pack();                        // resize the window to fit the fixed-height scroll area
        setLocationRelativeTo(null);   // re-centre after resizing
    }//GEN-LAST:event_btnViewAllActionPerformed

    private void btnPrevStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevStudentActionPerformed
        // TODO add your handling code here:
        SoundManager.playClick();
        if (studentIndex > 0) {
            studentIndex--;
            displayStudent();
            showResult("Viewing student " + (studentIndex + 1)
                     + " of " + mgr.getStudentCount() + ".");
        }
    }//GEN-LAST:event_btnPrevStudentActionPerformed

    private void btnPrevRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevRatingActionPerformed
        // TODO add your handling code here:
         SoundManager.playClick();
        if (ratingIndex > 0) {
            ratingIndex--;
            displayRating();
        }
    }//GEN-LAST:event_btnPrevRatingActionPerformed

    private void btnNextRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextRatingActionPerformed
        // TODO add your handling code here:
        Student current = mgr.getStudent(studentIndex);
        SoundManager.playClick();
        if (current != null && ratingIndex < current.getRatingCount() - 1) {
            ratingIndex++;
            displayRating();
        }
    }//GEN-LAST:event_btnNextRatingActionPerformed

    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        // TODO add your handling code here:
        JOptionPane.showMessageDialog(this,
                "Thank you for using the Internship Enquiry System!",
                "Goodbye",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();     // closes this window only, so MainMenu can carry on
    }//GEN-LAST:event_btnExitActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        String query = txtSearch.getText().trim();
 
        if (query.isEmpty()) {
            SoundManager.playError();
            showResult("Please enter something to search for.");
            return;
        }
 
        if (rdoByStudent.isSelected()) {
            searchByStudentName(query);
        } else {
            searchByCompanyName(query);
        }
    }//GEN-LAST:event_btnSearchActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnNextRating;
    private javax.swing.JButton btnNextStudent;
    private javax.swing.JButton btnPrevRating;
    private javax.swing.JButton btnPrevStudent;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnViewAll;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblRatingTitle;
    private javax.swing.JLabel lblResults;
    private javax.swing.JLabel lblStudentPosition;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlCompany;
    private javax.swing.JPanel pnlRatings;
    private javax.swing.JPanel pnlResults;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlStudent;
    private javax.swing.JPanel pnlTitle;
    private javax.swing.JRadioButton rdoByCompany;
    private javax.swing.JRadioButton rdoByStudent;
    private javax.swing.JScrollPane scrollAllInternships;
    private javax.swing.JTable tblAllInternships;
    private javax.swing.JTextField txtAllowance;
    private javax.swing.JTextField txtCompany;
    private javax.swing.JTextField txtContact;
    private javax.swing.JTextField txtCourse;
    private javax.swing.JTextField txtGrade;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtMarks;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtOverall;
    private javax.swing.JTextField txtRole;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtWeeks;
    // End of variables declaration//GEN-END:variables
}
