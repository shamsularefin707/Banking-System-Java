public class FDR extends Account implements Taxable {
    private double interestRate;
    private int tenure;
    private int yearsPassed;
    private double taxRate = 8.0;

    public FDR(String name, String accountNumber, double balance, double interestRate, int tenure) {
        super(name, accountNumber, balance);
        this.interestRate = interestRate;
        this.tenure = tenure;
        this.yearsPassed = 0;
    }
    // Add these to FDR.java
    public double getInterestRate() {
        return this.interestRate;
    }

    public int getTenure() {
        return this.tenure;
    }

    public int getYearsPassed() {
        return this.yearsPassed;
    }

    public void setYearsPassed(int yearsPassed) {
        this.yearsPassed = yearsPassed;
    }
    @Override
    public double getTaxRate() {
        return this.taxRate;
    }

    @Override
    public void calculateInterest() {
        if (yearsPassed >= tenure) {
            System.out.println("FDR " + getAccountNumber() + " has already completed its tenure. No new interest added.");
            return;
        }

        double initialBalance = getBalance();
        double finalBalance = initialBalance * (1 + (interestRate / 100));
        double interestForThisYear = finalBalance - initialBalance;
        yearsPassed++;

        System.out.println("FDR Processing (Year " + yearsPassed + "/" + tenure + "):");
        System.out.println("The interest added to " + getAccountNumber() + " is: $" + interestForThisYear);
        deposit(interestForThisYear);

        if (yearsPassed == tenure) {
            System.out.println("-> Notice: FDR " + getAccountNumber() + " has officially reached full maturity.");
        }
    }

    @Override
    public void withdrawal(double amount) {
        System.out.println("Error: Money cannot be withdrawn from FDR Account.");
    }

    @Override
    public void applyTax() {

        double taxAmount = getBalance() * (getTaxRate() / 100);
        System.out.println("Applying " + getTaxRate() + "% tax to FDR Account " + getAccountNumber() + ": -$" + taxAmount);
        deposit(-taxAmount);
    }
}
