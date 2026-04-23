import java.util.Scanner;

// ─────────────────────────────────────────────
//  Model: one bank account
// ─────────────────────────────────────────────
class Account {

    private final String accountNumber;
    private final String holderName;
    private String pin;
    private double balance;

    // Parallel arrays for transaction history (max 20 entries)
    private final String[] txnDesc   = new String[20];
    private final double[] txnAmount = new double[20];
    private int txnCount = 0;

    Account(String accountNumber, String holderName, String pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.holderName    = holderName;
        this.pin           = pin;
        this.balance       = initialBalance;
        logTransaction("Account opened", initialBalance);
    }

    // ── Getters ──────────────────────────────
    String getAccountNumber() { return accountNumber; }
    String getHolderName()    { return holderName; }
    double getBalance()       { return balance; }

    // ── PIN verification ─────────────────────
    boolean verifyPin(String input) { return pin.equals(input); }

    boolean changePin(String oldPin, String newPin) {
        if (!verifyPin(oldPin)) return false;
        if (newPin.length() != 4 || !newPin.matches("\\d{4}")) return false;
        pin = newPin;
        return true;
    }

    // ── Core operations ───────────────────────
    boolean deposit(double amount) {
        if (amount <= 0) return false;
        balance += amount;
        logTransaction("Deposited", amount);
        return true;
    }

    boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        logTransaction("Withdrew", -amount);
        return true;
    }

    // ── Transaction log ───────────────────────
    private void logTransaction(String desc, double amount) {
        if (txnCount < 20) {
            txnDesc[txnCount]   = desc;
            txnAmount[txnCount] = amount;
            txnCount++;
        }
    }

    void printMiniStatement() {
        System.out.println("\n" + ATMSimulation.THIN_LINE);
        System.out.printf("  Mini Statement — %s%n", holderName);
        System.out.println(ATMSimulation.THIN_LINE);
        System.out.printf("  %-22s  %10s%n", "Description", "Amount (₹)");
        System.out.println(ATMSimulation.THIN_LINE);

        int start = Math.max(0, txnCount - 5);          // last 5 transactions
        for (int i = start; i < txnCount; i++) {
            String sign = (txnAmount[i] >= 0) ? "+" : "";
            System.out.printf("  %-22s  %s%.2f%n",
                txnDesc[i], sign, txnAmount[i]);
        }

        System.out.println(ATMSimulation.THIN_LINE);
        System.out.printf("  %-22s  ₹%.2f%n", "Current Balance", balance);
        System.out.println(ATMSimulation.THIN_LINE);
    }
}

// ─────────────────────────────────────────────
//  ATM Engine
// ─────────────────────────────────────────────
public class ATMSimulation {

    static final String THICK_LINE = "═".repeat(50);
    static final String THIN_LINE  = "─".repeat(50);
    static final int    MAX_PIN_ATTEMPTS = 3;

    private static final Account[] accounts = {
        new Account("ACC001", "Aanya Sharma",  "1234", 45000.00),
        new Account("ACC002", "Rohan Mehta",   "5678", 12500.50),
        new Account("ACC003", "Priya Iyer",    "9012", 78000.00),
        new Account("ACC004", "Vikram Nair",   "3456", 5000.00),
        new Account("ACC005", "Sneha Kapoor",  "7890", 1000000.00),
    };

    private static final Scanner sc = new Scanner(System.in);

