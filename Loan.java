public class Loan extends Account implements Taxable {
    private double interestRate;
    private boolean processingInternalTransaction = false;
    private double taxRate = 0.0;

    public Loan(String name, String accountNumber, double loanAmount, double interestRate) {
        super(name, accountNumber, -loanAmount);
        this.interestRate = interestRate;
    }
    // Add this to Loan.java
    public double getInterestRate() {
        return this.interestRate;
    }
    @Override
    public double getTaxRate() {
        return this.taxRate;
    }

    @Override
    public void deposit(double amount) {
        if (processingInternalTransaction || getBalance() >= 0) {
            super.deposit(amount);
        } else {
            System.out.println("Deposit rejected: Loan installment must be fully paid first.");
        }
    }

    @Override
    public void calculateInterest() {
        double interest = Math.abs(getBalance()) * (interestRate / 100);
        System.out.println("The Loan interest added to debt is: $" + interest);

        processingInternalTransaction = true;
        deposit(-interest);
        processingInternalTransaction = false;
    }

    @Override
    public void withdrawal(double amount) {
        System.out.println("Error: Cannot withdraw money from Loan Account.");
    }

    @Override
    public void applyTax() {
        if (getTaxRate() == 0.0) {
            System.out.println("Loan Account " + getAccountNumber() + " is exempt/devoid of taxes.");
        } else {

            double taxAmount = Math.abs(getBalance()) * (getTaxRate() / 100);
            System.out.println("Applying " + getTaxRate() + "% processing fee to Loan " + getAccountNumber() + ": +$" + taxAmount);

            processingInternalTransaction = true;
            deposit(-taxAmount);
            processingInternalTransaction = false;
        }
    }
}