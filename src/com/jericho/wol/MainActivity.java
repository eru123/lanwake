package com.jericho.wol;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final String DEFAULT_MAC = "F8:B1:56:BC:C1:63"; // Dell OptiPlex 9020 (eno1)


    private EditText macInput;
    private EditText nameInput;
    private LinearLayout savedList;
    private TextView savedHeader;
    private Switch serviceSwitch;
    private static final int NOTIF_PERM_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("LAN Wake");
        title.setTextSize(22);
        title.setPadding(0, 0, 0, pad);
        root.addView(title);

        TextView nameLabel = new TextView(this);
        nameLabel.setText("Name (optional)");
        root.addView(nameLabel);
        nameInput = new EditText(this);
        nameInput.setHint("Dell 9020");
        root.addView(nameInput);

        TextView macLabel = new TextView(this);
        macLabel.setText("MAC address");
        root.addView(macLabel);
        macInput = new EditText(this);
        macInput.setText(DEFAULT_MAC);
        root.addView(macInput);

        Button wakeBtn = new Button(this);
        wakeBtn.setText("Wake");
        wakeBtn.setAllCaps(false);
        wakeBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { wake(); }
        });
        root.addView(wakeBtn);

        Button saveBtn = new Button(this);
        saveBtn.setText("Save device");
        saveBtn.setAllCaps(false);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { saveDevice(); }
        });
        root.addView(saveBtn);

        savedList = new LinearLayout(this);
        savedList.setOrientation(LinearLayout.VERTICAL);
        savedList.setPadding(0, pad, 0, 0);
        root.addView(savedList);
        savedHeader = new TextView(this);
        savedHeader.setTextSize(14);
        savedList.addView(savedHeader);
        refreshList();

        TextView svcLabel = new TextView(this);
        svcLabel.setText("Background service — auto-send wake every 60s");
        svcLabel.setPadding(0, pad, 0, 0);
        root.addView(svcLabel);
        serviceSwitch = new Switch(this);
        serviceSwitch.setText("");
        serviceSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean isChecked) {
                toggleService(isChecked);
            }
        });
        root.addView(serviceSwitch);
        serviceSwitch.setChecked(isServiceRunning());

        macInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {}
        });

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void wake() {
        String mac = macInput.getText().toString().trim();
        final byte[] packet = buildMagicPacket(mac);
        if (packet == null) {
            toast("Invalid MAC — use AA:BB:CC:DD:EE:FF");
            return;
        }
        final List<InetAddress> targets = new ArrayList<>();
        try {
            // 1) limited broadcast
            targets.add(InetAddress.getByName("255.255.255.255"));
            // 2) subnet broadcast (phone's wifi subnet)
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            int ip = wifi.getConnectionInfo().getIpAddress();
            if (ip != 0) {
                int subnet = ip & 0xFFFFFF00;
                targets.add(InetAddress.getByAddress(new byte[]{
                        (byte) (subnet >> 24 & 0xFF), (byte) (subnet >> 16 & 0xFF),
                        (byte) (subnet >> 8 & 0xFF), (byte) 0xFF}));
            }
        } catch (Exception ignored) {}

        new Thread(new SendTask(packet, targets)).start();
    }

    private class SendTask implements Runnable {
        private final byte[] packet;
        private final List<InetAddress> targets;
        SendTask(byte[] packet, List<InetAddress> targets) {
            this.packet = packet;
            this.targets = targets;
        }
        public void run() {
            final String result = sendAll(packet, targets);
            runOnUiThread(new ToastTask(result));
        }
    }

    private class ToastTask implements Runnable {
        private final String msg;
        ToastTask(String msg) { this.msg = msg; }
        public void run() { toast(msg); }
    }

    private String sendAll(byte[] packet, List<InetAddress> targets) {
        int sent = 0, rounds = 3;
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            for (int r = 0; r < rounds; r++) {
                for (InetAddress addr : targets) {
                    try {
                        socket.send(new DatagramPacket(packet, packet.length, addr, 9));
                        sent++;
                    } catch (Exception ignored) {}
                }
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
            return sent > 0 ? "Magic packet sent ×" + sent + " → " + macInput.getText() +
                    "\nIf it doesn't wake: check BIOS Wake-on-LAN setting" : "Send failed — check Wi-Fi";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    static byte[] buildMagicPacket(String macStr) {
        if (macStr == null) return null;
        String clean = macStr.replace(":", "").replace("-", "").trim();
        if (!clean.matches("(?i)[0-9a-f]{12}")) return null;
        byte[] mac = new byte[6];
        for (int i = 0; i < 6; i++) {
            mac[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
        }
        byte[] packet = new byte[102];
        for (int i = 0; i < 6; i++) packet[i] = (byte) 0xFF;
        for (int i = 0; i < 16; i++) System.arraycopy(mac, 0, packet, 6 + i * 6, 6);
        return packet;
    }


    private void toggleService(boolean on) {
        // persist the MAC the service will use (separate prefs file — NOT the device list)
        String mac = macInput.getText().toString().trim()
                .replace(":", "").replace("-", "").toUpperCase();
        if (on && !mac.matches("[0-9A-F]{12}")) {
            toast("Invalid MAC — fix it before enabling service");
            serviceSwitch.setChecked(false);
            return;
        }
        if (on) {
            getSharedPreferences("service", MODE_PRIVATE).edit()
                    .putString("active_mac", mac).apply();
            if (Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                            != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},
                        NOTIF_PERM_REQUEST);
            }
            Intent svc = new Intent(this, WakeService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(svc);
            } else {
                startService(svc);
            }
            toast("Service started — sends every 60s");
        } else {
            stopService(new Intent(this, WakeService.class));
            toast("Service stopped");
        }
    }

    private boolean isServiceRunning() {
        android.app.ActivityManager am = (android.app.ActivityManager)
                getSystemService(Context.ACTIVITY_SERVICE);
        for (android.app.ActivityManager.RunningServiceInfo s :
                am.getRunningServices(Integer.MAX_VALUE)) {
            if (WakeService.class.getName().equals(s.service.getClassName())) return true;
        }
        return false;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void saveDevice() {
        String mac = macInput.getText().toString().trim().replace(":", "").replace("-", "").toUpperCase();
        String name = nameInput.getText().toString().trim();
        if (!mac.matches("[0-9A-F]{12}")) { toast("Invalid MAC"); return; }
        getSharedPreferences("devices", MODE_PRIVATE)
                .edit().putString(mac, name.isEmpty() ? mac : name).apply();
        refreshList();
        toast("Saved");
    }

    private void deleteDevice(final String mac) {
        getSharedPreferences("devices", MODE_PRIVATE).edit().remove(mac).apply();
        refreshList();
        toast("Removed " + mac);
    }

    private void loadDevice(String mac, String name) {
        // pretty-format: F8B156BCC163 -> F8:B1:56:BC:C1:63
        StringBuilder pretty = new StringBuilder();
        for (int i = 0; i < mac.length(); i += 2) {
            if (i > 0) pretty.append(':');
            pretty.append(mac.substring(i, i + 2));
        }
        macInput.setText(pretty.toString());
        nameInput.setText(mac.equals(name) ? "" : name);
    }

    private void refreshList() {
        savedList.removeAllViews();
        savedList.addView(savedHeader);
        java.util.Map<String, ?> devices =
                getSharedPreferences("devices", MODE_PRIVATE).getAll();
        if (devices.isEmpty()) {
            savedHeader.setText("Saved devices: (none)");
            return;
        }
        savedHeader.setText("Saved devices: (tap to load, ✕ to remove)");
        for (java.util.Map.Entry<String, ?> e : devices.entrySet()) {
            final String mac = e.getKey();
            final String name = e.getValue().toString();
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView label = new TextView(this);
            label.setText((name.equals(mac) ? "" : name + "  ") + formatMac(mac));
            label.setTextSize(15);
            label.setPadding(0, 12, 0, 12);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            label.setLayoutParams(lp);
            label.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { loadDevice(mac, name); }
            });
            row.addView(label);

            Button del = new Button(this);
            del.setText("✕");
            del.setAllCaps(false);
            del.setPadding(24, 0, 24, 0);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            del.setLayoutParams(dlp);
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { deleteDevice(mac); }
            });
            row.addView(del);
            savedList.addView(row);
        }
    }

    private static String formatMac(String mac) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mac.length(); i += 2) {
            if (i > 0) sb.append(':');
            sb.append(mac.substring(i, i + 2));
        }
        return sb.toString();
    }
}
