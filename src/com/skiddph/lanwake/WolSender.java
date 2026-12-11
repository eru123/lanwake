package com.skiddph.lanwake;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

/** Magic-packet building, MAC helpers and LAN discovery shared by the UI and the service. */
final class WolSender {

    private WolSender() {}

    /** The phone's current local network (Wi-Fi or Ethernet), or null if it isn't on one. */
    static final class LocalNet {
        final Network network;
        final String type;        // "Wi-Fi" or "Ethernet"
        final String ip;          // for example 192.168.1.42, or null
        final InetAddress broadcast; // subnet broadcast, or null

        LocalNet(Network network, String type, String ip, InetAddress broadcast) {
            this.network = network;
            this.type = type;
            this.ip = ip;
            this.broadcast = broadcast;
        }
    }

    /** Returns 12 upper-case hex digits, or null if the input isn't a valid MAC. */
    static String normalizeMac(String input) {
        if (input == null) return null;
        String clean = input.replace(":", "").replace("-", "").replace(".", "")
                .replace(" ", "").trim().toUpperCase();
        return clean.matches("[0-9A-F]{12}") ? clean : null;
    }

    /** Formats F8B156BCC163 as F8:B1:56:BC:C1:63. Also formats partial input. */
    static String formatMac(String hex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hex.length(); i += 2) {
            if (i > 0) sb.append(':');
            sb.append(hex, i, Math.min(i + 2, hex.length()));
        }
        return sb.toString();
    }

    /** Keeps the first {@code max} hex digits of the input, in upper case. Drops all other characters. */
    static String hexDigits(String raw, int max) {
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < raw.length() && hex.length() < max; i++) {
            char ch = Character.toUpperCase(raw.charAt(i));
            if ((ch >= '0' && ch <= '9') || (ch >= 'A' && ch <= 'F')) hex.append(ch);
        }
        return hex.toString();
    }

    /** Returns the IPv4 broadcast address for an address and prefix length from 0 to 32. */
    static byte[] subnetBroadcast(byte[] ipv4, int prefix) {
        if (ipv4 == null || ipv4.length != 4 || prefix < 0 || prefix > 32) {
            throw new IllegalArgumentException("need 4 bytes and a prefix from 0 to 32");
        }
        int addr = ((ipv4[0] & 0xFF) << 24) | ((ipv4[1] & 0xFF) << 16) | ((ipv4[2] & 0xFF) << 8) | (ipv4[3] & 0xFF);
        // Java masks shift counts to 5 bits, so a shift by 32 does nothing. Prefix 0 needs its own case.
        int mask = prefix == 0 ? 0 : (0xFFFFFFFF << (32 - prefix));
        int bc = addr | ~mask;
        return new byte[]{(byte) (bc >>> 24), (byte) (bc >>> 16), (byte) (bc >>> 8), (byte) bc};
    }

    static byte[] buildMagicPacket(String macStr) {
        String clean = normalizeMac(macStr);
        if (clean == null) return null;
        byte[] mac = new byte[6];
        for (int i = 0; i < 6; i++) {
            mac[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
        }
        byte[] packet = new byte[102];
        for (int i = 0; i < 6; i++) packet[i] = (byte) 0xFF;
        for (int i = 0; i < 16; i++) System.arraycopy(mac, 0, packet, 6 + i * 6, 6);
        return packet;
    }

    /** Finds the Wi-Fi or Ethernet network. Prefers the default network. */
    @SuppressWarnings("deprecation")
    static LocalNet localNet(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager)
                ctx.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return null;
        try {
            Network active = cm.getActiveNetwork();
            LocalNet fromActive = describe(cm, active);
            if (fromActive != null) return fromActive;
            for (Network n : cm.getAllNetworks()) {
                LocalNet ln = describe(cm, n);
                if (ln != null) return ln;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static LocalNet describe(ConnectivityManager cm, Network n) {
        if (n == null) return null;
        NetworkCapabilities caps = cm.getNetworkCapabilities(n);
        if (caps == null) return null;
        String type;
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) type = "Wi-Fi";
        else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) type = "Ethernet";
        else return null;

        String ip = null;
        InetAddress broadcast = null;
        LinkProperties lp = cm.getLinkProperties(n);
        if (lp != null) {
            for (LinkAddress la : lp.getLinkAddresses()) {
                InetAddress a = la.getAddress();
                if (!(a instanceof Inet4Address)) continue;
                ip = a.getHostAddress();
                try {
                    broadcast = InetAddress.getByAddress(subnetBroadcast(a.getAddress(), la.getPrefixLength()));
                } catch (Exception ignored) {}
                break;
            }
        }
        return new LocalNet(n, type, ip, broadcast);
    }

    /**
     * Sends the magic packet {@code rounds} times to the limited broadcast and the
     * subnet broadcast of the local network. Blocks, so call it off the main thread.
     * Returns the number of datagrams sent.
     */
    static int send(Context ctx, String mac, int rounds, long gapMs) {
        byte[] packet = buildMagicPacket(mac);
        if (packet == null) return 0;
        LocalNet net = localNet(ctx);

        List<InetAddress> targets = new ArrayList<>();
        try {
            targets.add(InetAddress.getByName("255.255.255.255"));
        } catch (Exception ignored) {}
        if (net != null && net.broadcast != null) targets.add(net.broadcast);

        int sent = 0;
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            // Mobile data can be the default route, so bind the socket to the LAN.
            if (net != null) {
                try { net.network.bindSocket(socket); } catch (Exception ignored) {}
            }
            for (int r = 0; r < rounds; r++) {
                for (InetAddress addr : targets) {
                    try {
                        socket.send(new DatagramPacket(packet, packet.length, addr, 9));
                        sent++;
                    } catch (Exception ignored) {}
                }
                if (r < rounds - 1) {
                    try { Thread.sleep(gapMs); } catch (InterruptedException e) { return sent; }
                }
            }
        } catch (Exception ignored) {}
        return sent;
    }
}
