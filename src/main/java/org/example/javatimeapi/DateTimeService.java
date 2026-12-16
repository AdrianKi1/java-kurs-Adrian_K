package org.example.javatimeapi;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class DateTimeService {

    public int age(LocalDate birthDate, Clock clock) {
        LocalDate today = LocalDate.now(clock);

        return Period.between(birthDate, today).getYears();
    }

    public LocalDate nextPayday(LocalDate from) {
        LocalDate lastDay = YearMonth.from(from).atEndOfMonth();

        if (lastDay.getDayOfWeek() == DayOfWeek.SATURDAY) {
            return lastDay.minusDays(1);
        }

        if (lastDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return lastDay.minusDays(2);
        }

        return lastDay;
    }

    public long businessDayBetween(LocalDate from, LocalDate to) {
        return from.datesUntil(to.plusDays(1))
                .filter(date -> date.getDayOfWeek() != DayOfWeek.SATURDAY
                        && date.getDayOfWeek() != DayOfWeek.SUNDAY).count();
    }

    public ZonedDateTime convertTimezone(ZonedDateTime dt, String targetZone) {
        return dt.withZoneSameInstant(ZoneId.of(targetZone));
    }

    public String formatForLocale(LocalDateTime dt, String languageTag) {
        Locale locale = Locale.forLanguageTag(languageTag);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale);

        return dt.format(formatter);
    }

    public List<LocalDate> fridays13(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year + 1, 1, 1);

        return start.datesUntil(end)
                .filter(date -> date.getDayOfMonth() == 13)
                .filter(date -> date.getDayOfWeek() == DayOfWeek.FRIDAY).toList();
    }

    public Map<Month, Long> businessDaysPerMonth(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year + 1, 1, 1);

        return start.datesUntil(end)
                .filter(date -> date.getDayOfWeek() != DayOfWeek.SATURDAY
                        && date.getDayOfWeek() != DayOfWeek.SUNDAY).collect(Collectors.groupingBy(LocalDate::getMonth,
                        TreeMap::new, Collectors.counting()));
    }

    public LocalDate nthWeekdayOfMonth(YearMonth month, DayOfWeek day, int n) {
        LocalDate firstDay = month.atDay(1);
        LocalDate result = firstDay.with(TemporalAdjusters.dayOfWeekInMonth(n, day));

        if (!YearMonth.from(result).equals(month)) {
            throw new IllegalArgumentException("Podany dzień tygodnia nie występuje tyle razy w tym miesiącu.");
        }

        return result;
    }

    public String howLong(LocalDateTime from, LocalDateTime to) {
        Period period = Period.between(from.toLocalDate(), to.toLocalDate());

        LocalDateTime dateAfterPeriod = from.plus(period);

        Duration duration = Duration.between(dateAfterPeriod, to);

        return period.getYears() + " lata " + period.getMonths() + " miesiące " + period.getDays() + " dni, " +
                duration.toHours() + " godziny " + duration.toMinutesPart() + " minut";
    }
}
