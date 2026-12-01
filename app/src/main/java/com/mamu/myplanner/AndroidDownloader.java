package com.mamu.myplanner;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

public class AndroidDownloader {
    private final Context ctx;
    public AndroidDownloader(Context c) { ctx = c.getApplicationContext(); }

    @JavascriptInterface
    public void downloadFile(String url) {
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setTitle("Planner Update");
            request.setDescription("Downloading new version...");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "planner-update.apk");
            DownloadManager dm = (DownloadManager) ctx.getSystemService(Context.DOWNLOAD_SERVICE);
            dm.enqueue(request);
            Toast.makeText(ctx, "ডাউনলোড শুরু হয়েছে...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(ctx, "ডাউনলোড ব্যর্থ: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
