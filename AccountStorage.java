import java.io.*;
import java.util.ArrayList;

public class AccountStorage {
    private static final String FILE_NAME = "bank_accounts.csv";

    public static void saveAccounts(ArrayList<Account> accounts) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Account acc : accounts) {
                String type = acc.getClass().getSimpleName();
                // Fetch Phone and NID properties safely using the fallback defaults if not stored inside custom properties
                String phone = (acc.getPhoneNumber() != null) ? acc.getPhoneNumber() : "N/A";
                String nid = (acc.getNidNumber() != null) ? acc.getNidNumber() : "N/A";

                if (acc instanceof FDR) {
                    FDR fdr = (FDR) acc;
                    writer.println(String.format("FDR,%s,%s,%.2f,%.2f,%d,%d,%s,%s",
                            acc.getName(), acc.getAccountNumber(), acc.getBalance(),
                            fdr.getInterestRate(), fdr.getTenure(), fdr.getYearsPassed(), phone, nid));
                } else if (acc instanceof SavingsAccount) {
                    SavingsAccount sav = (SavingsAccount) acc;
                    writer.println(String.format("SavingsAccount,%s,%s,%.2f,%.2f,0,0,%s,%s",
                            acc.getName(), acc.getAccountNumber(), acc.getBalance(), sav.getInterestRate(), phone, nid));
                } else if (acc instanceof Loan) {
                    Loan loan = (Loan) acc;
                    writer.println(String.format("Loan,%s,%s,%.2f,%.2f,0,0,%s,%s",
                            acc.getName(), acc.getAccountNumber(), Math.abs(acc.getBalance()), loan.getInterestRate(), phone, nid));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving database: " + e.getMessage());
        }
    }

    public static ArrayList<Account> loadAccounts() {
        ArrayList<Account> accounts = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return accounts;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length < 4) continue;

                String type = data[0];
                String name = data[1];
                String accNum = data[2];
                double balance = Double.parseDouble(data[3]);
                double rate = Double.parseDouble(data[4]);

                // Parse out Phone & NID if they exist in historical records
                // Layout: Type,Name,AccNum,Balance,Rate,Field5,Field6,Phone,NID (indices 0-8)
                String phone = (data.length >= 8) ? data[7] : "N/A";
                String nid = (data.length >= 9) ? data[8] : "N/A";

                Account acc = null;
                if (type.equals("FDR")) {
                    int tenure = Integer.parseInt(data[5]);
                    int yearsPassed = Integer.parseInt(data[6]);
                    FDR fdr = new FDR(name, accNum, balance, rate, tenure);
                    fdr.setYearsPassed(yearsPassed);
                    acc = fdr;
                } else if (type.equals("SavingsAccount")) {
                    acc = new SavingsAccount(name, accNum, balance, rate);
                } else if (type.equals("Loan")) {
                    acc = new Loan(name, accNum, balance, rate);
                }

                if (acc != null) {
                    acc.setPhoneNumber(phone);
                    acc.setNidNumber(nid);
                    accounts.add(acc);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading database: " + e.getMessage());
        }
        return accounts;
    }
}