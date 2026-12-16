package org.example.javatimeapi;

import java.time.*;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        DateTimeService service = new DateTimeService();

        System.out.println("===== TEST OBLICZANIA WIEKU =====");

        Clock clock = Clock.fixed(LocalDate.of(2026, 12, 10).atStartOfDay(ZoneId.of("Europe/Warsaw")).toInstant(),
                ZoneId.of("Europe/Warsaw"));

        LocalDate birthDate = LocalDate.of(2000, 12, 15);

        System.out.println("Data urodzenia: " + birthDate);
        System.out.println("Wiek: " + service.age(birthDate, clock));


        System.out.println("\n===== TEST OSTATNIEGO DNIA ROBOCZEGO =====");

        LocalDate date = LocalDate.of(2026, 10, 10);

        System.out.println("Data wejściowa: " + date);
        System.out.println("Ostatni dzień roboczy: " + service.nextPayday(date));

        System.out.println("\n===== TEST DNI ROBOCZYCH =====");

        LocalDate from = LocalDate.of(2026, 12, 7);
        LocalDate to = LocalDate.of(2026, 12, 13);

        System.out.println("Od: " + from);
        System.out.println("Do: " + to);
        System.out.println("Liczba dni roboczych: " + service.businessDayBetween(from, to));

        System.out.println("\n===== TEST STREFY CZASOWEJ =====");

        ZonedDateTime dateTime = ZonedDateTime.of(2026, 12, 10,
                12, 0, 0, 0, ZoneId.of("Europe/Warsaw"));

        ZonedDateTime converted = service.convertTimezone(dateTime, "America/New_York");

        System.out.println("Warszawa: " + dateTime);
        System.out.println("Nowy Jork: " + converted);

        System.out.println("\n===== TEST FORMATOWANIA DATY =====");

        LocalDateTime dateToFormat = LocalDateTime.of(2026, 12, 10, 14, 30);

        System.out.println("Polski: " + service.formatForLocale(dateToFormat, "pl-PL"));

        System.out.println("Angielski: " + service.formatForLocale(dateToFormat, "en-US"));

        System.out.println("\n===== TEST PIĄTKÓW TRZYNASTEGO =====");

        System.out.println("Piątki trzynastego w 2026 roku:");

        service.fridays13(2026).forEach(System.out::println);

        System.out.println("\n===== TEST DNI ROBOCZYCH W MIESIĄCACH =====");

        Map<Month, Long> businessDays = service.businessDaysPerMonth(2026);

        businessDays.forEach((month, count) -> System.out.println(month + ": " + count));

        System.out.println("\n===== TEST N-TEGO DNIA TYGODNIA =====");

        LocalDate thirdThursday = service.nthWeekdayOfMonth(YearMonth.of(2024, 11), DayOfWeek.THURSDAY, 3);

        System.out.println("Trzeci czwartek listopada 2024: " + thirdThursday);

        System.out.println("\n===== TEST RÓŻNICY MIĘDZY DATAMI =====");

        LocalDateTime startDate = LocalDateTime.of(2020, 1, 1, 10, 0);
        LocalDateTime endDate = LocalDateTime.of(2022, 4, 15, 14, 30);

        System.out.println("Od: " + startDate);
        System.out.println("Do: " + endDate);
        System.out.println("Różnica: " + service.howLong(startDate, endDate));

        try {
            service.nthWeekdayOfMonth(YearMonth.of(2026, 2), DayOfWeek.MONDAY, 5);
            throw new AssertionError("Metoda powinna zgłosić wyjątek!");
        } catch (IllegalArgumentException e) {
            System.out.println("Wynik poprawny: nieprawidłowy dzień tygodnia został odrzucony.");
        }
    }
}
