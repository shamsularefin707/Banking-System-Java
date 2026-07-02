public interface Taxable {
    double TAX_RATE = 0.15; // Default reference constant
    void applyTax();
    double getTaxRate();    // Dynamic rate method contract
}