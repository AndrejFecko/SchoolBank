package container;

import account.ANG;
import account.AccountService;
import account.BankAccountFactory;
import account.BankAccountService;
import account.LoggingAccountService;
import account.TimeLoggingAccountService;
import account.serialization.BankAccountGsonSerializer;
import account.serialization.BankAccountJsonSerializer;
import account.serialization.BankAccountSerializeFactory;
import account.serialization.BankAccountSerializer;
import account.serialization.BankAccountXmlSerializer;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import currency.CurrencyConverter;
import currency.CurrencyExchangeService;
import history.TransactionFactory;
import history.TransferLoggerService;
import notifier.ConsoleNotifierService;
import notifier.NotifierService;
import person.AccountHolderFactory;
import person.AccountHolderService;
import transfer.DepositService;
import transfer.TransferService;
import transfer.WithdrawService;

public class BankModule extends AbstractModule {

    private final boolean loggingEnabled;

    public BankModule(boolean loggingEnabled) {
        this.loggingEnabled = loggingEnabled;
    }

    @Override
    protected void configure() {
        bind(NotifierService.class).to(ConsoleNotifierService.class).in(Singleton.class);
    }

    @Provides @Singleton
    ANG accountNumberGenerator() {
        return new ANG();
    }

    @Provides @Singleton
    CurrencyConverter currencyConverter() {
        return new CurrencyConverter();
    }

    @Provides @Singleton
    AccountHolderFactory accountHolderFactory() {
        return new AccountHolderFactory();
    }

    @Provides @Singleton
    BankAccountFactory bankAccountFactory(ANG ang, NotifierService notifierService) {
        return new BankAccountFactory(ang, notifierService);
    }

    @Provides @Singleton
    TransactionFactory transactionFactory() {
        return new TransactionFactory();
    }

    @Provides @Singleton
    BankAccountSerializeFactory bankAccountSerializeFactory() {
        return new BankAccountSerializeFactory();
    }

    @Provides @Singleton
    AccountHolderService accountHolderService(AccountHolderFactory factory) {
        return new AccountHolderService(factory);
    }

    @Provides @Singleton
    AccountService accountService(BankAccountFactory factory) {
        AccountService service = new BankAccountService(factory);
        if (loggingEnabled) {
            service = new TimeLoggingAccountService(new LoggingAccountService(service));
        }
        return service;
    }

    @Provides @Singleton
    TransferLoggerService transferLoggerService(TransactionFactory factory) {
        return new TransferLoggerService(factory);
    }

    @Provides @Singleton
    DepositService depositService(TransferLoggerService logger) {
        return new DepositService(logger);
    }

    @Provides @Singleton
    WithdrawService withdrawService(TransferLoggerService logger) {
        return new WithdrawService(logger);
    }

    @Provides @Singleton
    TransferService transferService(TransferLoggerService logger, CurrencyConverter converter) {
        return new TransferService(logger, converter);
    }

    @Provides @Singleton
    CurrencyExchangeService currencyExchangeService(CurrencyConverter converter, TransferLoggerService logger) {
        return new CurrencyExchangeService(converter, logger);
    }

    @Provides @Singleton @Named("json")
    BankAccountSerializer jsonSerializer(BankAccountSerializeFactory factory) {
        return new BankAccountGsonSerializer(factory);
    }

    @Provides @Singleton @Named("xml")
    BankAccountSerializer xmlSerializer(BankAccountSerializeFactory factory) {
        return new BankAccountXmlSerializer(factory);
    }

    @Provides @Singleton @Named("manualJson")
    BankAccountSerializer manualJsonSerializer(BankAccountSerializeFactory factory) {
        return new BankAccountJsonSerializer(factory);
    }
}
