package vn.watchface.lunar;

import android.os.RemoteException;
import android.util.Log;

import androidx.wear.watchface.complications.data.ComplicationData;
import androidx.wear.watchface.complications.data.ComplicationType;
import androidx.wear.watchface.complications.data.LongTextComplicationData;
import androidx.wear.watchface.complications.data.PlainComplicationText;
import androidx.wear.watchface.complications.data.TimeRange;
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService;
import androidx.wear.watchface.complications.datasource.ComplicationDataTimeline;
import androidx.wear.watchface.complications.datasource.ComplicationRequest;
import androidx.wear.watchface.complications.datasource.TimeInterval;
import androidx.wear.watchface.complications.datasource.TimelineEntry;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class LunarComplicationService extends ComplicationDataSourceService {
    private static final int TIMELINE_DAYS = 4;

    @Override
    public ComplicationData getPreviewData(ComplicationType type) {
        return type == ComplicationType.LONG_TEXT ? placeholder() : null;
    }

    @Override
    public void onComplicationRequest(ComplicationRequest request, ComplicationRequestListener listener) {
        try {
            sendData(request, listener);
        } catch (RemoteException exception) {
            Log.w("LunarComplication", "Complication host disconnected", exception);
        }
    }

    private static void sendData(ComplicationRequest request, ComplicationRequestListener listener)
            throws RemoteException {
        if (request.getComplicationType() != ComplicationType.LONG_TEXT) {
            listener.onComplicationData(null);
            return;
        }
        LocalDate today = VietnamDay.at(Instant.now());
        if (!LunarCalendar.supports(today)) {
            listener.onComplicationData(placeholder());
            return;
        }
        List<TimelineEntry> entries = new ArrayList<>(TIMELINE_DAYS);
        for (int offset = 0; offset < TIMELINE_DAYS; offset++) {
            LocalDate date = today.plusDays(offset);
            if (!LunarCalendar.supports(date)) {
                break;
            }
            Instant start = VietnamDay.start(date);
            Instant end = VietnamDay.start(date.plusDays(1));
            entries.add(new TimelineEntry(new TimeInterval(start, end), dataFor(date).build()));
        }
        ComplicationData fallback = dataFor(today)
                .setValidTimeRange(TimeRange.between(VietnamDay.start(today),
                        VietnamDay.start(today.plusDays(1)).minusMillis(1)))
                .build();
        listener.onComplicationDataTimeline(new ComplicationDataTimeline(fallback, entries));
    }

    private static LongTextComplicationData.Builder dataFor(LocalDate date) {
        LunarDate lunar = LunarCalendar.fromGregorian(date);
        String day = String.format(Locale.ROOT, "%02d/%02d%s", lunar.day(), lunar.month(),
                lunar.leapMonth() ? " nhuận" : "");
        String year = CanChiUtils.yearName(lunar.year());
        return new LongTextComplicationData.Builder(text(day), text("Âm lịch " + day + ", " + year))
                .setTitle(text(year));
    }

    private static ComplicationData placeholder() {
        return new LongTextComplicationData.Builder(text("—"), text("Chưa có lịch âm")).build();
    }

    private static PlainComplicationText text(String value) {
        return new PlainComplicationText.Builder(value).build();
    }
}