    // ── Entry point ───────────────────────────
    public static void main(String[] args) {
        printBanner();
        while (true) {
            Account session = authenticate();
            if (session != null) {
                runSession(session);
            }

            System.out.print("\n  Use ATM again? (yes/no): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("yes")) break;
        }
        printFooter();
    }

    // ── Welcome screen ────────────────────────
    private static void printBanner() {
        System.out.println("\n" + THICK_LINE);
        System.out.println("      ██████╗  ██████╗ ██╗    ██╗ ██████╗ ");
        System.out.println("      ██╔══██╗██╔═══██╗██║    ██║██╔════╝ ");
        System.out.println("      ██████╔╝██║   ██║██║ █╗ ██║██║      ");
        System.out.println("      ██╔══██╗██║   ██║██║███╗██║██║      ");
        System.out.println("      ██║  ██║╚██████╔╝╚███╔███╔╝╚██████╗ ");
        System.out.println("      ╚═╝  ╚═╝ ╚═════╝  ╚══╝╚══╝  ╚═════╝ ");
        System.out.println("         RESERVE BANK OF CODECRAFT");
        System.out.println("           24x7 ATM — Console v1.0");
        System.out.println(THICK_LINE);
    }

    private static void printFooter() {
        System.out.println("\n" + THICK_LINE);
        System.out.println("   Thank you for banking with CodeCraft Bank.");
        System.out.println("         Please collect your card. Goodbye!");
        System.out.println(THICK_LINE + "\n");
    }

    // ── Authentication flow ───────────────────
    private static Account authenticate() {
        System.out.print("\n  Enter Account Number: ");
        String accNo = sc.nextLine().trim().toUpperCase();

        Account found = findAccount(accNo);
        if (found == null) {
            System.out.println("  [!] Account not found.");
            return null;
        }

        for (int attempt = 1; attempt <= MAX_PIN_ATTEMPTS; attempt++) {
            System.out.printf("  Enter PIN (attempt %d/%d): ", attempt, MAX_PIN_ATTEMPTS);
            String pin = sc.nextLine().trim();

            if (found.verifyPin(pin)) {
                printWelcome(found);
                return found;
            }

            int remaining = MAX_PIN_ATTEMPTS - attempt;
            if (remaining > 0)
                System.out.printf("  [!] Incorrect PIN. %d attempt(s) remaining.%n", remaining);
        }

        System.out.println("  [✘] Card blocked after " + MAX_PIN_ATTEMPTS + " failed attempts.");
        return null;
    }

    private static Account findAccount(String accNo) {
        for (Account a : accounts)
            if (a.getAccountNumber().equals(accNo)) return a;
        return null;
    }

    private static void printWelcome(Account a) {
        System.out.println("\n" + THICK_LINE);
        System.out.printf("  Welcome, %s!%n", a.getHolderName());
        System.out.printf("  Account : %s%n", a.getAccountNumber());
        System.out.println(THICK_LINE);
    }

    // ── Main session loop ─────────────────────
    private static void runSession(Account acc) {
        boolean active = true;
        while (active) {
            printMenu();
            System.out.print("  Choose option: ");
            String choice = sc.nextLine().trim();

            System.out.println(THIN_LINE);
            switch (choice) {
                case "1" -> checkBalance(acc);
                case "2" -> deposit(acc);
                case "3" -> withdraw(acc);
                case "4" -> acc.printMiniStatement();
                case "5" -> changePin(acc);
                case "6" -> { active = false; System.out.println("  Session ended. Card ejected."); }
                default  -> System.out.println("  [!] Invalid option. Please try again.");
            }
        }
    }

    // ── Menu ──────────────────────────────────
    private static void printMenu() {
        System.out.println("\n" + THIN_LINE);
        System.out.println("          A T M   M A I N   M E N U");
        System.out.println(THIN_LINE);
        System.out.println("   [1]  Check Balance");
        System.out.println("   [2]  Deposit Cash");
        System.out.println("   [3]  Withdraw Cash");
        System.out.println("   [4]  Mini Statement (last 5 txns)");
        System.out.println("   [5]  Change PIN");
        System.out.println("   [6]  Exit / Eject Card");
        System.out.println(THIN_LINE);
    }

    // ── Operations ────────────────────────────
    private static void checkBalance(Account acc) {
        System.out.printf("%n  Account Holder : %s%n", acc.getHolderName());
        System.out.printf("  Available Balance : ₹%.2f%n", acc.getBalance());
    }

    private static void deposit(Account acc) {
        System.out.print("  Enter deposit amount (₹): ");
        try {
            double amount = Double.parseDouble(sc.nextLine().trim());
            if (acc.deposit(amount)) {
                System.out.printf("  [✔] ₹%.2f deposited successfully.%n", amount);
                System.out.printf("  Updated Balance: ₹%.2f%n", acc.getBalance());
            } else {
                System.out.println("  [!] Invalid amount. Must be greater than ₹0.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid input. Please enter a numeric value.");
        }
    }

    private static void withdraw(Account acc) {
        System.out.printf("  Available Balance: ₹%.2f%n", acc.getBalance());
        System.out.print("  Enter withdrawal amount (₹): ");
        try {
            double amount = Double.parseDouble(sc.nextLine().trim());
            if (acc.withdraw(amount)) {
                System.out.printf("  [✔] Please collect ₹%.2f.%n", amount);
                System.out.printf("  Remaining Balance: ₹%.2f%n", acc.getBalance());
            } else if (amount > acc.getBalance()) {
                System.out.println("  [✘] Insufficient funds.");
            } else {
                System.out.println("  [!] Invalid amount.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid input. Please enter a numeric value.");
        }
    }

    private static void changePin(Account acc) {
        System.out.print("  Enter current PIN    : ");
        String oldPin = sc.nextLine().trim();
        System.out.print("  Enter new 4-digit PIN: ");
        String newPin = sc.nextLine().trim();
        System.out.print("  Confirm new PIN      : ");
        String confirm = sc.nextLine().trim();

        if (!newPin.equals(confirm)) {
            System.out.println("  [!] PINs do not match. Operation cancelled.");
            return;
        }
        if (acc.changePin(oldPin, newPin)) {
            System.out.println("  [✔] PIN changed successfully. Please remember your new PIN.");
        } else {
            System.out.println("  [✘] PIN change failed. Check your current PIN and ensure new PIN is exactly 4 digits.");
        }
    }
}
