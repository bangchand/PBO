public class Customer {
    private String firstName;
    private String lastName;
    private Bank bank;

    public Customer(String firstName, String lastName, Bank bank) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.bank = bank;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Bank getAccount() {
        return this.bank;
    }

    public void setAccount(Bank bank) {
        this.bank = bank;
    }
}