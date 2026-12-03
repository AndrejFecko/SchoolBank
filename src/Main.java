import account.*;
import account.serialization.BankAccountSerializer;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import container.BankModule;
import currency.Currency;
import currency.CurrencyConverter;
import currency.CurrencyExchangeService;
import history.TransferLoggerService;
import person.AccountHolder;
import person.AccountHolderService;
import transfer.DepositService;
import transfer.TransferService;

public class Main {

    public static void main(String[] args) {

        Injector injector = Guice.createInjector(new BankModule(true));

        AccountHolderService accountHolderService = injector.getInstance(AccountHolderService.class);
        AccountService accountService = injector.getInstance(AccountService.class);
        DepositService depositService = injector.getInstance(DepositService.class);
        TransferService transferService = injector.getInstance(TransferService.class);
        CurrencyExchangeService currencyExchangeService = injector.getInstance(CurrencyExchangeService.class);
        TransferLoggerService transferLoggerService = injector.getInstance(TransferLoggerService.class);
        BankAccountSerializer jsonSerializer = injector.getInstance(Key.get(BankAccountSerializer.class, Names.named("json")));
        BankAccountSerializer xmlSerializer = injector.getInstance(Key.get(BankAccountSerializer.class, Names.named("xml")));

        AccountHolder holder = accountHolderService.createAccountHolder("Daniel", "Bisko");

        IO.println("CREATING ACCOUNTS");
        IO.println("=========");
        BankAccount currentAccount = accountService.createCurrentAccount(holder, Currency.CZK);
        BankAccount businessAccount = accountService.createBusinessAccount(holder, Currency.EUR);
        accountService.createSavingsAccount(holder, Currency.USD);
        BankAccount studentAccount = accountService.createStudentAccount(holder, "DELTA", Currency.CZK);
        IO.println("=========");

        IO.println(xmlSerializer.serialize(currentAccount));
        IO.println(xmlSerializer.serializeAll(accountService.getBankAccounts()));

        IO.println(jsonSerializer.serialize(currentAccount));
        IO.println(jsonSerializer.serializeAll(accountService.getBankAccounts()));

        IO.println(currentAccount.getAccountNumber());
        depositService.deposit(currentAccount, 5000);
        depositService.deposit(businessAccount, 1000);

        printBalances(currentAccount, businessAccount, studentAccount);

        CurrencyConverter converter = injector.getInstance(CurrencyConverter.class);
        IO.println("Current v EUR:  " + converter.formatConverted(currentAccount.getBalance(), currentAccount.getCurrency(), Currency.EUR));
        IO.println("Business v CZK: " + converter.formatConverted(businessAccount.getBalance(), businessAccount.getCurrency(), Currency.CZK));

        transferService.transfer(currentAccount, studentAccount, 1000);
        printBalances(currentAccount, businessAccount, studentAccount);

        transferService.transfer(businessAccount, currentAccount, 80);
        printBalances(currentAccount, businessAccount, studentAccount);

        currencyExchangeService.exchange(studentAccount, Currency.EUR);
        printBalances(currentAccount, businessAccount, studentAccount);

        try {
            currencyExchangeService.exchange(studentAccount, Currency.EUR);
        } catch (IllegalArgumentException e) {
            IO.println("Zachycena chyba: " + e.getMessage());
        }

        try {
            transferService.transfer(currentAccount, studentAccount, -500);
        } catch (IllegalArgumentException e) {
            IO.println("Zachycena chyba: " + e.getMessage());
        }

        try {
            transferService.transfer(currentAccount, currentAccount, 500);
        } catch (IllegalArgumentException e) {
            IO.println("Zachycena chyba: " + e.getMessage());
        }

        try {
            transferService.transfer(currentAccount, studentAccount, 999999);
        } catch (IllegalArgumentException e) {
            IO.println("Zachycena chyba: " + e.getMessage());
        }

        transferLoggerService.printHistory();
    }

    private static void printBalances(BankAccount current, BankAccount business, BankAccount student) {
        IO.println("Current:  " + current.getFormattedBalance());
        IO.println("Business: " + business.getFormattedBalance());
        IO.println("Student:  " + student.getFormattedBalance());
    }
}
