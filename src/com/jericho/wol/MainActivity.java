package com.jericho.wol;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {

    private static final int NOTIF_PERM_REQUEST = 101;
    private static final String PREFS_DEVICES = "devices";   // MAC (12 hex) -> name
    private static final String PREFS_UI = "ui";
    private static final String KEY_SELECTED = "selected_mac";

    static final class Device {
        final String mac;   // 12 upper-case hex digits
        final String name;
        Device(String mac, String name) { this.mac = mac; this.name = name; }
        boolean hasName() { return name != null && !name.isEmpty() && !name.equals(mac); }
        String label() { return hasName() ? name : "Unnamed device"; }
    }

    private Palette p;
    private float density;
    private Typeface medium, bold, mono;

    private LinearLayout content;
    private FrameLayout heroHolder;
    private LinearLayout deviceList;
    private TextView deviceCount;
    private LinearLayout devicesHeader;
    private ImageView netIcon;
    private TextView netText;
    private View keepCard;
    private Switch keepSwitch;
    private TextView keepDesc;

    // hero widgets (rebuilt with the hero)
    private View powerButton, pulseRing;
    private ImageView statusIcon;
    private TextView statusText;
    private ValueAnimator pulse;

    private final List<Device> devices = new ArrayList<>();
    private String selectedMac;
    private boolean suppressSwitch;
    private ConnectivityManager.NetworkCallback netCallback;

    // ───────────────────────────── lifecycle ─────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        p = Palette.of(this);
        setTheme(p.dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        density = getResources().getDisplayMetrics().density;
        medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        bold = Typeface.create("sans-serif", Typeface.BOLD);
        mono = medium; // MACs use tabular figures (see macText), not a monospace font

        setupWindow();
        loadDevices();
        selectedMac = getSharedPreferences(PREFS_UI, MODE_PRIVATE).getString(KEY_SELECTED, null);
        if (find(selectedMac) == null) selectedMac = devices.isEmpty() ? null : devices.get(0).mac;

        setContentView(buildScreen());
        render();
        updateNetwork();
        registerNetworkCallback();
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncSwitch();
        updateNetwork();
    }

    @Override
    protected void onDestroy() {
        stopPulse();
        if (netCallback != null) {
            try {
                ((ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE))
                        .unregisterNetworkCallback(netCallback);
            } catch (Exception ignored) {}
        }
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    private void setupWindow() {
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(p.bg);
        w.setBackgroundDrawable(new ColorDrawable(p.bg));
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        if (!p.dark) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        w.getDecorView().setSystemUiVisibility(flags);
    }

    // ───────────────────────────── layout ─────────────────────────────

    private View buildScreen() {
        final ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(p.bg);
        scroll.setVerticalScrollBarEnabled(false);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        final int side = dp(20);
        content.setPadding(side, dp(12), side, dp(28));
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Pad for the status bar / navigation bar (we draw edge-to-edge).
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @SuppressWarnings("deprecation")
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        // Header
        LinearLayout header = row();
        header.setPadding(0, dp(12), 0, 0);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("LAN Wake", 30, p.text, bold);
        title.setLetterSpacing(-0.02f);
        titles.addView(title);
        LinearLayout net = row();
        net.setPadding(0, dp(2), 0, 0);
        netIcon = new ImageView(this);
        net.addView(netIcon, new LinearLayout.LayoutParams(dp(15), dp(15)));
        netText = text("", 13, p.textMuted, medium);
        netText.setPadding(dp(7), 0, 0, 0);
        net.addView(netText);
        titles.addView(net);
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View add = iconCircle(IconDrawable.PLUS, p.text, p.surface, p.stroke, 48, 22);
        add.setContentDescription("Add device");
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showEditor(null); }
        });
        header.addView(add);
        content.addView(header);

        // Hero card
        heroHolder = new FrameLayout(this);
        content.addView(heroHolder, marginTop(20));

        // Devices section
        devicesHeader = row();
        devicesHeader.setPadding(dp(2), 0, 0, dp(12));
        devicesHeader.addView(text("Devices", 17, p.text, bold));
        deviceCount = text("", 12, p.textMuted, medium);
        deviceCount.setPadding(dp(9), dp(2), dp(9), dp(2));
        deviceCount.setBackground(round(p.surfaceAlt, 99, 0, 0));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(8);
        devicesHeader.addView(deviceCount, clp);
        content.addView(devicesHeader, marginTop(26));

        deviceList = new LinearLayout(this);
        deviceList.setOrientation(LinearLayout.VERTICAL);
        content.addView(deviceList);

        // Keep awake
        keepCard = buildKeepCard();
        content.addView(keepCard, marginTop(6));

        // Tip
        content.addView(buildTip("Wake-on-LAN only works on your local network. If a computer "
                + "doesn't wake, enable Wake-on-LAN in its BIOS/UEFI and network adapter settings."),
                marginTop(14));

        // Version
        TextView ver = text("LAN Wake " + versionName(), 12, p.textMuted, null);
        ver.setGravity(Gravity.CENTER);
        ver.setAlpha(0.7f);
        content.addView(ver, marginTop(20));

        return scroll;
    }

    private View buildKeepCard() {
        LinearLayout card = row();
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(round(p.surface, 22, 1, p.stroke));

        FrameLayout tile = new FrameLayout(this);
        tile.setBackground(round(p.accentSoft, 12, 0, 0));
        ImageView ic = new ImageView(this);
        ic.setImageDrawable(new IconDrawable(IconDrawable.CLOCK, p.accent));
        tile.addView(ic, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        card.addView(tile, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(14), 0, dp(12), 0);
        texts.addView(text("Keep awake", 16, p.text, medium));
        keepDesc = text("", 13, p.textMuted, null);
        keepDesc.setLineSpacing(0, 1.1f);
        keepDesc.setPadding(0, dp(2), 0, 0);
        texts.addView(keepDesc);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        keepSwitch = new Switch(this);
        int[][] states = {{android.R.attr.state_checked}, {}};
        keepSwitch.setThumbTintList(new ColorStateList(states, new int[]{Color.WHITE,
                p.dark ? Color.parseColor("#C9CED6") : Color.WHITE}));
        keepSwitch.setTrackTintList(new ColorStateList(states, new int[]{p.accent,
                p.dark ? p.stroke : Color.parseColor("#C5CBD3")}));
        keepSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) {
                if (!suppressSwitch) toggleService(on);
            }
        });
        card.addView(keepSwitch);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (keepSwitch.isEnabled()) keepSwitch.toggle(); }
        });
        return card;
    }

    private View buildTip(String msg) {
        LinearLayout tip = new LinearLayout(this);
        tip.setOrientation(LinearLayout.HORIZONTAL);
        tip.setPadding(dp(14), dp(14), dp(14), dp(14));
        tip.setBackground(round(p.surfaceAlt, 18, 0, 0));
        ImageView ic = new ImageView(this);
        ic.setImageDrawable(new IconDrawable(IconDrawable.INFO, p.textMuted));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(18), dp(18));
        ilp.topMargin = dp(1);
        tip.addView(ic, ilp);
        TextView t = text(msg, 12.5f, p.textMuted, null);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(dp(12), 0, 0, 0);
        tip.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return tip;
    }

    // ───────────────────────────── rendering ─────────────────────────────

    private void render() {
        renderHero();
        renderDevices();
        syncSwitch();
    }

    private void renderHero() {
        stopPulse();
        heroHolder.removeAllViews();
        powerButton = null;
        Device sel = find(selectedMac);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(round(p.surface, 28, 1, p.stroke));
        heroHolder.addView(card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (sel == null) {
            card.setPadding(dp(24), dp(32), dp(24), dp(28));
            FrameLayout tile = new FrameLayout(this);
            tile.setBackground(oval(p.accentSoft));
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(new IconDrawable(IconDrawable.DESKTOP, p.accent));
            tile.addView(ic, new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER));
            card.addView(tile, new LinearLayout.LayoutParams(dp(64), dp(64)));

            TextView t = text("Add your first device", 19, p.text, bold);
            t.setGravity(Gravity.CENTER);
            card.addView(t, marginTop(16));
            TextView b = text("Save a computer by its MAC address, then wake it with one tap.",
                    14, p.textMuted, null);
            b.setGravity(Gravity.CENTER);
            b.setLineSpacing(0, 1.15f);
            card.addView(b, marginTop(6));

            TextView btn = pillButton("Add device", true);
            btn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showEditor(null); }
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(180), dp(50));
            blp.topMargin = dp(22);
            card.addView(btn, blp);
            return;
        }

        card.setPadding(dp(22), dp(22), dp(22), dp(20));
        TextView label = text("READY TO WAKE", 11, p.textMuted, medium);
        label.setLetterSpacing(0.12f);
        label.setGravity(Gravity.CENTER);
        card.addView(label);

        TextView name = text(sel.label(), 24, p.text, bold);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(name, marginTop(6));

        TextView mac = macText(sel.mac, 14);
        mac.setGravity(Gravity.CENTER);
        card.addView(mac, marginTop(4));

        // Power button with halo
        FrameLayout pw = new FrameLayout(this);
        pw.setClipChildren(false);
        pulseRing = new View(this);
        pulseRing.setBackground(oval(p.accent));
        pulseRing.setAlpha(p.dark ? 0.14f : 0.12f);
        pw.addView(pulseRing, new FrameLayout.LayoutParams(dp(168), dp(168), Gravity.CENTER));
        View halo = new View(this);
        halo.setBackground(oval(p.accentSoft));
        pw.addView(halo, new FrameLayout.LayoutParams(dp(152), dp(152), Gravity.CENTER));

        FrameLayout btn = new FrameLayout(this);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(Palette.withAlpha(p.onAccent, 0.25f)),
                oval(p.accent), null));
        btn.setElevation(dp(8));
        if (Build.VERSION.SDK_INT >= 28) {
            btn.setOutlineSpotShadowColor(p.accent);
            btn.setOutlineAmbientShadowColor(p.accent);
        }
        ImageView pi = new ImageView(this);
        pi.setImageDrawable(new IconDrawable(IconDrawable.POWER, p.onAccent, 2.2f));
        btn.addView(pi, new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER));
        btn.setContentDescription("Wake " + sel.label());
        final Device target = sel;
        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { wake(target); }
        });
        pw.addView(btn, new FrameLayout.LayoutParams(dp(120), dp(120), Gravity.CENTER));
        powerButton = btn;
        LinearLayout.LayoutParams pwlp = new LinearLayout.LayoutParams(dp(176), dp(176));
        pwlp.topMargin = dp(14);
        card.addView(pw, pwlp);

        LinearLayout status = row();
        status.setGravity(Gravity.CENTER);
        statusIcon = new ImageView(this);
        statusIcon.setVisibility(View.GONE);
        LinearLayout.LayoutParams silp = new LinearLayout.LayoutParams(dp(16), dp(16));
        silp.rightMargin = dp(7);
        status.addView(statusIcon, silp);
        statusText = text("Tap to send a magic packet", 14, p.textMuted, medium);
        status.addView(statusText);
        card.addView(status, marginTop(12));
    }

    private void renderDevices() {
        deviceList.removeAllViews();
        devicesHeader.setVisibility(devices.isEmpty() ? View.GONE : View.VISIBLE);
        deviceCount.setText(String.valueOf(devices.size()));
        for (final Device d : devices) {
            boolean sel = d.mac.equals(selectedMac);
            LinearLayout r = row();
            int pad = sel ? dp(13) - dp(1) : dp(13);
            r.setPadding(sel ? dp(13) : dp(14), pad, sel ? dp(9) : dp(10), pad);
            r.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple),
                    round(p.surface, 20, sel ? 2 : 1, sel ? p.accent : p.stroke),
                    round(Color.WHITE, 20, 0, 0)));

            FrameLayout av = new FrameLayout(this);
            av.setBackground(oval(sel ? p.accent : p.surfaceAlt));
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(new IconDrawable(IconDrawable.DESKTOP, sel ? p.onAccent : p.textMuted));
            av.addView(ic, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
            r.addView(av, new LinearLayout.LayoutParams(dp(44), dp(44)));

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(dp(14), 0, dp(8), 0);
            TextView n = text(d.label(), 16, p.text, medium);
            n.setSingleLine(true);
            n.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(n);
            TextView m = macText(d.mac, 13);
            m.setPadding(0, dp(2), 0, 0);
            texts.addView(m);
            r.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            View more = iconCircle(IconDrawable.MORE, p.textMuted, Color.TRANSPARENT, 0, 40, 20);
            more.setContentDescription("Options for " + d.label());
            more.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showOptions(d); }
            });
            r.addView(more);

            View w = iconCircle(IconDrawable.POWER, p.accent, p.accentSoft, 0, 40, 20);
            w.setContentDescription("Wake " + d.label());
            w.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    select(d.mac);
                    wake(d);
                }
            });
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(dp(40), dp(40));
            wlp.leftMargin = dp(4);
            r.addView(w, wlp);

            r.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { select(d.mac); }
            });
            r.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    showOptions(d);
                    return true;
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(10);
            deviceList.addView(r, lp);
        }
    }

    private void updateKeepDesc() {
        Device sel = find(selectedMac);
        boolean on = WakeService.running;
        if (devices.isEmpty()) {
            keepDesc.setText("Add a device to re-send wake packets automatically.");
        } else if (on) {
            String name = getSharedPreferences(WakeService.PREFS, MODE_PRIVATE)
                    .getString(WakeService.KEY_NAME, sel != null ? sel.label() : "your device");
            keepDesc.setText("Sending to " + name + " every 60 seconds, even when the app is closed.");
        } else {
            keepDesc.setText("Re-send a wake packet every 60 seconds in the background.");
        }
        keepSwitch.setEnabled(!devices.isEmpty() || on);
        keepCard.setAlpha(keepSwitch.isEnabled() ? 1f : 0.6f);
    }

    private void syncSwitch() {
        if (keepSwitch == null) return;
        suppressSwitch = true;
        keepSwitch.setChecked(WakeService.running);
        suppressSwitch = false;
        updateKeepDesc();
    }

    private void updateNetwork() {
        if (netText == null) return;
        WolSender.LocalNet net = WolSender.localNet(this);
        if (net != null) {
            netIcon.setImageDrawable(new IconDrawable(IconDrawable.WIFI, p.textMuted, 2.2f));
            netText.setTextColor(p.textMuted);
            netText.setText(net.ip != null ? net.type + " · " + net.ip : net.type);
        } else {
            netIcon.setImageDrawable(new IconDrawable(IconDrawable.WIFI_OFF, p.warn, 2.2f));
            netText.setTextColor(p.warn);
            netText.setText("Not on Wi-Fi");
        }
    }

    private void registerNetworkCallback() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            netCallback = new ConnectivityManager.NetworkCallback() {
                @Override public void onAvailable(Network n) { postNet(); }
                @Override public void onLost(Network n) { postNet(); }
                @Override public void onLinkPropertiesChanged(Network n, LinkProperties lp) { postNet(); }
            };
            cm.registerDefaultNetworkCallback(netCallback);
        } catch (Exception ignored) {
            netCallback = null;
        }
    }

    private void postNet() {
        runOnUiThread(new Runnable() {
            public void run() { updateNetwork(); }
        });
    }

    // ───────────────────────────── actions ─────────────────────────────

    private void select(String mac) {
        if (mac != null && mac.equals(selectedMac)) return;
        selectedMac = mac;
        getSharedPreferences(PREFS_UI, MODE_PRIVATE).edit().putString(KEY_SELECTED, mac).apply();
        // If Keep awake is on, it follows the selected device.
        Device d = find(mac);
        if (WakeService.running && d != null) {
            getSharedPreferences(WakeService.PREFS, MODE_PRIVATE).edit()
                    .putString(WakeService.KEY_MAC, d.mac)
                    .putString(WakeService.KEY_NAME, d.hasName() ? d.name : WolSender.formatMac(d.mac)).apply();
            startWakeService(); // nudges the service to send now and refresh its notification
        }
        render();
    }

    private void wake(final Device d) {
        if (powerButton == null || statusText == null) return;
        powerButton.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        powerButton.setEnabled(false);
        setStatus(-1, "Waking…", p.textMuted);
        startPulse();
        final View btnAtStart = powerButton;
        new Thread(new Runnable() {
            public void run() {
                final int sent = WolSender.send(getApplicationContext(), d.mac, 3, 200);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (isFinishing() || powerButton != btnAtStart) return;
                        stopPulse();
                        powerButton.setEnabled(true);
                        if (sent > 0) {
                            String time = DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date());
                            setStatus(IconDrawable.CHECK, "Magic packet sent · " + time, p.accentText);
                        } else {
                            setStatus(IconDrawable.ALERT, "Couldn't send. Check your Wi-Fi.", p.danger);
                        }
                    }
                });
            }
        }).start();
    }

    private void setStatus(int icon, String msg, int color) {
        statusText.setText(msg);
        statusText.setTextColor(color);
        if (icon < 0) {
            statusIcon.setVisibility(View.GONE);
        } else {
            statusIcon.setImageDrawable(new IconDrawable(icon, color, 2.4f));
            statusIcon.setVisibility(View.VISIBLE);
        }
    }

    private void startPulse() {
        stopPulse();
        if (pulseRing == null) return;
        final View ring = pulseRing;
        pulse = ValueAnimator.ofFloat(0f, 1f);
        pulse.setDuration(1100);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                float v = (Float) a.getAnimatedValue();
                float s = 0.75f + 0.3f * v;
                ring.setScaleX(s);
                ring.setScaleY(s);
                ring.setAlpha(0.35f * (1f - v));
            }
        });
        pulse.start();
    }

    private void stopPulse() {
        if (pulse != null) {
            pulse.cancel();
            pulse = null;
        }
        if (pulseRing != null) {
            pulseRing.setScaleX(1f);
            pulseRing.setScaleY(1f);
            pulseRing.setAlpha(p.dark ? 0.14f : 0.12f);
        }
    }

    private void toggleService(boolean on) {
        if (on) {
            Device d = find(selectedMac);
            if (d == null) {
                syncSwitch();
                return;
            }
            getSharedPreferences(WakeService.PREFS, MODE_PRIVATE).edit()
                    .putString(WakeService.KEY_MAC, d.mac)
                    .putString(WakeService.KEY_NAME, d.hasName() ? d.name : WolSender.formatMac(d.mac)).apply();
            if (Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                            != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},
                        NOTIF_PERM_REQUEST);
            }
            startWakeService();
            WakeService.running = true;
        } else {
            stopService(new Intent(this, WakeService.class));
            WakeService.running = false;
        }
        updateKeepDesc();
    }

    private void startWakeService() {
        Intent svc = new Intent(this, WakeService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc);
        else startService(svc);
    }

    // ───────────────────────────── storage ─────────────────────────────

    private void loadDevices() {
        devices.clear();
        Map<String, ?> all = getSharedPreferences(PREFS_DEVICES, MODE_PRIVATE).getAll();
        for (Map.Entry<String, ?> e : all.entrySet()) {
            String mac = WolSender.normalizeMac(e.getKey());
            if (mac == null) continue;
            devices.add(new Device(mac, String.valueOf(e.getValue())));
        }
        Collections.sort(devices, new Comparator<Device>() {
            public int compare(Device a, Device b) { return a.label().compareToIgnoreCase(b.label()); }
        });
    }

    private Device find(String mac) {
        if (mac == null) return null;
        for (Device d : devices) if (d.mac.equals(mac)) return d;
        return null;
    }

    private void saveDevice(Device old, String mac, String name) {
        SharedPreferences.Editor e = getSharedPreferences(PREFS_DEVICES, MODE_PRIVATE).edit();
        if (old != null && !old.mac.equals(mac)) e.remove(old.mac);
        e.putString(mac, name.isEmpty() ? mac : name).apply();
        loadDevices();
        boolean wasSelected = old != null && old.mac.equals(selectedMac);
        if (old == null || wasSelected) {
            selectedMac = null; // force select() to persist + update service
            select(mac);
        } else {
            render();
        }
    }

    private void deleteDevice(Device d) {
        getSharedPreferences(PREFS_DEVICES, MODE_PRIVATE).edit().remove(d.mac).apply();
        loadDevices();
        String serviceMac = getSharedPreferences(WakeService.PREFS, MODE_PRIVATE)
                .getString(WakeService.KEY_MAC, null);
        if (WakeService.running && d.mac.equals(serviceMac)) {
            stopService(new Intent(this, WakeService.class));
            WakeService.running = false;
        }
        if (d.mac.equals(selectedMac)) {
            selectedMac = null;
            if (!devices.isEmpty()) {
                select(devices.get(0).mac);
                return;
            }
            getSharedPreferences(PREFS_UI, MODE_PRIVATE).edit().remove(KEY_SELECTED).apply();
        }
        render();
    }

    // ───────────────────────────── dialogs ─────────────────────────────

    /** Bottom sheet with a rounded top, dimmed background and slide-up animation. */
    private Dialog sheet(View body) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(22), dp(12), dp(22), dp(26));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.surface);
        float r = dp(28);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(bg);

        View grab = new View(this);
        grab.setBackground(round(p.stroke, 9, 0, 0));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(40), dp(4));
        glp.gravity = Gravity.CENTER_HORIZONTAL;
        glp.bottomMargin = dp(18);
        sheet.addView(grab, glp);
        sheet.addView(body);
        dlg.setContentView(sheet);

        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.setWindowAnimations(android.R.style.Animation_InputMethod);
            w.setDimAmount(0.45f);
            w.setNavigationBarColor(p.surface);
        }
        return dlg;
    }

    private void showOptions(final Device d) {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        TextView t = text(d.label(), 20, p.text, bold);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        body.addView(t);
        body.addView(macText(d.mac, 13), marginTop(2));

        final Dialog dlg = sheet(body);
        View edit = optionRow(IconDrawable.EDIT, "Edit device", p.text);
        edit.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); showEditor(d); }
        });
        body.addView(edit, marginTop(14));
        View del = optionRow(IconDrawable.TRASH, "Delete", p.danger);
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); confirmDelete(d); }
        });
        body.addView(del);
        dlg.show();
    }

    private View optionRow(int icon, String label, int color) {
        LinearLayout r = row();
        r.setPadding(dp(12), dp(14), dp(12), dp(14));
        r.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple), null,
                round(Color.WHITE, 14, 0, 0)));
        ImageView ic = new ImageView(this);
        ic.setImageDrawable(new IconDrawable(icon, color));
        r.addView(ic, new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView t = text(label, 16, color, medium);
        t.setPadding(dp(16), 0, 0, 0);
        r.addView(t);
        return r;
    }

    private void confirmDelete(final Device d) {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(text("Delete " + d.label() + "?", 20, p.text, bold));
        TextView sub = text("It will be removed from this phone. You can add it again anytime.",
                14, p.textMuted, null);
        sub.setLineSpacing(0, 1.15f);
        body.addView(sub, marginTop(6));
        final Dialog dlg = sheet(body);
        LinearLayout acts = actions();
        TextView cancel = pillButton("Cancel", false);
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); }
        });
        TextView ok = pillButton("Delete", true);
        ok.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple), round(p.danger, 99, 0, 0), null));
        ok.setTextColor(Color.WHITE);
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); deleteDevice(d); }
        });
        addActions(acts, cancel, ok);
        body.addView(acts, marginTop(22));
        dlg.show();
    }

    private void showEditor(final Device existing) {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(text(existing == null ? "Add device" : "Edit device", 21, p.text, bold));
        TextView sub = text("Save a computer you want to wake over your network.", 13.5f, p.textMuted, null);
        body.addView(sub, marginTop(4));

        body.addView(fieldLabel("Name"), marginTop(18));
        final EditText name = field("e.g. Office desktop", false);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        name.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});
        body.addView(name, fieldParams());

        body.addView(fieldLabel("MAC address"), marginTop(16));
        final EditText mac = field("AA:BB:CC:DD:EE:FF", true);
        mac.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        mac.setImeOptions(EditorInfo.IME_ACTION_DONE);
        body.addView(mac, fieldParams());

        final TextView help = text("Colons are added as you type. Find it with “ip link” on Linux "
                + "or “ipconfig /all” on Windows.", 12, p.textMuted, null);
        help.setLineSpacing(0, 1.15f);
        body.addView(help, marginTop(7));

        if (existing != null) {
            name.setText(existing.hasName() ? existing.name : "");
            mac.setText(WolSender.formatMac(existing.mac));
        }
        mac.addTextChangedListener(new MacFormatter(mac, help));

        final Dialog dlg = sheet(body);
        LinearLayout acts = actions();
        TextView cancel = pillButton("Cancel", false);
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); }
        });
        TextView save = pillButton(existing == null ? "Save device" : "Save changes", true);
        final Runnable submit = new Runnable() {
            public void run() {
                String m = WolSender.normalizeMac(mac.getText().toString());
                if (m == null) {
                    help.setText("Enter all 6 pairs, like AA:BB:CC:DD:EE:FF.");
                    help.setTextColor(p.danger);
                    mac.requestFocus();
                    mac.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    return;
                }
                dlg.dismiss();
                saveDevice(existing, m, name.getText().toString().trim());
            }
        };
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { submit.run(); }
        });
        mac.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent ev) {
                if (actionId == EditorInfo.IME_ACTION_DONE) { submit.run(); return true; }
                return false;
            }
        });
        addActions(acts, cancel, save);
        body.addView(acts, marginTop(22));

        Window w = dlg.getWindow();
        if (w != null) {
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        (existing == null ? name : mac).requestFocus();
        dlg.show();
    }

    /** Upper-cases, strips separators and re-inserts colons as the user types. */
    private final class MacFormatter implements TextWatcher {
        private final EditText field;
        private final TextView help;
        private final CharSequence helpText;
        private boolean busy;

        MacFormatter(EditText field, TextView help) {
            this.field = field;
            this.help = help;
            this.helpText = help.getText();
        }

        public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        public void onTextChanged(CharSequence s, int a, int b, int c) {}

        public void afterTextChanged(Editable s) {
            if (busy) return;
            String raw = s.toString();
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < raw.length() && hex.length() < 12; i++) {
                char ch = Character.toUpperCase(raw.charAt(i));
                if ((ch >= '0' && ch <= '9') || (ch >= 'A' && ch <= 'F')) hex.append(ch);
            }
            String formatted = WolSender.formatMac(hex.toString());
            if (!formatted.equals(raw)) {
                busy = true;
                s.replace(0, s.length(), formatted);
                field.setSelection(formatted.length());
                busy = false;
            }
            help.setText(helpText);
            help.setTextColor(p.textMuted);
        }
    }

    // ───────────────────────────── view helpers ─────────────────────────────

    private int dp(float v) { return Math.round(v * density); }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private TextView text(String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (tf != null) t.setTypeface(tf);
        return t;
    }

    /** MAC in the UI font with tabular (fixed-width) digits — Android's monospace spaces colons too wide. */
    private TextView macText(String mac, float sp) {
        TextView t = text(WolSender.formatMac(mac), sp, p.textMuted, medium);
        t.setFontFeatureSettings("tnum");
        t.setLetterSpacing(0.03f);
        return t;
    }

    private LinearLayout.LayoutParams marginTop(int dpTop) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpTop);
        return lp;
    }

    private GradientDrawable round(int color, float radiusDp, int strokeDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private View iconCircle(int icon, int iconColor, int bgColor, int strokeColor, int sizeDp, int iconDp) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable bg = oval(bgColor);
        if (strokeColor != 0) bg.setStroke(dp(1), strokeColor);
        f.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple), bg, oval(Color.WHITE)));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(new IconDrawable(icon, iconColor));
        f.addView(iv, new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp), Gravity.CENTER));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        f.setClickable(true);
        f.setFocusable(true);
        return f;
    }

    private TextView pillButton(String label, boolean primary) {
        TextView b = text(label, 15, primary ? p.onAccent : p.text, medium);
        b.setGravity(Gravity.CENTER);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple),
                round(primary ? p.accent : p.surfaceAlt, 99, 0, 0), null));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private LinearLayout actions() {
        LinearLayout acts = new LinearLayout(this);
        acts.setOrientation(LinearLayout.HORIZONTAL);
        return acts;
    }

    private void addActions(LinearLayout acts, View secondary, View primary) {
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, dp(50), 1f);
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(0, dp(50), 1f);
        b.leftMargin = dp(10);
        acts.addView(secondary, a);
        acts.addView(primary, b);
    }

    private TextView fieldLabel(String s) {
        return text(s, 13, p.text, medium);
    }

    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = dp(7);
        return lp;
    }

    private EditText field(String hint, boolean monospace) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, monospace ? 15 : 16);
        e.setTextColor(p.text);
        e.setHintTextColor(Palette.withAlpha(p.textMuted, 0.75f));
        e.setTypeface(medium);
        if (monospace) {
            e.setFontFeatureSettings("tnum");
            e.setLetterSpacing(0.03f);
        }
        e.setPadding(dp(14), 0, dp(14), 0);
        e.setGravity(Gravity.CENTER_VERTICAL);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, round(p.surface, 14, 2, p.accent));
        bg.addState(new int[]{}, round(p.surfaceAlt, 14, 1, p.stroke));
        e.setBackground(bg);
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(p.accent);
            cursor.setSize(dp(2), dp(20));
            e.setTextCursorDrawable(cursor);
        }
        return e;
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }
}
