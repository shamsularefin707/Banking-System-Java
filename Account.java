public abstract class Account {
    private String accountNumber;
    private String name;
    private double balance;
    private String phoneNumber = "N/A";
    private String nidNumber = "N/A";

    public Account(String name, String accountNumber, double balance) {
        this.name = name;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getName() {
        return name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
        System.out.println(accountNumber + " (" + name + ") deposited: $" + amount);
    }

    public abstract void calculateInterest();

    public void withdrawal(double amount) {
        balance -= amount;
        System.out.println(accountNumber + " (" + name + ") withdrawn: $" + amount);
    }

    public void display() {
        System.out.println("Owner: " + name + " | Account: " + accountNumber + " | Balance: $" + balance);
    }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phone) { this.phoneNumber = phone; }
    public String getNidNumber() { return nidNumber; }
    public void setNidNumber(String nid) { this.nidNumber = nid; }

    // Add this method inside Account.java
    public void logTransaction(String type, double amount) {
        try (java.io.FileWriter fw = new java.io.FileWriter("bank_history.csv", true);
             java.io.PrintWriter out = new java.io.PrintWriter(fw)) {
            // Format: AccountNumber,OwnerName,TransactionType,Amount,Timestamp
            out.println(String.format("%s,%s,%s,%.2f,%s",
                    getAccountNumber(), getName(), type, amount, java.time.LocalDateTime.now()));
        } catch (java.io.IOException e) {
            System.err.println("Error logging history: " + e.getMessage());
        }
    }
}

