import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//database support

public class DBHelper {
    //variable(db_url)
    //encapsulation(keeping DB connection details private)
    // Using H2 Database - pure Java, no native libraries required
    private static final String DB_URL = "jdbc:h2:./bank;MODE=MySQL"; 

    public DBHelper() {
        initDB();
    }

    
    public void initDB() {
        
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Customers table(id, name, pin)
            stmt.execute("CREATE TABLE IF NOT EXISTS customers ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(255) NOT NULL,"
                    + "pin INT NOT NULL"
                    + ");");

            // Accounts table(id, customer_id, type, balance)
            stmt.execute("CREATE TABLE IF NOT EXISTS accounts ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "customer_id INT NOT NULL,"
                    + "type VARCHAR(50) NOT NULL,"
                    + "balance DOUBLE NOT NULL DEFAULT 0,"
                    + "FOREIGN KEY(customer_id) REFERENCES customers(id)"
                    + ");");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }
    }

    
    private Connection getConnection() throws SQLException {
        
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("H2 Driver not found: " + e.getMessage());
        }
        return DriverManager.getConnection(DB_URL, "sa", "");
    }

    
    public int createCustomer(String name, int pin) {
        //method(inserts customer row and returns generated id)
        //error handling(sql exception caught and logged)
        String sql = "INSERT INTO customers(name, pin) VALUES(?,?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, pin);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error creating customer: " + e.getMessage());
        }
        return -1;
    }

    // method to create account
    public int createAccount(int customerId, String type, double initialBalance) {
        
        String sql = "INSERT INTO accounts(customer_id, type, balance) VALUES(?,?,?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setString(2, type);
            ps.setDouble(3, initialBalance);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }

         //error handling(sql exception caught and logged)
        } catch (SQLException e) {
            System.err.println("Error creating account: " + e.getMessage());
        }
        return -1;
    }

    
    public Account getAccount(int accountId) {
        //method(retrieves account by id and returns Account object)
        String sql = "SELECT id, customer_id, type, balance FROM accounts WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(rs.getInt("id"), rs.getInt("customer_id"), rs.getString("type"), rs.getDouble("balance"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching account: " + e.getMessage());
        }
        return null;
    }

    
    public Integer getCustomerPinByAccount(int accountId) {
        String sql = "SELECT c.pin FROM customers c JOIN accounts a ON c.id = a.customer_id WHERE a.id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("pin");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching PIN: " + e.getMessage());
        }
        return null;
    }

    //method to get customer PIN by customer ID
    public int getCustomerPin(int customerId) {
        String sql = "SELECT pin FROM customers WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("pin");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customer PIN: " + e.getMessage());
        }
        return -1;
    }

    //method to get account by customer name and PIN
    public Account getAccountByCustomerNameAndPin(String name, int pin) {
        String sql = "SELECT a.id, a.customer_id, a.type, a.balance FROM accounts a JOIN customers c ON a.customer_id = c.id WHERE c.name = ? AND c.pin = ? LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, pin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(rs.getInt("id"), rs.getInt("customer_id"), rs.getString("type"), rs.getDouble("balance"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching account by name+PIN: " + e.getMessage());
        }
        return null;
    }

    //method to update account balance
    public boolean updateAccountBalance(int accountId, double newBalance) {
        
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setInt(2, accountId);
            int updated = ps.executeUpdate();
            return updated == 1;

        //error handling(sql exception caught and logged)
        } catch (SQLException e) {
            System.err.println("Error updating balance: " + e.getMessage());
        }
        return false;
    }

    // List all accounts 
    public List<Account> listAccounts() {
        //method(returns a list of Account objects from the DB)
        List<Account> list = new ArrayList<>();
        String sql = "SELECT id, customer_id, type, balance FROM accounts";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Account(rs.getInt("id"), rs.getInt("customer_id"), rs.getString("type"), rs.getDouble("balance")));
            }
        } catch (SQLException e) {
            System.err.println("Error listing accounts: " + e.getMessage());
        }
        return list;
    }
}
