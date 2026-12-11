package com.skiddph.lanwake;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.IBinder;

import java.text.DateFormat;
import java.util.Date;

/** Foreground service that re-sends the magic packet every 60 seconds ("Keep awake"). */
public class WakeService extends Service {

    static final String PREFS = "service";
    static final String KEY_MAC = "active_mac";
    static final String KEY_NAME = "active_name";
    static final String ACTION_STOP = "com.skiddph.lanwake.STOP";

    static final String CHANNEL_ID = "lanwake_service";
    static final int NOTIF_ID = 1;
    static final long INTERVAL_MS = 60_000;

    /** True while the service runs. The UI reads it to set the switch. */
    static volatile boolean running;

    private volatile Thread worker;
    private Icon smallIcon;

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        smallIcon = Icon.createWithBitmap(IconDrawable.bitmap(IconDrawable.POWER, Color.WHITE, 96));
        createChannel();
        Notification n = buildNotification("Starting…");
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_MAC, null) == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (worker == null || !worker.isAlive()) {
            worker = new Thread(new WakeLoop(), "lanwake-loop");
            worker.start();
        } else {
            worker.interrupt(); // device changed, so send now and do not wait for the next tick
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        if (worker != null) {
            Thread t = worker;
            worker = null;
            t.interrupt();
        }
        super.onDestroy();
    }

    /** Android 15 and later stop dataSync services after 6 hours a day. Stop cleanly at the limit. */
    public void onTimeout(int startId) {
        stopSelf();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    private class WakeLoop implements Runnable {
        public void run() {
            Thread me = Thread.currentThread();
            while (worker == me) {
                String mac = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_MAC, null);
                if (mac == null) { stopSelf(); return; }
                int sent = WolSender.send(getApplicationContext(), mac, 2, 150);
                String time = DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date());
                updateNotification(sent > 0
                        ? "Last packet sent " + time + " · every 60 s"
                        : "Couldn't send at " + time + ". Check your Wi-Fi.");
                try {
                    Thread.sleep(INTERVAL_MS);
                } catch (InterruptedException e) {
                    if (worker != me) return; // stopped. If not, loop and send at once.
                }
            }
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                "Keep awake", NotificationManager.IMPORTANCE_LOW);
        ch.setDescription("Shown while LAN Wake re-sends wake packets in the background");
        ch.setShowBadge(false);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
    }

    @SuppressWarnings("deprecation")
    private Notification buildNotification(String text) {
        String name = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_NAME, "your device");

        Intent open = new Intent(this, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Intent stop = new Intent(this, WakeService.class).setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stop,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        b.setContentTitle("Keeping " + name + " awake")
                .setContentText(text)
                .setSmallIcon(smallIcon)
                .setColor(Color.parseColor("#0FAF7E"))
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(smallIcon, "Stop", stopPi).build())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(Notification.CATEGORY_SERVICE);
        if (Build.VERSION.SDK_INT < 26) b.setPriority(Notification.PRIORITY_LOW);
        return b.build();
    }

    private void updateNotification(String text) {
        if (!running) return;
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                .notify(NOTIF_ID, buildNotification(text));
    }
}
