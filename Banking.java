import java.sql.*;
import java.util.*;

class BankAccount {
    private String accountNumber;
    private String accountHolder;
    private double balance;

    public BankAccount(String accountNumber, String accountHolder, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("Deposit successful. Current balance: " + balance);
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    public void withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            System.out.println("Withdrawal successful. Current balance: " + balance);
        } else {
            System.out.println("Insufficient balance or invalid amount.");
        }
    }

    public void displayAccount() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Account Holder: " + accountHolder);
        System.out.println("Balance: " + balance);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return accountHolder; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}

public class Banking{
    private static final String URL = "jdbc:mysql://localhost:3306/bankdb";
    private static final String USER = "root"; 
    private static final String PASS = "Ashutosh@2025"; 
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            do {
                System.out.println("\n=== Banking System Menu ===");
                System.out.println("1. Create Account");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. View Account");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1 -> createAccount(conn);
                    case 2 -> depositMoney(conn);
                    case 3 -> withdrawMoney(conn);
                    case 4 -> viewAccount(conn);
                    case 5 -> System.out.println("Thank you for using Banking System.");
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } while (choice != 5);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createAccount(Connection conn) throws SQLException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine();
        if (accountExists(conn, accNum)) {
            System.out.println("Account already exists!");
            return;
        }
        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Initial Deposit: ");
        double deposit = sc.nextDouble();

        String sql = "INSERT INTO accounts (account_number, account_holder, balance) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNum);
            pstmt.setString(2, name);
            pstmt.setDouble(3, deposit);
            pstmt.executeUpdate();
            System.out.println("Account created successfully!");
        }
    }

    private static void depositMoney(Connection conn) throws SQLException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine();
        if (!accountExists(conn, accNum)) {
            System.out.println("Account not found!");
            return;
        }
        System.out.print("Enter Deposit Amount: ");
        double amount = sc.nextDouble();

        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, amount);
            pstmt.setString(2, accNum);
            pstmt.executeUpdate();
            System.out.println("Deposit successful!");
        }
    }

    private static void withdrawMoney(Connection conn) throws SQLException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine();
        if (!accountExists(conn, accNum)) {
            System.out.println("Account not found!");
            return;
        }
        System.out.print("Enter Withdrawal Amount: ");
        double amount = sc.nextDouble();

        double balance = getBalance(conn, accNum);
        if (amount > balance) {
            System.out.println("Insufficient balance!");
            return;
        }

        String sql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, amount);
            pstmt.setString(2, accNum);
            pstmt.executeUpdate();
            System.out.println("Withdrawal successful!");
        }
    }

    private static void viewAccount(Connection conn) throws SQLException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine();

        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNum);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                BankAccount account = new BankAccount(
                        rs.getString("account_number"),
                        rs.getString("account_holder"),
                        rs.getDouble("balance")
                );
                account.displayAccount();
            } else {
                System.out.println("Account not found!");
            }
        }
    }

    private static boolean accountExists(Connection conn, String accNum) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNum);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        }
    }

    private static double getBalance(Connection conn, String accNum) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNum);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("balance");
            }
        }
        return 0;
    }
}
