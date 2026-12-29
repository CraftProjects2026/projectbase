package com.employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EmployeeManagementUI extends JFrame {

    private JTextField txtId, txtName, txtEmail, txtPhone;
    private JTextField txtDepartment, txtDesignation, txtSalary, txtSearch;

    private JComboBox<String> cmbGender;

    private JTable employeeTable;
    private DefaultTableModel tableModel;

    private JLabel lblTotal;

    public EmployeeManagementUI() {

        setTitle("Employee Record Management System");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
                "EMPLOYEE RECORD MANAGEMENT SYSTEM",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(35, 65, 100));
        heading.setPreferredSize(new Dimension(1100, 60));

        add(heading, BorderLayout.NORTH);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Employee Details")
        );

        formPanel.setPreferredSize(new Dimension(350, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField();
        txtId.setEditable(false);

        txtName = new JTextField();
        txtEmail = new JTextField();
        txtPhone = new JTextField();

        cmbGender = new JComboBox<>(
                new String[]{"Male", "Female", "Other"}
        );

        txtDepartment = new JTextField();
        txtDesignation = new JTextField();
        txtSalary = new JTextField();

        addFormField(formPanel, gbc, 0, "Employee ID:", txtId);
        addFormField(formPanel, gbc, 1, "Employee Name:", txtName);
        addFormField(formPanel, gbc, 2, "Email:", txtEmail);
        addFormField(formPanel, gbc, 3, "Phone:", txtPhone);
        addFormField(formPanel, gbc, 4, "Gender:", cmbGender);
        addFormField(formPanel, gbc, 5, "Department:", txtDepartment);
        addFormField(formPanel, gbc, 6, "Designation:", txtDesignation);
        addFormField(formPanel, gbc, 7, "Salary:", txtSalary);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 8, 8));

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnRefresh);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        formPanel.add(buttonPanel, gbc);

        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));

        tablePanel.setBorder(
                BorderFactory.createTitledBorder("Employee Records")
        );

       // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(20);

        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");

        searchPanel.add(new JLabel("Search by ID or Name:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        tablePanel.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "ID",
                "Name",
                "Email",
                "Phone",
                "Gender",
                "Department",
                "Designation",
                "Salary",
                "Joining Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setRowHeight(25);
        employeeTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(employeeTable);

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Total employees
        lblTotal = new JLabel("Total Employees: 0");

        lblTotal.setFont(new Font("Arial", Font.BOLD, 15));

        tablePanel.add(lblTotal, BorderLayout.SOUTH);

        mainPanel.add(formPanel, BorderLayout.WEST);
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
// Button actions
        btnAdd.addActionListener(e -> addEmployee());

        btnUpdate.addActionListener(e -> updateEmployee());

        btnDelete.addActionListener(e -> deleteEmployee());

        btnClear.addActionListener(e -> clearFields());

        btnRefresh.addActionListener(e -> loadEmployees());

        btnSearch.addActionListener(e -> searchEmployee());

        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadEmployees();
        });

        // Table row selection
        employeeTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                fillForm();
            }

        });

        // Load records when application starts
        loadEmployees();

        setVisible(true);
    }

    // Add form field
    private void addFormField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent component
    ) {

        gbc.gridwidth = 1;
        gbc.weightx = 0;

        gbc.gridx = 0;
        gbc.gridy = row;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(component, gbc);
    }
// Validate form
    private boolean validateForm() {

        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String department = txtDepartment.getText().trim();
        String designation = txtDesignation.getText().trim();
        String salary = txtSalary.getText().trim();

        if (name.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || department.isEmpty()
                || designation.isEmpty()
                || salary.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all employee details."
            );

            return false;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address."
            );

            return false;
        }

        if (!phone.matches("[6-9][0-9]{9}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid 10-digit Indian mobile number."
            );

            return false;
        }

        try {

            double amount = Double.parseDouble(salary);

            if (amount < 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Salary must be a valid non-negative number."
            );

            return false;
        }

        return true;
    }

    // Add employee
    private void addEmployee() {

        if (!validateForm()) {
            return;
        }

        String sql = "INSERT INTO employees "
                + "(employee_name, email, phone, gender, department, "
                + "designation, joining_date, salary) "
                + "VALUES (?, ?, ?, ?, ?, ?, CURDATE(), ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtEmail.getText().trim());
            ps.setString(3, txtPhone.getText().trim());
            ps.setString(4, cmbGender.getSelectedItem().toString());
            ps.setString(5, txtDepartment.getText().trim());
            ps.setString(6, txtDesignation.getText().trim());
            ps.setDouble(7, Double.parseDouble(txtSalary.getText().trim()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Employee added successfully!"
            );

            clearFields();
            loadEmployees();

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add employee: " + ex.getMessage()
            );
        }
    }
