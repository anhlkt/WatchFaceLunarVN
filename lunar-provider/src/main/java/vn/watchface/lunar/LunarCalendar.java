package vn.watchface.lunar;

import java.time.LocalDate;

/** Modern Vietnamese lunar rules projected onto Gregorian dates at UTC+7. */
public final class LunarCalendar {
    public static final int MIN_YEAR = 1900;
    public static final int MAX_YEAR = 2100;
    private static final double JULIAN_UNIX_EPOCH = 2440587.5;
    private static final double NEW_MOON_EPOCH = 2451550.09765;
    private static final double SYNODIC_MONTH = 29.530588853;
    private static final double VIETNAM_OFFSET = 7.0 / 24;

    private LunarCalendar() {}

    public static boolean supports(LocalDate date) {
        return date.getYear() >= MIN_YEAR && date.getYear() <= MAX_YEAR;
    }

    public static LunarDate fromGregorian(LocalDate date) {
        if (!supports(date)) {
            throw new IllegalArgumentException("Supported Gregorian years: 1900–2100");
        }
        long day = date.toEpochDay();
        int solsticeYear = date.getYear() - 1;
        int firstMonth = solsticeMonth(solsticeYear);
        int nextYearMonth = solsticeMonth(solsticeYear + 1);
        if (day >= moonDay(nextYearMonth)) {
            solsticeYear++;
            firstMonth = nextYearMonth;
            nextYearMonth = solsticeMonth(solsticeYear + 1);
        }
        int leap = nextYearMonth - firstMonth == 13 ? leapMonthAfter(firstMonth) : Integer.MAX_VALUE;
        int current = lunationAt(day);
        int offset = current - firstMonth;
        int month = Math.floorMod(10 + offset - (current >= leap ? 1 : 0), 12) + 1;
        int year = month >= 11 ? solsticeYear : solsticeYear + 1;
        return new LunarDate((int) (day - moonDay(current) + 1), month, year, current == leap);
    }

    private static int solsticeMonth(int year) {
        // The solstice in this range lies between December 20 and 23.
        int month = lunationAt(LocalDate.of(year, 12, 24).toEpochDay());
        long start = moonDay(month);
        return solarSector(start) >= 9 ? month - 1 : month;
    }

    private static int leapMonthAfter(int monthEleven) {
        for (int month = monthEleven + 1; month <= monthEleven + 12; month++) {
            if (solarSector(moonDay(month)) == solarSector(moonDay(month + 1))) {
                return month;
            }
        }
        throw new IllegalStateException("No leap month between winter solstices");
    }

    private static int lunationAt(long day) {
        int estimate = (int) Math.floor((day + JULIAN_UNIX_EPOCH - NEW_MOON_EPOCH) / SYNODIC_MONTH);
        while (moonDay(estimate + 1) <= day) {
            estimate++;
        }
        while (moonDay(estimate) > day) {
            estimate--;
        }
        return estimate;
    }

    private static long moonDay(int lunation) {
        double tt = newMoon(lunation);
        return (long) Math.floor(tt - deltaT(tt) / 86400 + VIETNAM_OFFSET - JULIAN_UNIX_EPOCH);
    }

