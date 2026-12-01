package com.mamu.myplanner;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent in) {
        int id = in.getIntExtra("id", 0);
        int h = in.getIntExtra("h", 0);
        int m = in.getIntExtra("m", 0);
        int days = in.getIntExtra("days", 127);
        String title = in.getStringExtra("title");
        String body = in.getStringExtra("body");

        int bit = 1 << (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1);
        if ((days & bit) != 0) show(ctx, id, title, body);

        AlarmScheduler.schedule(ctx, id, h, m, days, title, body);
    }

    private void show(Context ctx, int id, String title, String body) {
        Intent open = new Intent(ctx, MainActivity.class);
        int fl = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) fl |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(ctx, id, open, fl);

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(ctx, "planner");
        else b = new Notification.Builder(ctx);

        b.setContentTitle(title == null ? "প্ল্যানার" : title)
         .setContentText(body == null ? "" : body)
         .setSmallIcon(R.drawable.ic_launcher)
         .setAutoCancel(true)
         .setContentIntent(pi);

        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(id, b.build());
    }
}
