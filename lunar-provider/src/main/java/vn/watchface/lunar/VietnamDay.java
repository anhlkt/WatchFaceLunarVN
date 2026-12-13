package vn.watchface.lunar;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

final class VietnamDay {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private VietnamDay() {}

    static LocalDate at(Instant instant) {
        return instant.atZone(ZONE).toLocalDate();
    }

    static Instant start(LocalDate date) {
        return date.atStartOfDay(ZONE).toInstant();
    }
}
