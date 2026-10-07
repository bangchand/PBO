public class BankDemo {
    public static void main(String[] args) {
        Bank bank = new Bank();

        bank.addCustomer("Anas", "Amrullah");
        bank.addCustomer("Asep", "Setiawan");

        bank.getCustomer(0).setAccount(new Account(100000));
        bank.getCustomer(1).setAccount(new Account(500000));

        Customer c1 = bank.getCustomer(0);
        System.out.println("Customer 1: " + c1.getFirstName() + " " + c1.getLastName());
        System.out.println("Saldo: Rp " + c1.getAccount().getBalance());

        c1.getAccount().deposit(500000);
        System.out.println("Deposit 500000 -> Saldo: Rp " + c1.getAccount().getBalance());

        c1.getAccount().withdraw(150000);
        System.out.println("Withdraw 150000 -> Saldo: Rp " + c1.getAccount().getBalance());

        System.out.println();

        Customer c2 = bank.getCustomer(1);
        System.out.println("Customer 2: " + c2.getFirstName() + " " + c2.getLastName());
        System.out.println("Saldo: Rp " + c2.getAccount().getBalance());

        System.out.println();
        System.out.println("Total nasabah: " + bank.getNumOfCustomers());
    }
}