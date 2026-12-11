package com.jericho.wol;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.IBinder;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class WakeService extends Service {

    static final String CHANNEL_ID = "lanwake_service";
    static final int NOTIF_ID = 1;
    static final long INTERVAL_MS = 60_000; // 1 minute
    private Thread worker;
    private volatile boolean running = true;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        Notification notif = buildNotification("Ready — will send every 60s");
        startForeground(NOTIF_ID, notif);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (worker == null) {
            worker = new Thread(new WakeLoop());
            worker.start();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        if (worker != null) worker.interrupt();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    private class WakeLoop implements Runnable {
        public void run() {
            while (running) {
                String mac = getSharedPreferences("service", MODE_PRIVATE)
                        .getString("active_mac", "F8:B1:56:BC:C1:63");
                byte[] packet = MainActivity.buildMagicPacket(mac);
                if (packet != null) {
                    List<InetAddress> targets = getTargets();
                    int sent = sendBurst(packet, targets);
                    final String text = "Sent ×" + sent + " → " + mac + "  (every 60s)";
                    updateNotification(text);
                }
                try {
                    Thread.sleep(INTERVAL_MS);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    private List<InetAddress> getTargets() {
        List<InetAddress> targets = new ArrayList<>();
        try {
            targets.add(InetAddress.getByName("255.255.255.255"));
            WifiManager wifi = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            int ip = wifi.getConnectionInfo().getIpAddress();
            if (ip != 0) {
                int subnet = ip & 0xFFFFFF00;
                targets.add(InetAddress.getByAddress(new byte[]{
                        (byte) (subnet >> 24 & 0xFF), (byte) (subnet >> 16 & 0xFF),
                        (byte) (subnet >> 8 & 0xFF), (byte) 0xFF}));
            }
        } catch (Exception ignored) {}
        return targets;
    }

    static int sendBurst(byte[] packet, List<InetAddress> targets) {
        int sent = 0;
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            for (int r = 0; r < 2; r++) {
                for (InetAddress addr : targets) {
                    try {
                        socket.send(new DatagramPacket(packet, packet.length, addr, 9));
                        sent++;
                    } catch (Exception ignored) {}
                }
                try { Thread.sleep(150); } catch (InterruptedException ignored) { return sent; }
            }
        } catch (Exception ignored) {}
        return sent;
    }

    private void createChannel() {
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                "Background wake service", NotificationManager.IMPORTANCE_LOW);
        ch.setDescription("Sends Wake-on-LAN packets every minute");
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
    }

    private Notification buildNotification(String text) {
        Notification.Builder b;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(this, CHANNEL_ID);
        } else {
            b = new Notification.Builder(this);
        }
        return b.setContentTitle("LAN Wake — running")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify(NOTIF_ID, buildNotification(text));
    }
}
