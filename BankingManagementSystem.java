import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Banking Management System
 * A console-based banking application with local file storage.
 */
public class BankingManagementSystem {
    private static final String ACCOUNT_FILE = "accounts.txt";
    private static final String TRANSACTION_FILE = "transactions.txt";
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<Long, Account> accounts = new LinkedHashMap<>();
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static class Account {
        long accountNumber;
        String holderName;
        String accountType;
        double balance;

        Account(long accountNumber, String holderName, String accountType, double balance) {
            this.accountNumber = accountNumber;
            this.holderName = holderName;
            this.accountType = accountType;
            this.balance = balance;
        }
    }

    public static void main(String[] args) {
        loadAccounts();
        System.out.println("=================================");
        System.out.println("     BANKING MANAGEMENT SYSTEM");
        System.out.println("=================================");

        while (true) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> viewAccount();
                case 3 -> depositMoney();
                case 4 -> withdrawMoney();
                case 5 -> transferMoney();
                case 6 -> viewAllAccounts();
                case 7 -> viewTransactions();
                case 0 -> {
                    saveAccounts();
                    System.out.println("Thank you for banking with us!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n------------- MENU -------------");
        System.out.println("1. Create new account");
        System.out.println("2. View account details");
        System.out.println("3. Deposit money");
        System.out.println("4. Withdraw money");
        System.out.println("5. Transfer money");
        System.out.println("6. View all accounts");
        System.out.println("7. View transaction history");
        System.out.println("0. Save and exit");
        System.out.println("--------------------------------");
    }

    private static void createAccount() {
        long number = readLong("Enter account number: ");
        if (accounts.containsKey(number)) {
            System.out.println("This account number already exists.");
            return;
        }

        String name = readText("Account holder name: ");
        System.out.println("Account type: 1. Savings  2. Current");
        int typeChoice = readInt("Choose account type: ");
        if (typeChoice != 1 && typeChoice != 2) {
            System.out.println("Invalid account type.");
            return;
        }

        String type = typeChoice == 1 ? "Savings" : "Current";
        double openingBalance = readAmount("Opening deposit: ");
        Account account = new Account(number, name, type, openingBalance);
        accounts.put(number, account);
        saveAccounts();
        recordTransaction(number, "Account opened", openingBalance);
        System.out.println("Account created successfully.");
    }

    private static void viewAccount() {
        long number = readLong("Enter account number: ");
        Account account = accounts.get(number);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        printAccount(account);
    }

    private static void depositMoney() {
        Account account = findAccount();
        if (account == null) return;

        double amount = readPositiveAmount("Enter deposit amount: ");
        account.balance += amount;
        saveAccounts();
        recordTransaction(account.accountNumber, "Deposit", amount);
        System.out.printf("Deposit successful. New balance: %.2f%n", account.balance);
    }

    private static void withdrawMoney() {
        Account account = findAccount();
        if (account == null) return;

        double amount = readPositiveAmount("Enter withdrawal amount: ");
        if (amount > account.balance) {
            System.out.println("Insufficient balance.");
            return;
        }

        account.balance -= amount;
        saveAccounts();
        recordTransaction(account.accountNumber, "Withdrawal", -amount);
        System.out.printf("Withdrawal successful. New balance: %.2f%n", account.balance);
    }

    private static void transferMoney() {
        System.out.println("Sender details:");
        Account sender = findAccount();
        if (sender == null) return;

        System.out.println("Receiver details:");
        Account receiver = findAccount();
        if (receiver == null) return;

        if (sender.accountNumber == receiver.accountNumber) {
            System.out.println("Sender and receiver accounts must be different.");
            return;
        }

        double amount = readPositiveAmount("Enter transfer amount: ");
        if (amount > sender.balance) {
            System.out.println("Insufficient balance for transfer.");
            return;
        }

        sender.balance -= amount;
        receiver.balance += amount;
        saveAccounts();
        recordTransaction(sender.accountNumber, "Transfer sent to " + receiver.accountNumber, -amount);
        recordTransaction(receiver.accountNumber, "Transfer received from " + sender.accountNumber, amount);
        System.out.println("Money transferred successfully.");
    }

    private static void viewAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }

        System.out.printf("%-16s %-22s %-12s %12s%n",
                "ACCOUNT NO.", "HOLDER NAME", "TYPE", "BALANCE");
        System.out.println("----------------------------------------------------------------");
        for (Account account : accounts.values()) {
            System.out.printf("%-16d %-22s %-12s %12.2f%n",
                    account.accountNumber, account.holderName,
                    account.accountType, account.balance);
        }
    }

    private static void viewTransactions() {
        long number = readLong("Enter account number: ");
        if (!accounts.containsKey(number)) {
            System.out.println("Account not found.");
            return;
        }

        File file = new File(TRANSACTION_FILE);
        if (!file.exists()) {
            System.out.println("No transaction history found.");
            return;
        }

        boolean found = false;
        System.out.println("\nTransaction history for account " + number + ":");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 4);
                if (parts.length == 4 && parts[0].equals(String.valueOf(number))) {
                    System.out.printf("%-20s %-35s %12s%n", parts[1], parts[2], parts[3]);
                    found = true;
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read transactions: " + e.getMessage());
        }

        if (!found) System.out.println("No transactions recorded for this account.");
    }

    private static Account findAccount() {
        long number = readLong("Enter account number: ");
        Account account = accounts.get(number);
        if (account == null) System.out.println("Account not found.");
        return account;
    }

    private static void printAccount(Account account) {
        System.out.println("\n--------- ACCOUNT DETAILS ---------");
        System.out.println("Account number : " + account.accountNumber);
        System.out.println("Holder name    : " + account.holderName);
        System.out.println("Account type   : " + account.accountType);
        System.out.printf("Balance        : %.2f%n", account.balance);
        System.out.println("-----------------------------------");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                long value = Long.parseLong(scanner.nextLine().trim());
                if (value > 0) return value;
                System.out.println("Account number must be positive.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid account number.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty() && !value.contains("|")) return value;
            System.out.println("Enter a non-empty value without the | character.");
        }
    }

    private static double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double amount = Double.parseDouble(scanner.nextLine().trim());
                if (amount >= 0) return amount;
                System.out.println("Amount cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private static double readPositiveAmount(String prompt) {
        while (true) {
            double amount = readAmount(prompt);
            if (amount > 0) return amount;
            System.out.println("Amount must be greater than zero.");
        }
    }

    private static void loadAccounts() {
        File file = new File(ACCOUNT_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 4);
                if (parts.length == 4) {
                    try {
                        Account account = new Account(
                                Long.parseLong(parts[0]), parts[1], parts[2],
                                Double.parseDouble(parts[3]));
                        accounts.put(account.accountNumber, account);
                    } catch (NumberFormatException ignored) {
                        // Ignore damaged records and continue loading.
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load accounts: " + e.getMessage());
        }
    }

    private static void saveAccounts() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ACCOUNT_FILE))) {
            for (Account account : accounts.values()) {
                writer.println(account.accountNumber + "|" + account.holderName + "|"
                        + account.accountType + "|" + account.balance);
            }
        } catch (IOException e) {
            System.out.println("Could not save accounts: " + e.getMessage());
        }
    }

    private static void recordTransaction(long number, String description, double amount) {
        String time = LocalDateTime.now().format(TIME_FORMAT);
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTION_FILE, true))) {
            writer.println(number + "|" + time + "|" + description.replace("|", " ")
                    + "|" + String.format(Locale.US, "%.2f", amount));
        } catch (IOException e) {
            System.out.println("Could not save transaction: " + e.getMessage());
        }
    }
}
