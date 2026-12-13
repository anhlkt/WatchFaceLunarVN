package vn.watchface.lunar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.Test;

public final class LunarCalendarTest {
    @Test
    public void newYearAndLastDayOfPriorYear() {
        assertDate("2024-02-09", 30, 12, 2023, false);
        assertDate("2024-02-10", 1, 1, 2024, false);
        assertDate("2026-02-16", 29, 12, 2025, false);
        assertDate("2026-02-17", 1, 1, 2026, false);
        assertEquals("Giáp Thìn", CanChiUtils.yearName(2024));
        assertEquals("Bính Ngọ", CanChiUtils.yearName(2026));
    }

    @Test
    public void leapGregorianDayAndLeapLunarMonth() {
        assertDate("2024-02-29", 20, 1, 2024, false);
        assertDate("2025-07-24", 30, 6, 2025, false);
        assertDate("2025-07-25", 1, 6, 2025, true);
        assertDate("2025-08-22", 29, 6, 2025, true);
        assertDate("2025-08-23", 1, 7, 2025, false);
    }

    @Test
    public void vietnameseAndChineseCalendarsDiffer() {
        assertDate("1985-01-21", 1, 1, 1985, false);
        assertDate("1985-02-20", 1, 2, 1985, false);
        assertDate("1985-03-21", 1, 2, 1985, true);
        assertDate("2020-12-14", 1, 11, 2020, false);
    }

    @Test
    public void transitionAtVietnameseMidnight() {
        LocalDate tet = LocalDate.of(2026, 2, 17);
        Instant midnight = Instant.parse("2026-02-16T17:00:00Z");
        assertEquals(midnight, VietnamDay.start(tet));
        assertEquals(tet.minusDays(1), VietnamDay.at(midnight.minusNanos(1)));
        assertEquals(tet, VietnamDay.at(midnight));
    }

    @Test
    public void supportedRangeHasConsistentConsecutiveDates() {
        LocalDate first = LocalDate.of(1900, 1, 1);
        LocalDate end = LocalDate.of(2100, 12, 31);
        LunarDate previous = LunarCalendar.fromGregorian(first);
        for (LocalDate date = first.plusDays(1); !date.isAfter(end); date = date.plusDays(1)) {
            LunarDate current = LunarCalendar.fromGregorian(date);
            if (current.day() == 1) {
                assertTrue(date.toString(), previous.day() == 29 || previous.day() == 30);
                if (current.leapMonth()) {
                    assertTrue(date.toString(), !previous.leapMonth());
                    assertEquals(date.toString(), previous.month(), current.month());
                } else {
                    assertEquals(date.toString(), previous.month() % 12 + 1, current.month());
                }
                int yearChange = current.month() == 1 && !current.leapMonth() ? 1 : 0;
                assertEquals(date.toString(), previous.year() + yearChange, current.year());
            } else {
                assertEquals(date.toString(), new LunarDate(previous.day() + 1,
                        previous.month(), previous.year(), previous.leapMonth()), current);
            }
            previous = current;
        }
        assertThrows(IllegalArgumentException.class, () -> LunarCalendar.fromGregorian(first.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> LunarCalendar.fromGregorian(end.plusDays(1)));
    }

    private static void assertDate(String gregorian, int day, int month, int year, boolean leap) {
        assertEquals(gregorian, new LunarDate(day, month, year, leap),
                LunarCalendar.fromGregorian(LocalDate.parse(gregorian)));
    }
}
