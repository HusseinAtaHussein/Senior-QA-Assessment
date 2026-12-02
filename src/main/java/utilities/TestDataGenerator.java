package utilities;

import com.github.javafaker.Faker;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Generates unique test data so runs never collide and nothing is hard-coded. */
public final class TestDataGenerator {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("MMddHHmmss");

    private TestDataGenerator() {
    }

    /** e.g. Smith4731 + timestamp -> letters only is not required by OrangeHRM, but keeps names readable. */
    public static String uniqueLastName() {
        return FAKER.name().lastName().replaceAll("[^A-Za-z]", "")
                + java.time.LocalDateTime.now().format(STAMP)
                + ThreadLocalRandom.current().nextInt(10, 99);
    }

    public static String uniqueSuffix() {
        return java.time.LocalDateTime.now().format(STAMP) + ThreadLocalRandom.current().nextInt(10, 99);
    }

    /** First weekday that is at least {@code daysFromToday} days ahead. */
    public static LocalDate nextWeekday(int daysFromToday) {
        LocalDate date = LocalDate.now().plusDays(daysFromToday);
        while (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.plusDays(1);
        }
        return date;
    }

    /**
     * Converts OrangeHRM's date placeholder (e.g. yyyy-dd-mm, yyyy-mm-dd, dd-mm-yyyy) into a formatted value.
     * The placeholder uses lowercase mm for month, so it is mapped to MM.
     */
    public static String format(LocalDate date, String placeholder) {
        String pattern = placeholder.trim().replace("mm", "MM");
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }
}
