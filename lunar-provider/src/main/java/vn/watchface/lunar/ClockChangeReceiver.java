package vn.watchface.lunar;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester;

public final class ClockChangeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        ComplicationDataSourceUpdateRequester.create(
                context, new ComponentName(context, LunarComplicationService.class)).requestUpdateAll();
    }
}
