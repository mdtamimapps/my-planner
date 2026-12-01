package com.mamu.myplanner;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.Map;

public class AlarmScheduler {
    static final String PREFS = "planner_alarms";

    static PendingIntent pi(Context ctx, int id, int h, int m, int days, String title, String body) {
        Intent i = new Intent(ctx, AlarmReceiver.class);
        i.putExtra("id", id); i.putExtra("h", h); i.putExtra("m", m);
        i.putExtra("days", days); i.putExtra("title", title); i.putExtra("body", body);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(ctx, id, i, flags);
    }

    static long nextTrigger(int h, int m, int days, long now) {
        if (days == 0) days = 127;
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(now);
        c.set(Calendar.HOUR_OF_DAY, h);
        c.set(Calendar.MINUTE, m);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        for (int i = 0; i < 8; i++) {
            int bit = 1 << (c.get(Calendar.DAY_OF_WEEK) - 1);
            if (c.getTimeInMillis() > now && (days & bit) != 0) return c.getTimeInMillis();
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        return c.getTimeInMillis();
    }

    static void schedule(Context ctx, int id, int h, int m, int days, String title, String body) {
        if (days == 0) days = 127;
        store(ctx, id, h, m, days, title, body);

        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent p = pi(ctx, id, h, m, days, title, body);
        long at = nextTrigger(h, m, days, System.currentTimeMillis());

        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
            else
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        }
    }

    static void cancel(Context ctx, int id) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi(ctx, id, 0, 0, 127, "", ""));
        prefs(ctx).edit().remove(String.valueOf(id)).apply();
    }

    static void restoreAll(Context ctx) {
        for (Map.Entry<String, ?> e : prefs(ctx).getAll().entrySet()) {
            try {
                JSONObject o = new JSONObject(String.valueOf(e.getValue()));
                schedule(ctx, Integer.parseInt(e.getKey()), o.getInt("h"), o.getInt("m"),
                        o.getInt("d"), o.getString("t"), o.getString("b"));
            } catch (Exception ignored) {}
        }
    }

    private static void store(Context ctx, int id, int h, int m, int days, String t, String b) {
        try {
            JSONObject o = new JSONObject();
            o.put("h", h); o.put("m", m); o.put("d", days); o.put("t", t); o.put("b", b);
            prefs(ctx).edit().putString(String.valueOf(id), o.toString()).apply();
        } catch (Exception ignored) {}
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
