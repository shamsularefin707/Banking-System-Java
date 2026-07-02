import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class BankingSystemGUI extends JFrame {
    private static ArrayList<Account> accounts;
    private static int fdrCount = 1, savCount = 1, loaCount = 1;

    // Strict Evaluation Input Constraints Configuration Rules
    private static final String NAME_REGEX = "^[a-zA-Z\\s]{2,30}$";
    private static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{6,}$";
    private static final String PHONE_REGEX = "^01[0-9]{9}$";
    private static final String NID_REGEX = "^([0-9]{10}|[0-9]{13}|[0-9]{17})$";

    // Reusable UI Palette Constants
    private static final Color PRIMARY_NAVY = new Color(30, 41, 59);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color BG_LIGHT = new Color(248, 250, 252);

    public BankingSystemGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        accounts = AccountStorage.loadAccounts();
        updateCounters();
        showWelcomeDashboardPortal();
    }

    private void updateCounters() {
        for (Account a : accounts) {
            try {
                int num = Integer.parseInt(a.getAccountNumber().split("-")[1]);
                if (a instanceof FDR && num >= fdrCount) fdrCount = num + 1;
                if (a instanceof SavingsAccount && num >= savCount) savCount = num + 1;
                if (a instanceof Loan && num >= loaCount) loaCount = num + 1;
            } catch (Exception e) {}
        }
    }

    private static void writeToLogFile(String accNum, String clientName, String type, double amount) {
        try (FileWriter fw = new FileWriter("bank_history.csv", true);
             PrintWriter out = new PrintWriter(fw)) {
            out.println(String.format("%s,%s,%s,%.2f,%s",
                    accNum, clientName, type, amount, java.time.LocalDateTime.now().toString().replace('T', ' ').substring(0, 19)));
        } catch (IOException e) {
            System.err.println("Failed compiling transaction activity ledger entry sequence.");
        }
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(190, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // --- WELCOME LANDING SCREEN ---
    private void showWelcomeDashboardPortal() {
        setTitle("XYZ Bank Terminal Network");
        setSize(480, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(BG_LIGHT);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setBackground(BG_LIGHT);
        JLabel lblWelcome = new JLabel("XYZ Capital Management System", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(PRIMARY_NAVY);
        JLabel lblSubText = new JLabel("Select an access channel to manage your institutional assets", SwingConstants.CENTER);
        lblSubText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubText.setForeground(Color.GRAY);
        headerPanel.add(lblWelcome);
        headerPanel.add(lblSubText);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        actionPanel.setBackground(BG_LIGHT);
        actionPanel.setPreferredSize(new Dimension(300, 160));

        JButton btnClientMode = new JButton("Login to Personal Vault");
        JButton btnRegisterMode = new JButton("Enroll New Client Profile");
        JButton btnAdminMode = new JButton("Administrative Console");

        styleButton(btnClientMode, ACCENT_BLUE, Color.WHITE);
        styleButton(btnRegisterMode, new Color(71, 85, 105), Color.WHITE);
        styleButton(btnAdminMode, PRIMARY_NAVY, Color.WHITE);

        actionPanel.add(btnClientMode);
        actionPanel.add(btnRegisterMode);
        actionPanel.add(btnAdminMode);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(actionPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);

        btnAdminMode.addActionListener(e -> { getContentPane().removeAll(); initializeUnifiedSignLayer("Admin"); });
        btnClientMode.addActionListener(e -> { getContentPane().removeAll(); initializeUnifiedSignLayer("Client"); });
        btnRegisterMode.addActionListener(e -> { getContentPane().removeAll(); initializeClientRegistrationLayer(); });
    }

    // --- ROLE LOGIN LAYER ---
    private void initializeUnifiedSignLayer(String definedRole) {
        setTitle("XYZ Bank - Safe Identity Sign In");
        setSize(560, 440);
        setLocationRelativeTo(null);

        JPanel container = new JPanel(new BorderLayout(10, 15));
        container.setBorder(new EmptyBorder(25, 35, 25, 35));
        container.setBackground(BG_LIGHT);

        JLabel lblHeader = new JLabel("Channel Authentication: " + definedRole, SwingConstants.LEFT);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(PRIMARY_NAVY);
        container.add(lblHeader, BorderLayout.NORTH);

        JPanel fieldsMatrix = new JPanel(new GridLayout(2, 1, 10, 15));
        fieldsMatrix.setBackground(BG_LIGHT);

        // Username Panel Card
        JPanel uPanel = new JPanel(new BorderLayout(5, 5));
        uPanel.setBackground(BG_LIGHT);
        uPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), " Full Username / Title Name ", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 11), ACCENT_BLUE));
        JTextField txtUser = new JTextField();
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUser.setBorder(new EmptyBorder(5, 8, 5, 8));
        JLabel uc = new JLabel("  Constraints: Letters & spaces only (2-30 chars)", SwingConstants.LEFT);
        uc.setFont(new Font("Segoe UI", Font.ITALIC, 11)); uc.setForeground(Color.GRAY);
        uPanel.add(txtUser, BorderLayout.CENTER);
        uPanel.add(uc, BorderLayout.SOUTH);

        // Password Panel Card
        JPanel pPanel = new JPanel(new BorderLayout(5, 5));
        pPanel.setBackground(BG_LIGHT);
        pPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), " Cryptographic Access Password ", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 11), ACCENT_BLUE));
        JPasswordField txtPass = new JPasswordField();
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPass.setBorder(new EmptyBorder(5, 8, 5, 8));
        JLabel pc = new JLabel("  Requires: Uppercase, lowercase, numeric value, and structural symbol", SwingConstants.LEFT);
        pc.setFont(new Font("Segoe UI", Font.ITALIC, 11)); pc.setForeground(Color.GRAY);
        pPanel.add(txtPass, BorderLayout.CENTER);
        pPanel.add(pc, BorderLayout.SOUTH);

        fieldsMatrix.add(uPanel);
        fieldsMatrix.add(pPanel);
        container.add(fieldsMatrix, BorderLayout.CENTER);

        JPanel footerActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footerActionPanel.setBackground(BG_LIGHT);
        JButton btnReturnHome = new JButton("Cancel");
        JButton btnLoginSubmit = new JButton("Verify Credentials");
        styleButton(btnReturnHome, new Color(226, 232, 240), TEXT_DARK);
        styleButton(btnLoginSubmit, ACCENT_BLUE, Color.WHITE);
        btnReturnHome.setPreferredSize(new Dimension(120, 35));
        btnLoginSubmit.setPreferredSize(new Dimension(160, 35));
        footerActionPanel.add(btnReturnHome);
        footerActionPanel.add(btnLoginSubmit);
        container.add(footerActionPanel, BorderLayout.SOUTH);

        add(container);
        validate(); repaint();

        btnReturnHome.addActionListener(e -> { getContentPane().removeAll(); showWelcomeDashboardPortal(); });
        btnLoginSubmit.addActionListener(e -> {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());

            if (definedRole.equals("Admin")) {
                if ((user.equals("Admin1") && pass.equals("Bank123")) || (user.equals("Admin2") && pass.equals("Bank1234"))) {
                    dispose(); showAdminDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Access Denied: Invalid Administrative Credentials.", "Auth Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }

            if (!Pattern.matches(NAME_REGEX, user) || !Pattern.matches(PASSWORD_REGEX, pass)) {
                JOptionPane.showMessageDialog(this, "Complexity or dynamic lookup constraints mismatch rule parsing specifications.", "Profile Inactive", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean matched = false;
            for (Account acc : accounts) {
                if (acc.getName().equalsIgnoreCase(user)) {
                    matched = true; dispose(); showClientDashboard(user); break;
                }
            }
            if (!matched) JOptionPane.showMessageDialog(this, "No verified institutional balance ledger profiles match this description.", "Not Found", JOptionPane.ERROR_MESSAGE);
        });
    }

    // --- CLIENT REGISTRATION SYSTEM ---
    private void initializeClientRegistrationLayer() {
        setTitle("XYZ Bank - Base Vault Provisioner");
        setSize(560, 580);
        setLocationRelativeTo(null);

        JPanel mainFormPanel = new JPanel(new BorderLayout(10, 15));
        mainFormPanel.setBorder(new EmptyBorder(25, 35, 25, 35));
        mainFormPanel.setBackground(BG_LIGHT);

        JLabel title = new JLabel("Enroll Master Core Account Profile", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(PRIMARY_NAVY);
        mainFormPanel.add(title, BorderLayout.NORTH);

        JPanel inputsGrid = new JPanel(new GridLayout(5, 1, 0, 12));
        inputsGrid.setBackground(BG_LIGHT);

        JTextField txtSUser = createStyledField(" Full Name Holder (Alphabetic String Only) ");
        JPasswordField txtSPass = createStyledPasswordField(" Structural Access Password ");
        JPasswordField txtSConfirmPass = createStyledPasswordField(" Verify Matching Access Password String ");
        JTextField txtPhone = createStyledField(" Primary Mobile Contact Vector (11-Digit Standard String) ");
        JTextField txtNid = createStyledField(" National ID Matrix Registration Certificate (10/13/17 Digits) ");

        inputsGrid.add(txtSUser); inputsGrid.add(txtSPass); inputsGrid.add(txtSConfirmPass); inputsGrid.add(txtPhone); inputsGrid.add(txtNid);
        mainFormPanel.add(inputsGrid, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footerPanel.setBackground(BG_LIGHT);
        JButton btnCancel = new JButton("Abort Operation");
        JButton btnSubmit = new JButton("Finalize Verification");
        styleButton(btnCancel, new Color(226, 232, 240), TEXT_DARK);
        styleButton(btnSubmit, ACCENT_BLUE, Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(140, 35));
        btnSubmit.setPreferredSize(new Dimension(180, 35));
        footerPanel.add(btnCancel); footerPanel.add(btnSubmit);
        mainFormPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainFormPanel);
        validate(); repaint();

        btnCancel.addActionListener(e -> { getContentPane().removeAll(); showWelcomeDashboardPortal(); });
        btnSubmit.addActionListener(e -> {
            String user = txtSUser.getText().trim();
            String pass = new String(txtSPass.getPassword());
            String confirmPass = new String(txtSConfirmPass.getPassword());
            String phone = txtPhone.getText().trim();
            String nid = txtNid.getText().trim();

            if (!Pattern.matches(NAME_REGEX, user) || !Pattern.matches(PASSWORD_REGEX, pass)) {
                JOptionPane.showMessageDialog(this, "Structural validation parsing execution rule rejection.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!pass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "Password confirmation validation entries do not match identically.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!Pattern.matches(PHONE_REGEX, phone) || !Pattern.matches(NID_REGEX, nid)) {
                JOptionPane.showMessageDialog(this, "Mobile identity line or NID length mismatch sequence metrics constraint failure.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String id = String.format("SAV-%03d", savCount++);
            SavingsAccount newClientAccount = new SavingsAccount(user, id, 500.0, 3.0);
            newClientAccount.setPhoneNumber(phone);
            newClientAccount.setNidNumber(nid);

            accounts.add(newClientAccount);
            AccountStorage.saveAccounts(accounts);
            writeToLogFile(id, user, "Initial Profiling Setup System Deposit Balance Allocation", 500.0);

            JOptionPane.showMessageDialog(this, "Account provisioned inside master cluster metrics data matrix.\nCore Reference Account Assigned: " + id, "Success", JOptionPane.INFORMATION_MESSAGE);
            getContentPane().removeAll(); showWelcomeDashboardPortal();
        });
    }

    private JTextField createStyledField(String borderTitle) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), " " + borderTitle + " ", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 10), ACCENT_BLUE));
        return f;
    }

    private JPasswordField createStyledPasswordField(String borderTitle) {
        JPasswordField f = new JPasswordField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), " " + borderTitle + " ", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 10), ACCENT_BLUE));
        return f;
    }

    private void applyTableFormatting(JTable table) {
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(ACCENT_BLUE);
        table.setGridColor(new Color(241, 245, 249));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JTableHeader head = table.getTableHeader();
        head.setBackground(PRIMARY_NAVY);
        head.setForeground(Color.WHITE);
        head.setFont(new Font("Segoe UI", Font.BOLD, 12));
        head.setPreferredSize(new Dimension(head.getWidth(), 35));
    }

    // --- SCREEN 2: ADMINISTRATIVE DASHBOARD ---
    private void showAdminDashboard() {
        JFrame adminFrame = new JFrame("XYZ Core Network - Administrator Control Panel");
        adminFrame.setSize(1020, 560);
        adminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminFrame.setLocationRelativeTo(null);

        String[] columns = {"Asset Type", "Account Reference ID", "Client Profile Name", "Current Liquid Capital ($)", "Registered Mobile Line", "National NID String"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        applyTableFormatting(table);
        refreshTableData(model, null);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        btnPanel.setBackground(new Color(241, 245, 249));
        JButton btnCreate = new JButton("Provision Secondary Line");
        JButton btnRateAdjust = new JButton("Modify Yield Settings");
        JButton btnProcess = new JButton("Compute Batch Calculations");
        JButton btnDelete = new JButton("Purge System Ledger Entry");
        JButton btnLogout = new JButton("Secure Logout");

        styleButton(btnCreate, ACCENT_BLUE, Color.WHITE);
        styleButton(btnRateAdjust, new Color(71, 85, 105), Color.WHITE);
        styleButton(btnProcess, new Color(16, 185, 129), Color.WHITE);
        styleButton(btnDelete, new Color(239, 68, 68), Color.WHITE);
        styleButton(btnLogout, PRIMARY_NAVY, Color.WHITE);

        btnPanel.add(btnCreate); btnPanel.add(btnRateAdjust); btnPanel.add(btnProcess); btnPanel.add(btnDelete); btnPanel.add(btnLogout);

        adminFrame.add(new JScrollPane(table), BorderLayout.CENTER);
        adminFrame.add(btnPanel, BorderLayout.SOUTH);
        adminFrame.setVisible(true);

        btnCreate.addActionListener(e -> showCreateAccountDialog(adminFrame, model, null));
        btnRateAdjust.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(adminFrame, "Select an account ledger row element before accessing properties adjustment panel.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String selectedAccNum = (String) model.getValueAt(row, 1);
            for (Account acc : accounts) {
                if (acc.getAccountNumber().equals(selectedAccNum)) {
                    showRatesModificationDialog(adminFrame, acc, model); return;
                }
            }
        });

        btnProcess.addActionListener(e -> {
            for (Account acc : accounts) {
                double startingBal = acc.getBalance();
                acc.calculateInterest();
                if (acc instanceof Taxable) ((Taxable) acc).applyTax();
                double endBal = acc.getBalance();
                if (endBal != startingBal) {
                    writeToLogFile(acc.getAccountNumber(), acc.getName(), "Calculations Processing Shift", (endBal - startingBal));
                }
            }
            AccountStorage.saveAccounts(accounts);
            refreshTableData(model, null);
            JOptionPane.showMessageDialog(adminFrame, "Asynchronous network batch calculations computed successfully.", "System Updated", JOptionPane.INFORMATION_MESSAGE);
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String targetAcc = (String) model.getValueAt(row, 1);
                String targetName = (String) model.getValueAt(row, 2);
                if (JOptionPane.showConfirmDialog(adminFrame, "Confirm explicit permanent deletion request for record entry " + targetAcc + "?", "Verify Data Wipe", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    accounts.removeIf(acc -> acc.getAccountNumber().equals(targetAcc));
                    AccountStorage.saveAccounts(accounts);
                    refreshTableData(model, null);
                    writeToLogFile(targetAcc, targetName, "Profile Closed By Core Admin", 0.0);
                }
            } else {
                JOptionPane.showMessageDialog(adminFrame, "Highlight target row data record matrix first.");
            }
        });

        btnLogout.addActionListener(e -> { adminFrame.dispose(); new BankingSystemGUI(); });
    }

    // --- POPUP: RATES MODIFICATION TERMINAL ---
    private void showRatesModificationDialog(JFrame parent, Account targetAccount, DefaultTableModel mainModel) {
        JDialog rateDialog = new JDialog(parent, "Control Terminal Configuration System", true);
        rateDialog.setSize(440, 280);
        rateDialog.setLayout(new GridLayout(5, 2, 10, 10));
        rateDialog.setLocationRelativeTo(parent);
        ((JPanel)rateDialog.getContentPane()).setBorder(new EmptyBorder(15, 20, 15, 20));

        double currentInterest = 0.0, currentTax = 0.0;
        try {
            if (targetAccount instanceof SavingsAccount || targetAccount instanceof FDR || targetAccount instanceof Loan) {
                java.lang.reflect.Field fInt = targetAccount.getClass().getDeclaredField("interestRate");
                fInt.setAccessible(true); currentInterest = fInt.getDouble(targetAccount);
            }
            if (targetAccount instanceof Taxable) {
                currentTax = ((Taxable) targetAccount).getTaxRate();
            }
        } catch(Exception ignored){}

        JTextField txtProtectedBalance = new JTextField(String.valueOf(targetAccount.getBalance()));
        txtProtectedBalance.setEditable(false); txtProtectedBalance.setBackground(new Color(226, 232, 240));
        JTextField txtIntRate = new JTextField(String.valueOf(currentInterest));
        JTextField txtTaxRate = new JTextField(String.valueOf(currentTax));

        if (targetAccount instanceof Loan) { txtTaxRate.setEditable(false); txtTaxRate.setText("0.0 (Exempt)"); }

        rateDialog.add(new JLabel("Profile Target Link:")); rateDialog.add(new JLabel(targetAccount.getName() + " [" + targetAccount.getAccountNumber() + "]"));
        rateDialog.add(new JLabel("Locked Capital Reserve:")); rateDialog.add(txtProtectedBalance);
        rateDialog.add(new JLabel("Yield Component Rate (%):")); rateDialog.add(txtIntRate);
        rateDialog.add(new JLabel("System Processing Fee (%):")); rateDialog.add(txtTaxRate);

        JButton btnApplyChanges = new JButton("Publish State Properties");
        styleButton(btnApplyChanges, ACCENT_BLUE, Color.WHITE);
        rateDialog.add(new JLabel()); rateDialog.add(btnApplyChanges);

        btnApplyChanges.addActionListener(e -> {
            try {
                double newInterest = Double.parseDouble(txtIntRate.getText().trim());
                java.lang.reflect.Field fInt = targetAccount.getClass().getDeclaredField("interestRate");
                fInt.setAccessible(true); fInt.setDouble(targetAccount, newInterest);

                if (targetAccount instanceof Taxable && !(targetAccount instanceof Loan)) {
                    java.lang.reflect.Field fTax = targetAccount.getClass().getDeclaredField("taxRate");
                    fTax.setAccessible(true); fTax.setDouble(targetAccount, Double.parseDouble(txtTaxRate.getText().trim()));
                }

                AccountStorage.saveAccounts(accounts);
                refreshTableData(mainModel, null);
                writeToLogFile(targetAccount.getAccountNumber(), targetAccount.getName(), "Admin Adjusted Interest/Tax Settings Matrix", 0.0);
                rateDialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(rateDialog, "Formatting compilation exception: Ensure numeric values contain standard numbers.", "Format Deviation", JOptionPane.ERROR_MESSAGE);
            }
        });
        rateDialog.setVisible(true);
    }

    // --- SCREEN 3: CLIENT INTERACTION GRID ---
    private void showClientDashboard(String clientName) {
        JFrame clientFrame = new JFrame("XYZ Secure Terminal - Personal Asset Matrix Workspace [" + clientName + "]");
        clientFrame.setSize(980, 520);
        clientFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        clientFrame.setLocationRelativeTo(null);

        String[] columns = {"Asset Type", "Account Reference ID", "Holder Client Name", "Current Liquid Capital ($)", "Registered Mobile Line", "National NID String"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        applyTableFormatting(table);
        refreshTableData(model, clientName);

        JPanel sidePanel = new JPanel(new GridLayout(6, 1, 0, 12));
        sidePanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        sidePanel.setBackground(new Color(241, 245, 249));
        sidePanel.setPreferredSize(new Dimension(240, 500));

        JLabel titleLbl = new JLabel("Safe Vault Dashboard", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(PRIMARY_NAVY);

        JButton btnDeposit = new JButton("Process Liquid Capital Inflow");
        JButton btnWithdraw = new JButton("Authorize Capital Outflow");
        JButton btnLoanFdr = new JButton("Open Sub-Account Segment");
        JButton btnHistory = new JButton("Review Operations Audit Book");
        JButton btnLogout = new JButton("Disconnect Interface Session");

        styleButton(btnDeposit, new Color(16, 185, 129), Color.WHITE);
        styleButton(btnWithdraw, ACCENT_BLUE, Color.WHITE);
        styleButton(btnLoanFdr, new Color(71, 85, 105), Color.WHITE);
        styleButton(btnHistory, PRIMARY_NAVY, Color.WHITE);
        styleButton(btnLogout, new Color(239, 68, 68), Color.WHITE);

        sidePanel.add(titleLbl); sidePanel.add(btnDeposit); sidePanel.add(btnWithdraw); sidePanel.add(btnLoanFdr); sidePanel.add(btnHistory); sidePanel.add(btnLogout);

        clientFrame.add(new JScrollPane(table), BorderLayout.CENTER);
        clientFrame.add(sidePanel, BorderLayout.EAST);
        clientFrame.setVisible(true);

        btnDeposit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String accNum = (String) model.getValueAt(row, 1);
                String amtStr = JOptionPane.showInputDialog(clientFrame, "Enter Deposit Capital Value ($):");
                if (amtStr != null) {
                    try {
                        double amt = Double.parseDouble(amtStr);
                        for (Account a : accounts) {
                            if (a.getAccountNumber().equals(accNum)) {
                                a.deposit(amt); writeToLogFile(accNum, clientName, "Cash Deposit Transaction", amt); break;
                            }
                        }
                        AccountStorage.saveAccounts(accounts); refreshTableData(model, clientName);
                    } catch (Exception ex) { JOptionPane.showMessageDialog(clientFrame, "Invalid processing input format exception rule deviation."); }
                }
            } else { JOptionPane.showMessageDialog(clientFrame, "Please select an row interface cell index entry segment line item first."); }
        });

        btnWithdraw.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String accNum = (String) model.getValueAt(row, 1);
                String type = (String) model.getValueAt(row, 0);
                if (type.equalsIgnoreCase("FDR") || type.equalsIgnoreCase("Loan")) {
                    JOptionPane.showMessageDialog(clientFrame, "Liquid capital withdrawals are prohibited on specialized structural vectors like " + type, "Rejection Rules Contract", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String amtStr = JOptionPane.showInputDialog(clientFrame, "Enter Outflow Withdrawal Amount ($):");
                if (amtStr != null) {
                    try {
                        double amt = Double.parseDouble(amtStr);
                        for (Account a : accounts) {
                            if (a.getAccountNumber().equals(accNum)) {
                                if (a.getBalance() < amt) { JOptionPane.showMessageDialog(clientFrame, "Insufficient assets margin within targeted core baseline account."); return; }
                                a.withdrawal(amt); writeToLogFile(accNum, clientName, "Cash Outflow Withdrawal", amt); break;
                            }
                        }
                        AccountStorage.saveAccounts(accounts); refreshTableData(model, clientName);
                    } catch (Exception ex) { JOptionPane.showMessageDialog(clientFrame, "Parsing deviation formatting configuration rejection."); }
                }
            } else { JOptionPane.showMessageDialog(clientFrame, "Highlight targeted record entity segment cell first."); }
        });

        btnLoanFdr.addActionListener(e -> showCreateAccountDialog(clientFrame, model, clientName));
        btnHistory.addActionListener(e -> showHistoryLogDialog(clientFrame, clientName));
        btnLogout.addActionListener(e -> { clientFrame.dispose(); new BankingSystemGUI(); });
    }

    private void showHistoryLogDialog(JFrame parent, String clientName) {
        JDialog diag = new JDialog(parent, "System Historical Log Registry Audit", true);
        diag.setSize(640, 420);
        diag.setLocationRelativeTo(parent);
        JTextArea area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));

        File file = new File("bank_history.csv");
        if (!file.exists()) {
            area.setText("Zero localized accounting logs detected.");
        } else {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line; boolean entriesPresent = false;
                while ((line = br.readLine()) != null) {
                    String[] items = line.split(",");
                    if (items.length >= 5 && items[1].equalsIgnoreCase(clientName)) {
                        area.append(String.format("[%s] Ref: %s | Action: %-32s | Flow delta: $%s\n", items[4], items[0], items[2], items[3]));
                        entriesPresent = true;
                    }
                }
                if (!entriesPresent) area.setText("Zero operational tracking entities map to profile criteria mapping profile: " + clientName);
            } catch (Exception ex) { area.setText("Data buffer parsing exception tracking network audit operations book."); }
        }
        diag.add(new JScrollPane(area));
        diag.setVisible(true);
    }

    private void refreshTableData(DefaultTableModel model, String scopeClientName) {
        model.setRowCount(0);
        for (Account acc : accounts) {
            if (scopeClientName == null || acc.getName().equalsIgnoreCase(scopeClientName)) {
                model.addRow(new Object[]{
                        acc.getClass().getSimpleName(),
                        acc.getAccountNumber(),
                        acc.getName(),
                        acc.getBalance(),
                        acc.getPhoneNumber(),
                        acc.getNidNumber()
                });
            }
        }
    }

    // --- SUB-DIALOG: CREATE ACCOUNT PROFILE WITH FIXED AUTOMATIC INHERITANCE FLOWS ---
    private void showCreateAccountDialog(JFrame parent, DefaultTableModel model, String forcedClientName) {
        boolean isClientContext = (forcedClientName != null);
        JDialog dialog = new JDialog(parent, "Provision Financial Asset Pipeline Channel", true);
        dialog.setSize(440, 360);
        dialog.setLayout(new GridLayout(6, 2, 8, 12));
        dialog.setLocationRelativeTo(parent);
        ((JPanel)dialog.getContentPane()).setBorder(new EmptyBorder(20, 25, 20, 25));

        JTextField txtName = new JTextField();
        if (isClientContext) { txtName.setText(forcedClientName); txtName.setEditable(false); }
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"FDR Asset Platform", "Savings Core Ledger", "Loan Credit Line"});
        JTextField txtRate = new JTextField("7.5");
        JTextField txtBalance = new JTextField();
        JTextField txtTenure = new JTextField("0");

        if (isClientContext) txtRate.setEditable(false);
        cmbType.addActionListener(e -> {
            if (isClientContext) {
                int index = cmbType.getSelectedIndex();
                if (index == 0) txtRate.setText("7.5");
                else if (index == 1) txtRate.setText("4.0");
                else if (index == 2) txtRate.setText("11.5");
            }
        });

        dialog.add(new JLabel("Holder System Identity Name:")); dialog.add(txtName);
        dialog.add(new JLabel("Product Class Family Type:")); dialog.add(cmbType);
        dialog.add(new JLabel("Assigned Operational Yield (%):")); dialog.add(txtRate);
        dialog.add(new JLabel("Opening Capital Balance Input ($):")); dialog.add(txtBalance);
        dialog.add(new JLabel("Contract Term Horizon Tenure:")); dialog.add(txtTenure);

        JButton btnSubmit = new JButton("Authorize Account Provisioning");
        styleButton(btnSubmit, ACCENT_BLUE, Color.WHITE);
        dialog.add(new JLabel()); dialog.add(btnSubmit);

        btnSubmit.addActionListener(ex -> {
            try {
                String name = txtName.getText().trim();
                int type = cmbType.getSelectedIndex();
                double rate = Double.parseDouble(txtRate.getText());
                double balance = Double.parseDouble(txtBalance.getText());
                String id = "";

                String inheritedPhone = "N/A";
                String inheritedNid = "N/A";

                // DATA RECOVERY SYSTEM: Bypasses legacy layout anomalies ("0", "1", "N/A", null)
                for (Account a : accounts) {
                    if (a.getName().equalsIgnoreCase(name)) {
                        String phone = a.getPhoneNumber();
                        String nid = a.getNidNumber();
                        if (phone != null && !phone.isEmpty() && !phone.equals("N/A") && !phone.equals("0") && !phone.equals("1")) {
                            inheritedPhone = phone;
                            inheritedNid = nid;
                            break;
                        }
                    }
                }

                Account newAcc = null;
                if (type == 0) {
                    id = String.format("FDR-%03d", fdrCount++);
                    newAcc = new FDR(name, id, balance, rate, Integer.parseInt(txtTenure.getText()));
                } else if (type == 1) {
                    id = String.format("SAV-%03d", savCount++);
                    newAcc = new SavingsAccount(name, id, balance, rate);
                } else if (type == 2) {
                    id = String.format("LOA-%03d", loaCount++);
                    newAcc = new Loan(name, id, balance, rate);
                }

                if (newAcc != null) {
                    newAcc.setPhoneNumber(inheritedPhone);
                    newAcc.setNidNumber(inheritedNid);
                    accounts.add(newAcc);
                    writeToLogFile(id, name, "Provisioned Secondary Sub-Account Profile: " + cmbType.getSelectedItem(), balance);
                }

                AccountStorage.saveAccounts(accounts);
                refreshTableData(model, forcedClientName);
                dialog.dispose();
            } catch (Exception err) {
                JOptionPane.showMessageDialog(dialog, "Input validation error: Ensure numeric criteria follow standardized tracking systems.");
            }
        });
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BankingSystemGUI::new);
    }
}