    // Meeus, Astronomical Algorithms (2nd ed.), chapter 49: new moon in TT.
    private static double newMoon(double k) {
        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;
        double e = 1 - 0.002516 * t - 0.0000074 * t2;
        double m = 2.5534 + 29.10535670 * k - 0.0000014 * t2 - 0.00000011 * t3;
        double p = 201.5643 + 385.81693528 * k + 0.0107582 * t2 + 0.00001238 * t3 - 0.000000058 * t4;
        double f = 160.7108 + 390.67050284 * k - 0.0016118 * t2 - 0.00000227 * t3 + 0.000000011 * t4;
        double node = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3;
        double phase = -0.40720 * sin(p) + 0.17241 * e * sin(m) + 0.01608 * sin(2 * p)
                + 0.01039 * sin(2 * f) + 0.00739 * e * sin(p - m) - 0.00514 * e * sin(p + m)
                + 0.00208 * e * e * sin(2 * m) - 0.00111 * sin(p - 2 * f) - 0.00057 * sin(p + 2 * f)
                + 0.00056 * e * sin(2 * p + m) - 0.00042 * sin(3 * p) + 0.00042 * e * sin(m + 2 * f)
                + 0.00038 * e * sin(m - 2 * f) - 0.00024 * e * sin(2 * p - m) - 0.00017 * sin(node)
                - 0.00007 * sin(p + 2 * m) + 0.00004 * sin(2 * p - 2 * f) + 0.00004 * sin(3 * m)
                + 0.00003 * sin(p + m - 2 * f) + 0.00003 * sin(2 * p + 2 * f)
                - 0.00003 * sin(p + m + 2 * f) + 0.00003 * sin(p - m + 2 * f)
                - 0.00002 * sin(p - m - 2 * f) - 0.00002 * sin(3 * p + m) + 0.00002 * sin(4 * p);
        double planets = 0.000325 * sin(299.77 + 0.107408 * k - 0.009173 * t2)
                + 0.000165 * sin(251.88 + 0.016321 * k) + 0.000164 * sin(251.83 + 26.651886 * k)
                + 0.000126 * sin(349.42 + 36.412478 * k) + 0.000110 * sin(84.66 + 18.206239 * k)
                + 0.000062 * sin(141.74 + 53.303771 * k) + 0.000060 * sin(207.14 + 2.453732 * k)
                + 0.000056 * sin(154.84 + 7.306860 * k) + 0.000047 * sin(34.52 + 27.261239 * k)
                + 0.000042 * sin(207.19 + 0.121824 * k) + 0.000040 * sin(291.34 + 1.844379 * k)
                + 0.000037 * sin(161.72 + 24.198154 * k) + 0.000035 * sin(239.56 + 25.513099 * k)
                + 0.000023 * sin(331.55 + 3.592518 * k);
        return NEW_MOON_EPOCH + SYNODIC_MONTH * k + 0.0001337 * t2
                - 0.000000150 * t3 + 0.00000000073 * t4 + phase + planets;
    }

    // Meeus chapter 25: apparent solar longitude at the start of a Vietnamese civil day.
    private static int solarSector(long day) {
        double ut = day + JULIAN_UNIX_EPOCH - VIETNAM_OFFSET;
        double t = (ut + deltaT(ut) / 86400 - 2451545.0) / 36525;
        double mean = 280.46646 + t * (36000.76983 + 0.0003032 * t);
        double anomaly = 357.52911 + t * (35999.05029 - 0.0001537 * t);
        double center = (1.914602 - t * (0.004817 + 0.000014 * t)) * sin(anomaly)
                + (0.019993 - 0.000101 * t) * sin(2 * anomaly) + 0.000289 * sin(3 * anomaly);
        double apparent = mean + center - 0.00569 - 0.00478 * sin(125.04 - 1934.136 * t);
        return Math.floorMod((int) Math.floor(apparent / 30), 12);
    }

    // Espenak & Meeus, NASA: piecewise polynomial approximation in seconds.
    private static double deltaT(double jd) {
        double y = 2000 + (jd - 2451545.0) / 365.2425;
        if (y < 1900) {
            double t = y - 1860;
            return 7.62 + t * (0.5737 + t * (-0.251754 + t * (0.01680668
                    + t * (-0.0004473624 + t / 233174))));
        }
        if (y < 1920) {
            double t = y - 1900;
            return -2.79 + t * (1.494119 + t * (-0.0598939 + t * (0.0061966 - 0.000197 * t)));
        }
        if (y < 1941) {
            double t = y - 1920;
            return 21.20 + t * (0.84493 + t * (-0.076100 + 0.0020936 * t));
        }
        if (y < 1961) {
            double t = y - 1950;
            return 29.07 + t * (0.407 + t * (-1.0 / 233 + t / 2547));
        }
        if (y < 1986) {
            double t = y - 1975;
            return 45.45 + t * (1.067 + t * (-1.0 / 260 - t / 718));
        }
        if (y < 2005) {
            double t = y - 2000;
            return 63.86 + t * (0.3345 + t * (-0.060374 + t * (0.0017275
                    + t * (0.000651814 + 0.00002373599 * t))));
        }
        if (y < 2050) {
            double t = y - 2000;
            return 62.92 + t * (0.32217 + 0.005589 * t);
        }
        double u = (y - 1820) / 100;
        return -20 + 32 * u * u - 0.5628 * (2150 - y);
    }

    private static double sin(double degrees) {
        return Math.sin(Math.toRadians(degrees));
    }
}
