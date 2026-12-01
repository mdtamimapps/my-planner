package com.mamu.myplanner;

import android.content.Context;
import android.webkit.JavascriptInterface;

public class Bridge {
    private final Context ctx;
    Bridge(Context c) { ctx = c.getApplicationContext(); }

    @JavascriptInterface
    public void scheduleDaily(int id, int hour, int minute, int days, String title, String body) {
        AlarmScheduler.schedule(ctx, id, hour, minute, days, title, body);
    }

    @JavascriptInterface
    public void cancel(int id) { AlarmScheduler.cancel(ctx, id); }
}
