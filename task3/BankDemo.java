public class BankDemo {
    public static void main(String[] args) {
        Bank bank = new Bank(100000);

        bank.greetBank();
        System.out.println();
        bank.deposit(500000);
        System.out.println();
        bank.withdraw(150000);

        System.out.println();
        System.out.println("Total Account: " + Bank.getAccount());
    }
}