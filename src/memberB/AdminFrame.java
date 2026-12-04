
package memberB;

/**
 * Class:      DIT/2A/02
 * Student ID: P2535128
 * Name:       Pyae Phyo Maung
 */
public class AdminFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminFrame.class.getName());
            private InternshipManagement mgmt = new InternshipManagement();
            private javax.swing.table.DefaultTableModel resultsModel;
            private final javax.swing.table.DefaultTableModel ratingsModel;
            private Student[] lastSearchResults = new Student[0]; // maps table rows back to Student objects
    /**
     * Creates new form AdminFrame
     */
    public AdminFrame() {
        initComponents();
        SoundManager.playStartup();

        installPlaceholder(txtName, "e.g. John Tan (letters and spaces only)");
        installPlaceholder(txtStudentID, "e.g. P1234567");
        installPlaceholder(txtCourse, "e.g. DIT/FT/2A/02");

        addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosing(java.awt.event.WindowEvent evt) {
            performExitAndSave();
        }
        });

        // Populate the company dropdown
        for (Company c : mgmt.getCompanies()) {
            cboCompany.addItem(c.getCompanyName());
        }

        // Auto-fill Allowance when a company is picked
        cboCompany.addItemListener((java.awt.event.ItemEvent evt) -> {
            if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                double allowance = mgmt.getCompanyAllowance((String) cboCompany.getSelectedItem());
                if (allowance >= 0) txtAllowance.setText(String.valueOf(allowance));
            }
        });

        // Search results table - read-only
        resultsModel = new javax.swing.table.DefaultTableModel(
                new Object[]{"Student ID", "Name", "Course", "Company"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblSearchResults.setModel(resultsModel);

        // Rating history table - read-only
        ratingsModel = new javax.swing.table.DefaultTableModel(
                new Object[]{"Weeks", "Marks", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
            @Override
            public Class<?> getColumnClass(int col) {
                // Without this the row sorter falls back to comparing toString(),
                // which sorts "10" before "2" - report the real types so it sorts numerically.
                return (col == 0 || col == 1) ? Integer.class : String.class;
            }
        };
        tblRatingHistory.setModel(ratingsModel);
        tblRatingHistory.setAutoCreateRowSorter(true); // lets the admin sort by clicking a column header (e.g. Weeks), toggling ascending/descending

        // Marks column - color-coded by grade band (A green ... D/F red)
        tblRatingHistory.getColumnModel().getColumn(1).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setForeground(isSelected ? table.getSelectionForeground()
                        : (value instanceof Integer) ? gradeColor((Integer) value) : table.getForeground());
                return c;
            }
        });

        // Clicking a row in Search Results loads that student
        tblSearchResults.getSelectionModel().addListSelectionListener((javax.swing.event.ListSelectionEvent evt) -> {
            if (!evt.getValueIsAdjusting()) {
                int row = tblSearchResults.getSelectedRow();
                if (row >= 0 && row < lastSearchResults.length) {
                    mgmt.selectStudent(lastSearchResults[row]);
                    refreshStudentPanel();
                }
            }
        });

        updateButtonStates(); // Add Rating / Delete start disabled
    }

    /**
     * This method is called from within the constructor to initialize the form.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        rdoById = new javax.swing.JRadioButton();
        rdoByName = new javax.swing.JRadioButton();
        txtSearchKeyword = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtStudentID = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtCourse = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cboCompany = new javax.swing.JComboBox<>();
        btnCreate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        txtWeeks = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtMarks = new javax.swing.JTextField();
        btnAddRating = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRatingHistory = new javax.swing.JTable();
        lblAverageMarks = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        txtRole = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtAllowance = new javax.swing.JTextField();
        jPanel6 = new javax.swing.JPanel();
        lblSearchStatus = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblSearchResults = new javax.swing.JTable();
        btnNew = new javax.swing.JButton();
        btnExitSave1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Search Students"));

        buttonGroup1.add(rdoById);
        rdoById.setText("By Student ID");

        buttonGroup1.add(rdoByName);
        rdoByName.setText("By Name");
        rdoByName.addActionListener(this::rdoByNameActionPerformed);

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(rdoById, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE)
                        .addGap(44, 44, 44)
                        .addComponent(rdoByName, javax.swing.GroupLayout.DEFAULT_SIZE, 73, Short.MAX_VALUE)
                        .addGap(287, 287, 287))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtSearchKeyword)
                        .addGap(18, 18, 18)
                        .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdoById, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rdoByName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addComponent(txtSearchKeyword))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(btnSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Manage Student Records"));

        jLabel1.setText("Name :");

        jLabel2.setText("Student ID :");

        jLabel3.setText("Course :");

        jLabel4.setText("Company :");

        btnCreate.setText("Create");
        btnCreate.addActionListener(this::btnCreateActionPerformed);

        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(114, 114, 114))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(147, 147, 147)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtName)
                            .addComponent(txtStudentID)
                            .addComponent(txtCourse)
                            .addComponent(cboCompany, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(69, 69, 69)
                        .addComponent(btnCreate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(52, 52, 52))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(6, 6, 6))
                    .addComponent(txtStudentID))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(6, 6, 6))
                    .addComponent(txtCourse))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(cboCompany, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCreate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Performance Ratings"));

        jLabel7.setText("Weeks :");

        txtWeeks.addActionListener(this::txtWeeksActionPerformed);

        jLabel8.setText("Marks :");

        txtMarks.addActionListener(this::txtMarksActionPerformed);

        btnAddRating.setText("Add Rating");
        btnAddRating.addActionListener(this::btnAddRatingActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtMarks))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(txtWeeks)))
                .addGap(18, 18, 18))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(67, 67, 67)
                .addComponent(btnAddRating, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(txtWeeks, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(7, 7, 7)
                        .addComponent(txtMarks))
                    .addComponent(jLabel8))
                .addGap(18, 18, 18)
                .addComponent(btnAddRating, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(25, 25, 25))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createTitledBorder("Rating History"));

        tblRatingHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblRatingHistory);

        lblAverageMarks.setText("Average Marks :");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addComponent(lblAverageMarks, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAverageMarks)
                .addContainerGap())
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("Internship Details"));

        jLabel5.setText("Role : ");

        txtRole.addActionListener(this::txtRoleActionPerformed);

        jLabel6.setText("Allowance :");

        txtAllowance.addActionListener(this::txtAllowanceActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(5, 5, 5)))
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtAllowance)
                    .addComponent(txtRole))
                .addGap(87, 87, 87))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(txtRole))
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addComponent(txtAllowance)))
                .addGap(26, 26, 26))
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder("Search Results"));

        lblSearchStatus.setText("Enter a Student ID or Name and click 'Search'");

        tblSearchResults.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblSearchResults);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jScrollPane2)
                        .addGap(14, 14, 14))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(lblSearchStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(223, 223, 223))))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblSearchStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        btnNew.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNew.setText("New");
        btnNew.addActionListener(this::btnNewActionPerformed);

        btnExitSave1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnExitSave1.setText("Exit & Save");
        btnExitSave1.addActionListener(this::btnExitSave1ActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(41, 41, 41))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnExitSave1)
                    .addComponent(btnNew, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addComponent(btnNew, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnExitSave1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(65, 65, 65))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // -------------------------------------------------------------------------
    // Placeholder text is active only when placeholderActive is TRUE.
    // Use getFieldText()/setFieldValue() instead of getText()/setText()
    // on fields with a placeholder.
    // -------------------------------------------------------------------------
    private void installPlaceholder(javax.swing.JTextField field, String placeholder) {
        field.putClientProperty("placeholder", placeholder);
        field.putClientProperty("defaultForeground", field.getForeground());
        showPlaceholder(field);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (Boolean.TRUE.equals(field.getClientProperty("placeholderActive"))) {
                    field.setText("");
                    field.setForeground((java.awt.Color) field.getClientProperty("defaultForeground"));
                    field.putClientProperty("placeholderActive", Boolean.FALSE);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    showPlaceholder(field);
                }
            }
        });
    }

    /**
    * Displays the placeholder text in a JTextField.
    * - Sets the text color to gray for visual distinction.
    * - Inserts the placeholder string stored in client properties.
    * - Marks the field as having an active placeholder (placeholderActive = TRUE).
    */
    private void showPlaceholder(javax.swing.JTextField field) {
        field.setForeground(java.awt.Color.GRAY);
        field.setText((String) field.getClientProperty("placeholder"));
        field.putClientProperty("placeholderActive", Boolean.TRUE);
    }

    /** Reads a field's real value - "" if it's currently showing its placeholder. */
    private String getFieldText(javax.swing.JTextField field) {
        return Boolean.TRUE.equals(field.getClientProperty("placeholderActive")) ? "" : field.getText();
    }

    /** Sets a field's real value, overriding any placeholder currently shown. */
    private void setFieldValue(javax.swing.JTextField field, String text) {
        field.setForeground((java.awt.Color) field.getClientProperty("defaultForeground"));
        field.setText(text);
        field.putClientProperty("placeholderActive", Boolean.FALSE);
    }
    
    // Refreshes the student panel with current student data,
    // or clears it if no student is selected.
    private void refreshStudentPanel() {
        Student s = mgmt.getCurrentStudent();
        if (s == null) { clearStudentPanel(); return; }
        setFieldValue(txtName, s.getName());
        setFieldValue(txtStudentID, s.getStudentID());
        setFieldValue(txtCourse, s.getCourse());
        cboCompany.setSelectedItem(s.getCompany().getCompanyName());
        txtRole.setText(s.getInternshipRole());
        txtAllowance.setText(String.valueOf(s.getAllowance()));
        refreshRatingHistory();
        updateButtonStates();
    }

    // Returns a color based on mark range (A–F grading).
    private java.awt.Color gradeColor(int mark) {
        if (mark >= 80) return new java.awt.Color(0, 153, 0);   // A - green
        if (mark >= 70) return new java.awt.Color(0, 102, 204); // B - blue
        if (mark >= 60) return new java.awt.Color(230, 150, 0); // C - orange
        if (mark >= 50) return java.awt.Color.RED;              // D - red
        return new java.awt.Color(153, 0, 0);                   // F - dark red
    }

    // Refreshes rating history table and average marks for current or pending student.
    private void refreshRatingHistory() {
        ratingsModel.setRowCount(0);
        Student s = mgmt.getCurrentStudent();

        if (s != null) {
            if (s.getNumRatings() == 0) {
                lblAverageMarks.setText("Average Marks: -");
                return;
            }
            int[] weeks = s.getWeeksAssessed();
            int[] marks = s.getMarks();
            String[] dates = s.getRatingDates();
            for (int i = 0; i < weeks.length; i++) {
                ratingsModel.addRow(new Object[]{weeks[i], marks[i], dates[i]});
            }
            lblAverageMarks.setText(String.format("Average Marks: %.1f", s.getAverageMarks()));
            return;
        }

        // No student created/loaded yet - show ratings staged for the student
        // about to be created (they'll be attached once Create is clicked).
        int[] weeks = mgmt.getPendingWeeks();
        int[] marks = mgmt.getPendingMarks();
        if (weeks.length == 0) {
            lblAverageMarks.setText("Average Marks: -");
            return;
        }
        for (int i = 0; i < weeks.length; i++) {
            ratingsModel.addRow(new Object[]{weeks[i], marks[i], "Pending"});
        }
        lblAverageMarks.setText(String.format("Average Marks: %.1f", mgmt.getPendingAverageMarks()));
    }

    // Clears all student panel fields and resets placeholders, ratings, and buttons.
    private void clearStudentPanel() {
        showPlaceholder(txtName);
        showPlaceholder(txtStudentID);
        showPlaceholder(txtCourse);
        if (cboCompany.getItemCount() > 0) cboCompany.setSelectedIndex(-1);
        txtRole.setText("");
        txtAllowance.setText("");
        refreshRatingHistory();
        updateButtonStates();
    }
    
    // Updates button states: Add Rating always enabled, Delete only if student loaded.
    private void updateButtonStates() {
        boolean studentLoaded = (mgmt.getCurrentStudent() != null);
        // Add Rating stays enabled even with no student loaded yet, so ratings
        // can be staged before Create - they're attached once the student exists.
        btnAddRating.setEnabled(true);
        btnDelete.setEnabled(studentLoaded);
    }


    private void rdoByNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoByNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdoByNameActionPerformed

    private void txtRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRoleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRoleActionPerformed

    private void txtWeeksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtWeeksActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtWeeksActionPerformed

    // Prepares UI for creating a new student by clearing selections and resetting fields.
    private void btnNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewActionPerformed
    SoundManager.playClick();
    mgmt.clearSelection();
    clearStudentPanel();
    tblSearchResults.clearSelection();
    lblSearchStatus.setText("Ready to create a new student.");
    txtName.requestFocus();
    }//GEN-LAST:event_btnNewActionPerformed

    // Handles Search button: queries students, updates results table, and manages outcomes.
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
    boolean byId = rdoById.isSelected();
    lastSearchResults = mgmt.searchStudents(txtSearchKeyword.getText(), byId);

    resultsModel.setRowCount(0);
    for (Student s : lastSearchResults) {
        resultsModel.addRow(new Object[]{
            s.getStudentID(), s.getName(), s.getCourse(), s.getCompany().getCompanyName()
        });
    }

    if (lastSearchResults.length == 0) {
        SoundManager.playError();
        mgmt.clearSelection();
        clearStudentPanel();
        lblSearchStatus.setText("No such student found.");

    } else if (lastSearchResults.length == 1) {
        // Exactly one match - load it immediately
        SoundManager.playClick();
        mgmt.selectStudent(lastSearchResults[0]);
        refreshStudentPanel();
        tblSearchResults.setRowSelectionInterval(0, 0); // highlight it so the UI reflects what loaded
        lblSearchStatus.setText("1 student found and loaded.");

    } else {
        // Multiple matches - clear the panel and wait for the admin to pick a row
        SoundManager.playClick();
        mgmt.clearSelection();
        clearStudentPanel();
        lblSearchStatus.setText(lastSearchResults.length + " students found. Click a row to load one.");
    }
    }//GEN-LAST:event_btnSearchActionPerformed

    // Handles Create button: validates input, creates student record, and shows feedback.
    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
    try {
        double allowance = Double.parseDouble(txtAllowance.getText().trim());
        String error = mgmt.createStudentRecord(getFieldText(txtName), getFieldText(txtStudentID),
                getFieldText(txtCourse), (String) cboCompany.getSelectedItem(), txtRole.getText(), allowance);
        if (error != null) {
            SoundManager.playError();
            javax.swing.JOptionPane.showMessageDialog(this, error, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            SoundManager.playSuccess();
            refreshStudentPanel();
            javax.swing.JOptionPane.showMessageDialog(this, "Student created successfully.", "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }
    } catch (NumberFormatException e) {
        SoundManager.playError();
        javax.swing.JOptionPane.showMessageDialog(this, "Allowance must be a valid number.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnCreateActionPerformed

    // Handles Add Rating button: validates input, adds rating (or stages it), and refreshes history.
    private void btnAddRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddRatingActionPerformed
    try {
        int weeks = Integer.parseInt(txtWeeks.getText().trim());
        int marks = Integer.parseInt(txtMarks.getText().trim());
        // Once a student is created/loaded, ratings attach to it directly;
        // before that, they're staged and merged in when Create is clicked.
        String error = (mgmt.getCurrentStudent() != null)
                ? mgmt.addRatingToCurrentStudent(weeks, marks)
                : mgmt.addPendingRating(weeks, marks);
        if (error != null) {
            SoundManager.playError();
            javax.swing.JOptionPane.showMessageDialog(this, error, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            SoundManager.playSuccess();
            txtWeeks.setText("");
            txtMarks.setText("");
            refreshRatingHistory();
        }
    } catch (NumberFormatException e) {
        SoundManager.playError();
        javax.swing.JOptionPane.showMessageDialog(this, "Weeks and marks must be valid numbers.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }        
    }//GEN-LAST:event_btnAddRatingActionPerformed

    // Handles Delete button: removes current student, shows error if needed, refreshes UI.
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
    String error = mgmt.deleteCurrentStudent();
    if (error != null) {
        SoundManager.playError();
        javax.swing.JOptionPane.showMessageDialog(this, error, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    } else {
        SoundManager.playDelete();
        clearStudentPanel();
        btnSearchActionPerformed(evt); // refresh results table so the deleted row disappears
    }        
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void txtAllowanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAllowanceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAllowanceActionPerformed

    private void btnExitSave1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitSave1ActionPerformed
        performExitAndSave();
    }//GEN-LAST:event_btnExitSave1ActionPerformed

    private void txtMarksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMarksActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMarksActionPerformed
    
    // Handles exit process: prompts to save, then exits or cancels based on choice.
    private void performExitAndSave() {
    int choice = javax.swing.JOptionPane.showConfirmDialog(this,
        "Save changes before closing?", "Exit",
        javax.swing.JOptionPane.YES_NO_CANCEL_OPTION);

    if (choice == javax.swing.JOptionPane.YES_OPTION) {
        boolean saved = mgmt.saveData();
        if (saved) {
            SoundManager.playGoodbye();
            javax.swing.JOptionPane.showMessageDialog(this,
                "Data saved. Goodbye!", "Exit", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } else {
            SoundManager.playError();
            javax.swing.JOptionPane.showMessageDialog(this,
                "Warning: could not save data.", "Exit", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
        dispose();

    } else if (choice == javax.swing.JOptionPane.NO_OPTION) {
        SoundManager.playClick();
        javax.swing.JOptionPane.showMessageDialog(this,
            "Exited without saving.", "Exit", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        dispose();

    } else {
        // CANCEL_OPTION, or the dialog's own X / Escape key (CLOSED_OPTION)
        SoundManager.playClick();
    }
    }
    
    // Entry point: sets Nimbus look & feel and launches AdminFrame on the EDT.
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new AdminFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddRating;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnExitSave1;
    private javax.swing.JButton btnNew;
    private javax.swing.JButton btnSearch;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cboCompany;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblAverageMarks;
    private javax.swing.JLabel lblSearchStatus;
    private javax.swing.JRadioButton rdoById;
    private javax.swing.JRadioButton rdoByName;
    private javax.swing.JTable tblRatingHistory;
    private javax.swing.JTable tblSearchResults;
    private javax.swing.JTextField txtAllowance;
    private javax.swing.JTextField txtCourse;
    private javax.swing.JTextField txtMarks;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtRole;
    private javax.swing.JTextField txtSearchKeyword;
    private javax.swing.JTextField txtStudentID;
    private javax.swing.JTextField txtWeeks;
    // End of variables declaration//GEN-END:variables
}
