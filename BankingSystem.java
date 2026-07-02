import java.util.ArrayList;
import java.util.Scanner;

public class BankingSystem {
    private static ArrayList<Account> accounts = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);


    private static int fdrCount = 1;
    private static int savCount = 1;
    private static int loaCount = 1;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== BANKING MANAGEMENT SYSTEM ===");
            System.out.println("1. Open a New Account");
            System.out.println("2. View All Accounts");
            System.out.println("3. Run Monthly/Term Interest & Tax Processing");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    createAccountMenu();
                    break;
                case 2:
                    viewAccounts();
                    break;
                case 3:
                    processInterestAndTaxes();
                    break;
                case 4:
                    System.out.println("Exiting Banking System. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option selected. Please try again.");
            }
        }
    }

    private static void createAccountMenu() {
        System.out.print("\nEnter Account Holder's Full Name: ");
        String name = scanner.nextLine();

        System.out.println("--- Select Account Type ---");
        System.out.println("1. Fixed Deposit Receipt (FDR)");
        System.out.println("2. Savings Account");
        System.out.println("3. Loan Account");
        System.out.print("Choice: ");
        int type = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Interest Rate (%): ");
        double rate = scanner.nextDouble();

        switch (type) {
            case 1: // FDR
                System.out.print("Enter Deposit Amount: ");
                double fdrBalance = scanner.nextDouble();
                System.out.print("Enter Maturity Tenure (Years): ");
                int tenure = scanner.nextInt();


                String fdrId = String.format("FDR-%03d", fdrCount++);
                accounts.add(new FDR(name, fdrId, fdrBalance, rate, tenure));
                System.out.println("\nFDR Account created successfully for " + name + " with ID: " + fdrId);
                break;

            case 2: // Savings
                System.out.print("Enter Initial Deposit Balance: ");
                double savBalance = scanner.nextDouble();


                String savId = String.format("SAV-%03d", savCount++);
                accounts.add(new SavingsAccount(name, savId, savBalance, rate));
                System.out.println("\nSavings Account created successfully for " + name + " with ID: " + savId);
                break;

            case 3: // Loan
                System.out.print("Enter Requested Loan Amount: ");
                double loanAmount = scanner.nextDouble();


                String loanId = String.format("LOA-%03d", loaCount++);
                accounts.add(new Loan(name, loanId, loanAmount, rate));
                System.out.println("\nLoan Account created successfully for " + name + " with ID: " + loanId);
                break;

            default:
                System.out.println("Invalid type chosen. Account setup canceled.");
        }
    }

    private static void viewAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("\nNo registered accounts found in the bank database.");
            return;
        }
        System.out.println("\n--- Current Registered Accounts ---");
        for (Account acc : accounts) {
            acc.display();
        }
    }

    private static void processInterestAndTaxes() {
        if (accounts.isEmpty()) {
            System.out.println("\nNo active accounts available to process.");
            return;
        }
        System.out.println("\n--- Executing System Calculations ---");
        for (Account acc : accounts) {
            System.out.println("\nInitial State:");
            acc.display();


            acc.calculateInterest();


            if (acc instanceof Taxable) {
                Taxable taxableAccount = (Taxable) acc;
                taxableAccount.applyTax();
            }

            System.out.println("Updated Final State:");
            acc.display();
            System.out.println("---------------------------------------------");
        }
    }
}