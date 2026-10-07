public class Bank {
    private double balance;
    private static int account;

    public Bank(double balance) {
        this.balance = balance;
        Bank.account += 1;
    }

    public void deposit(double amount) {
        balance += amount;
        System.out.println("Deposit: Rp " + amount);
        System.out.println("Current balance: Rp " + getBalance());
    }

    public void withdraw(double amount) {
        if(amount > balance) {
            System.out.println("Insufficient Balance");
        } else {
            balance -= amount;
            System.out.println("Withdraw: Rp " + amount);
        }
        System.out.println("Current balance: Rp " + getBalance());
    }

    public double getBalance() {
        return balance;
    }

    public void greetBank() {
        System.out.println("Welcome to Bank ABC");
        System.out.println("Current balance: Rp " + getBalance());
    }

    public static int getAccount() {
        return account;
    }
}