// Display all employees
    private void loadEmployees() {

        tableModel.setRowCount(0);

        String sql = "SELECT * FROM employees ORDER BY employee_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            int count = 0;

            while (rs.next()) {

                Object[] row = {
                        rs.getInt("employee_id"),
                        rs.getString("employee_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("gender"),
                        rs.getString("department"),
                        rs.getString("designation"),
                        rs.getDouble("salary"),
                        rs.getDate("joining_date")
                };

                tableModel.addRow(row);
                count++;
            }

            lblTotal.setText("Total Employees: " + count);

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load employees: " + ex.getMessage()
            );
        }
    }

    // Search employee by ID or name
    private void searchEmployee() {

        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadEmployees();
            return;
        }

        tableModel.setRowCount(0);

        String sql = "SELECT * FROM employees "
                + "WHERE employee_name LIKE ? "
                + "OR CAST(employee_id AS CHAR) LIKE ? "
                + "ORDER BY employee_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                int count = 0;

                while (rs.next()) {

                    Object[] row = {
                            rs.getInt("employee_id"),
                            rs.getString("employee_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("gender"),
                            rs.getString("department"),
                            rs.getString("designation"),
                            rs.getDouble("salary"),
                            rs.getDate("joining_date")
                    };

                    tableModel.addRow(row);
                    count++;
                }

                lblTotal.setText("Search Results: " + count);
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Search failed: " + ex.getMessage()
            );
        }
    }

    // Fill form when selecting a table row
    private void fillForm() {

        int selectedRow = employeeTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        txtId.setText(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        txtName.setText(
                tableModel.getValueAt(selectedRow, 1).toString()
        );

        txtEmail.setText(
                tableModel.getValueAt(selectedRow, 2).toString()
        );

        txtPhone.setText(
                tableModel.getValueAt(selectedRow, 3).toString()
        );

        cmbGender.setSelectedItem(
                tableModel.getValueAt(selectedRow, 4).toString()
        );

        txtDepartment.setText(
                tableModel.getValueAt(selectedRow, 5).toString()
        );

        txtDesignation.setText(
                tableModel.getValueAt(selectedRow, 6).toString()
        );

        txtSalary.setText(
                tableModel.getValueAt(selectedRow, 7).toString()
        );
    }

    // Update employee
    private void updateEmployee() {

        if (txtId.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee from the table."
            );

            return;
        }

        if (!validateForm()) {
            return;
        }

        String sql = "UPDATE employees SET "
                + "employee_name=?, email=?, phone=?, gender=?, "
                + "department=?, designation=?, salary=? "
                + "WHERE employee_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtEmail.getText().trim());
            ps.setString(3, txtPhone.getText().trim());
            ps.setString(4, cmbGender.getSelectedItem().toString());
            ps.setString(5, txtDepartment.getText().trim());
            ps.setString(6, txtDesignation.getText().trim());
            ps.setDouble(7, Double.parseDouble(txtSalary.getText().trim()));
            ps.setInt(8, Integer.parseInt(txtId.getText()));

            int result = ps.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee updated successfully!"
                );

                clearFields();
                loadEmployees();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee record not found."
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update employee: " + ex.getMessage()
            );
        }
    }
// Delete employee
    private void deleteEmployee() {

        if (txtId.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee to delete."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this employee?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM employees WHERE employee_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(txtId.getText()));

            int result = ps.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee deleted successfully!"
                );

                clearFields();
                loadEmployees();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee record not found."
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete employee: " + ex.getMessage()
            );
        }
    }

    // Clear form fields
    private void clearFields() {

        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtDepartment.setText("");
        txtDesignation.setText("");
        txtSalary.setText("");

        cmbGender.setSelectedIndex(0);

        employeeTable.clearSelection();
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new EmployeeManagementUI();
        });
    }
}