package homework;

import homework.generator.HoldingGenerator;
import homework.model.*;
import homework.model.Currency;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class Exercises {

    private static final List<Holding> holdings = new HoldingGenerator().generate();

    public static void main(String[] args) {

            System.out.println("Liczba holdingów z firmami: " + getHoldingsWhereAreCompanies());
            System.out.println("Nazwy holdingów: " + getHoldingNames());
            System.out.println("Nazwy holdingów jako String: " + getHoldingNamesAsString());
            System.out.println("Liczba firm: " + getCompaniesAmount());
            System.out.println("Liczba użytkowników: " + getAllUserAmount());
            System.out.println("Nazwy firm: " + getAllCompaniesNamesAsLinkedList());
            System.out.println("Imiona użytkowników: " + getUserNames());
            System.out.println("Najbogatsza kobieta: " + getRichestWoman());
            System.out.println("Waluty: " + getCurenciesSet());
            System.out.println("Liczba rachunków: " + createAccountsMap().size());
            System.out.println("Użytkownicy według firm: " + getUserPerCompany().keySet());
            System.out.println("Użytkownicy posortowani Z-A:");
            showAllUser();
        System.out.println("Imiona dorosłych użytkowników: " + getUsersForPredicate(user -> user.getAge() >= 18));
        System.out.println("Pierwsze 3 firmy: " + getFirstNCompany(3));
        System.out.println("Znaleziony użytkownik: " + getUser(user -> user.getFirstName().equals("Zosia")));
        System.out.println("Firmy:");
        executeForEachCompany(company -> System.out.println(company.getName()));
    }

    public static long getHoldingsWhereAreCompanies() {
        return holdings.stream().filter(holding -> !holding.getCompanies().isEmpty()).count();
    }

    public static List<String> getHoldingNames() {
        return holdings.stream().map(Holding::getName).toList();
    }

    public static String getHoldingNamesAsString() {
        return holdings.stream().map(Holding::getName).sorted().collect(Collectors.
                joining(", ", "(", ")"));
    }

    public static long getCompaniesAmount() {
        return getCompanyStream().count();
    }

    public static long getAllUserAmount() {
        return getUserStream().count();
    }

    public static LinkedList<String> getAllCompaniesNamesAsLinkedList() {
        return getCompanyStream().map(Company::getName).collect(Collectors.toCollection(LinkedList::new));
    }

    public static BigDecimal getAccountAmountInPLN(Account account) {
        return account
                .getAmount()
                .multiply(BigDecimal.valueOf(account.getCurrency().rate))
                .round(new MathContext(4, RoundingMode.HALF_UP));
    }

    public static Set<String> getUsersForPredicate(final Predicate<User> userPredicate) {
        return getUserStream().filter(userPredicate).map(User::getFirstName).collect(Collectors.toSet());
    }

    public static void executeForEachCompany(Consumer<Company> consumer) {
        getCompanyStream().forEach(consumer);
    }

    public static Optional<User> getRichestWoman() {
        return getUserStream().filter(user -> user.getSex() == Sex.WOMAN).
                max(Comparator.comparing(Exercises::getUserAmountInPLN));
    }

    private static BigDecimal getUserAmountInPLN(final User user) {
        return user.getAccounts().stream().map(Exercises::getAccountAmountInPLN).
                reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static Set<String> getFirstNCompany(final int n) {
        return getCompanyStream().limit(n).map(Company::getName).collect(Collectors.toSet());
    }

    public static Map<String, List<User>> getUserPerCompany() {
        return getCompanyStream().collect(Collectors.toMap(Company::getName, Company::getUsers));
    }

    public static User getUser(final Predicate<User> predicate) {
        return getUserStream().filter(predicate).findFirst().orElseThrow(IllegalArgumentException::new);
    }

    public static Map<String, Account> createAccountsMap() {
        return getAccoutStream().collect(Collectors.toMap(Account::getNumber, account -> account));
    }

    public static String getUserNames() {
        return getUserStream().map(User::getFirstName).distinct().collect(Collectors.joining(" "));
    }

    public static void showAllUser() {
        getUserStream().sorted(Comparator.comparing(User::getFirstName).thenComparing(User::getLastName).reversed()).
                map(user -> user.getFirstName() + " " + user.getLastName()).forEach(System.out::println);
    }

    public static Set<Currency> getCurenciesSet() {
        return getAccoutStream().map(Account::getCurrency).collect(Collectors.toSet());
    }

    private static Stream<Company> getCompanyStream() {
        return holdings.stream()
                .flatMap(holding -> holding.getCompanies().stream());
    }

    private static Stream<User> getUserStream() {
        return getCompanyStream()
                .flatMap(company -> company.getUsers().stream());
    }

    private static Stream<Account> getAccoutStream() {
        return getUserStream()
                .flatMap(user -> user.getAccounts().stream());
    }

}
