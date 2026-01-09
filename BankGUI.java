import javax.swing.*;
import java.awt.*;

public class BankGUI extends JFrame {
    private static final DBHelper db = new DBHelper();
    private CardLayout cards = new CardLayout();
    private JPanel main = new JPanel(cards);
    private Account account;
    private String customerName;
    private JLabel balanceLabel, customerLabel, accountIdLabel;
    
    public BankGUI() {
        setTitle("Bank ATM System");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        main.add(welcomePanel(), "welcome");
        main.add(createAccountPanel(), "create");
        main.add(loginPanel(), "login");
        main.add(accountPanel(), "account");
        
        add(main);
        cards.show(main, "welcome");
    }
    
    private JPanel welcomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(240, 248, 255));
        p.add(header("Bank ATM System", new Color(70, 130, 180)), BorderLayout.NORTH);
        
        JPanel btns = new JPanel();
        btns.setLayout(new BoxLayout(btns, BoxLayout.Y_AXIS));
        btns.setBackground(new Color(240, 248, 255));
        btns.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        
        addBtn(btns, "Create New Account", new Color(46, 139, 87), e -> cards.show(main, "create"));
        addBtn(btns, "Login to Account", new Color(70, 130, 180), e -> cards.show(main, "login"));
        addBtn(btns, "Exit", new Color(178, 34, 34), e -> System.exit(0));
        
        p.add(btns, BorderLayout.CENTER);
        return p;
    }
    
    private JPanel createAccountPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.add(header("Create New Account", new Color(46, 139, 87)), BorderLayout.NORTH);
        
        JTextField name = new JTextField(20);
        JPasswordField pin = new JPasswordField(20);
        JComboBox<String> type = new JComboBox<>(new String[]{"checking", "savings"});
        JTextField deposit = new JTextField(20);
        
        JPanel form = formPanel(
            "Customer Name:", name,
            "PIN (4 digits):", pin,
            "Account Type:", type,
            "Initial Deposit:", deposit
        );
        
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btns.setBackground(Color.WHITE);
        btns.add(btnSmall("Create Account", new Color(46, 139, 87), e -> {
            try {
                String n = name.getText().trim();
                if (n.isEmpty()) throw new Exception("Name cannot be empty!");
                int pn = Integer.parseInt(new String(pin.getPassword()).trim());
                if (pn < 0) throw new Exception("Invalid PIN!");
                double d = Double.parseDouble(deposit.getText().trim());
                if (d < 0) throw new Exception("Invalid deposit!");
                
                int cid = db.createCustomer(n, pn);
                int aid = db.createAccount(cid, (String)type.getSelectedItem(), d);
                if (cid == -1 || aid == -1) throw new Exception("Failed to create account!");
                
                boolean login = JOptionPane.showConfirmDialog(this, 
                    "Account created! ID: " + aid + "\n\nLogin now?", 
                    "Success", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
                
                clearFields(name, pin, deposit);
                type.setSelectedIndex(0);
                cards.show(main, login ? "login" : "welcome");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }));
        btns.add(btnSmall("Back", new Color(128, 128, 128), e -> {
            clearFields(name, pin, deposit);
            type.setSelectedIndex(0);
            cards.show(main, "welcome");
        }));
        
        p.add(form, BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }
    
    private JPanel loginPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.add(header("Login to Your Account", new Color(70, 130, 180)), BorderLayout.NORTH);
        
        JTextField name = new JTextField(20);
        JPasswordField pin = new JPasswordField(20);
        JPanel form = formPanel("Customer Name:", name, "PIN:", pin);
        
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btns.setBackground(Color.WHITE);
        btns.add(btnSmall("Login", new Color(70, 130, 180), e -> {
            try {
                String n = name.getText().trim();
                if (n.isEmpty()) throw new Exception("Name cannot be empty!");
                int pn = Integer.parseInt(new String(pin.getPassword()).trim());
                
                account = db.getAccountByCustomerNameAndPin(n, pn);
                if (account == null) {
                    int choice = JOptionPane.showConfirmDialog(this, 
                        "Account not found!\n\nGo back to home?", 
                        "Login Failed", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.ERROR_MESSAGE);
                    if (choice == JOptionPane.YES_OPTION) {
                        clearFields(name, pin);
                        cards.show(main, "welcome");
                    }
                    return;
                }
                
                customerName = n;
                updateDisplay();
                clearFields(name, pin);
                cards.show(main, "account");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }));
        btns.add(btnSmall("Back", new Color(128, 128, 128), e -> { clearFields(name, pin); cards.show(main, "welcome"); }));
        
        p.add(form, BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }
    
    private JPanel accountPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.add(header("Account Dashboard", new Color(70, 130, 180)), BorderLayout.NORTH);
        
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(new Color(240, 248, 255));
        info.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        customerLabel = new JLabel();
        customerLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        customerLabel.setAlignmentX(CENTER_ALIGNMENT);
        
        accountIdLabel = new JLabel();
        accountIdLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        accountIdLabel.setAlignmentX(CENTER_ALIGNMENT);
        
        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 28));
        balanceLabel.setForeground(new Color(46, 139, 87));
        balanceLabel.setAlignmentX(CENTER_ALIGNMENT);
        
        info.add(customerLabel);
        info.add(Box.createRigidArea(new Dimension(0, 10)));
        info.add(accountIdLabel);
        info.add(Box.createRigidArea(new Dimension(0, 20)));
        info.add(balanceLabel);
        
        JPanel btns = new JPanel();
        btns.setLayout(new BoxLayout(btns, BoxLayout.Y_AXIS));
        btns.setBackground(Color.WHITE);
        btns.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        
        addBtn(btns, "View Balance Details", new Color(70, 130, 180), e -> viewBalance());
        addBtn(btns, "Deposit Money", new Color(46, 139, 87), e -> deposit());
        addBtn(btns, "Withdraw Money", new Color(255, 140, 0), e -> withdraw());
        addBtn(btns, "Refresh Balance", new Color(100, 149, 237), e -> refresh());
        addBtn(btns, "Logout", new Color(178, 34, 34), e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                account = null;
                customerName = null;
                cards.show(main, "welcome");
            }
        });
        
        p.add(info, BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }
    
    private void updateDisplay() {
        customerLabel.setText("Welcome, " + customerName + "!");
        accountIdLabel.setText("Account #" + account.getId() + " (" + account.getType() + ")");
        balanceLabel.setText(String.format("Balance: $%.2f", account.getBalance()));
    }
    
    private void refresh() {
        Account a = db.getAccountByCustomerNameAndPin(customerName, db.getCustomerPin(account.getCustomerId()));
        if (a != null) {
            account = a;
            updateDisplay();
            JOptionPane.showMessageDialog(this, "Balance refreshed!", "Updated", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void viewBalance() {
        refresh();
        JOptionPane.showMessageDialog(this, String.format(
            "Account Details:\n\nCustomer: %s\nAccount ID: %d\nType: %s\nBalance: $%.2f",
            customerName, account.getId(), account.getType(), account.getBalance()
        ), "Balance", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void deposit() {
        transaction("Deposit", "Enter amount to deposit:", amt -> {
            account.deposit(amt);
            db.updateAccountBalance(account.getId(), account.getBalance());
            updateDisplay();
            JOptionPane.showMessageDialog(this, String.format("Deposited $%.2f!", amt), "Success", JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    private void withdraw() {
        transaction("Withdraw", "Enter amount to withdraw:", amt -> {
            account.withdraw(amt);
            db.updateAccountBalance(account.getId(), account.getBalance());
            updateDisplay();
            JOptionPane.showMessageDialog(this, String.format("Withdrew $%.2f!", amt), "Success", JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    private void transaction(String title, String prompt, TransactionHandler handler) {
        String input = JOptionPane.showInputDialog(this, prompt, title, JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            handler.handle(Double.parseDouble(input.trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    interface TransactionHandler { void handle(double amount) throws Exception; }
    
    private JPanel header(String text, Color bg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 24));
        l.setForeground(Color.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        p.add(l);
        return p;
    }
    
    private JPanel formPanel(Object... items) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < items.length; i += 2) {
            c.gridx = 0; c.gridy = i / 2;
            p.add(new JLabel((String)items[i]), c);
            c.gridx = 1;
            p.add((Component)items[i + 1], c);
        }
        return p;
    }
    
    private JButton btn(String text, Color color, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 16));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(300, 50));
        b.setMaximumSize(new Dimension(300, 50));
        b.setAlignmentX(CENTER_ALIGNMENT);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(color.brighter()); }
            public void mouseExited(java.awt.event.MouseEvent e) { b.setBackground(color); }
        });
        return b;
    }
    
    private JButton btnSmall(String text, Color color, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(180, 45));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(color.brighter()); }
            public void mouseExited(java.awt.event.MouseEvent e) { b.setBackground(color); }
        });
        return b;
    }
    
    private void addBtn(JPanel p, String text, Color color, java.awt.event.ActionListener action) {
        p.add(btn(text, color, action));
        p.add(Box.createRigidArea(new Dimension(0, 15)));
    }
    
    private void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankGUI().setVisible(true));
    }
}
