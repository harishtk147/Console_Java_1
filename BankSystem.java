import java.util.*;
import com.mongodb.client.*;
import org.bson.Document;

public class BankSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        AccountManager mgr = new AccountManager();
        mgr.loadFromDB();

        while (true) {
            System.out.println("\n1.Create 2.List 3.Search 4.Update 5.Deposit 6.Withdraw 7.Delete 8.Exit");
            System.out.print("Choice: ");
            String ch = sc.nextLine();

            switch (ch) {
                case "1": mgr.createAccount(); break;
                case "2": mgr.listAccounts(); break;
                case "3": mgr.searchAccount(); break;
                case "4": mgr.updateAccountName(); break;
                case "5": mgr.deposit(); break;
                case "6": mgr.withdraw(); break;
                case "7": mgr.deleteAccount(); break;
                case "8": System.exit(0);
                default: System.out.println("Invalid");
            }
        }
    }

    static class Account {
        int accNo;
        String name;
        double balance;

        Account(int a, String n, double b) {
            accNo = a;
            name = n;
            balance = b;
        }
    }

    static class AccountManager {

        Map<Integer, Account> accounts = new TreeMap<>();
        int nextAccNo = 1001;
        MongoCollection<Document> col = MongoUtil.getCollection();

        void loadFromDB() {
    int maxAcc = 1000;

    for (Document d : col.find()) {
        Integer acc = d.getInteger("accNo");
        if (acc == null) continue;

        String name = d.getString("name");
        double bal = d.getDouble("balance");

        accounts.put(acc, new Account(acc, name, bal));
        if (acc > maxAcc) maxAcc = acc;
    }

    nextAccNo = maxAcc + 1;
}


        void createAccount() {
    System.out.println("DEBUG nextAccNo = " + nextAccNo);

    System.out.print("Name: ");
    String name = sc.nextLine();

    System.out.print("Initial Balance: ");
    double bal = Double.parseDouble(sc.nextLine());

    Document doc = new Document();
    doc.put("accNo", nextAccNo);
    doc.put("name", name);
    doc.put("balance", bal);

    col.insertOne(doc);

    accounts.put(nextAccNo, new Account(nextAccNo, name, bal));
    System.out.println("Account created: " + nextAccNo);
    nextAccNo++;
}


        void listAccounts() {
            for (Account a : accounts.values())
                System.out.println(a.accNo + " | " + a.name + " | " + a.balance);
        }

        void searchAccount() {
            System.out.print("Account No: ");
            int acc = Integer.parseInt(sc.nextLine());
            Account a = accounts.get(acc);
            System.out.println(a == null ? "Not Found" : a.accNo + " " + a.name + " " + a.balance);
        }

        void updateAccountName() {
            System.out.print("Account No: ");
            int acc = Integer.parseInt(sc.nextLine());
            System.out.print("New Name: ");
            String nm = sc.nextLine();

            col.updateOne(new Document("accNo", acc),
                    new Document("$set", new Document("name", nm)));

            accounts.get(acc).name = nm;
        }

        void deposit() {
            System.out.print("Account No: ");
            int acc = Integer.parseInt(sc.nextLine());
            System.out.print("Amount: ");
            double amt = Double.parseDouble(sc.nextLine());

            Account a = accounts.get(acc);
            a.balance += amt;
            updateBalance(acc, a.balance);
        }

        void withdraw() {
            System.out.print("Account No: ");
            int acc = Integer.parseInt(sc.nextLine());
            System.out.print("Amount: ");
            double amt = Double.parseDouble(sc.nextLine());

            Account a = accounts.get(acc);
            if (amt > a.balance) {
                System.out.println("Insufficient balance");
                return;
            }
            a.balance -= amt;
            updateBalance(acc, a.balance);
        }

        void deleteAccount() {
            System.out.print("Account No: ");
            int acc = Integer.parseInt(sc.nextLine());
            col.deleteOne(new Document("accNo", acc));
            accounts.remove(acc);
        }

        void updateBalance(int acc, double bal) {
            col.updateOne(new Document("accNo", acc),
                    new Document("$set", new Document("balance", bal)));
        }
    }
}
