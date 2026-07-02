public class SavingsAccount extends Account implements Taxable {
    private double interestRate;
    private double taxRate = 5.0; // Default 5% rate field

    public SavingsAccount(String name, String accountNumber, double balance, double interestRate) {
        super(name, accountNumber, balance);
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
    public void calculateInterest() {
        double interest = getBalance() * (interestRate / 100);
        System.out.println("The interest added to " + getAccountNumber() + " is: $" + interest);
        deposit(interest);
    }

    @Override
    public void applyTax() {

        double taxAmount = getBalance() * (getTaxRate() / 100);
        System.out.println("Applying " + getTaxRate() + "% tax to Savings Account " + getAccountNumber() + ": -$" + taxAmount);
        deposit(-taxAmount);
    }
}