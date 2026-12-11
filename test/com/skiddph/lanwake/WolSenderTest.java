package com.skiddph.lanwake;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * Unit tests for the pure functions in {@link WolSender}.
 *
 * The project has no Gradle and no third-party libraries, so this class is its
 * own small test runner. Run it with ./test.sh. Each public static method whose
 * name starts with "test" is one test case.
 */
public final class WolSenderTest {

    public static void main(String[] args) throws Exception {
        int passed = 0;
        int failed = 0;
        for (Method m : WolSenderTest.class.getDeclaredMethods()) {
            if (!m.getName().startsWith("test") || !Modifier.isStatic(m.getModifiers())) continue;
            try {
                m.invoke(null);
                passed++;
                System.out.println("PASS " + m.getName());
            } catch (java.lang.reflect.InvocationTargetException e) {
                failed++;
                System.out.println("FAIL " + m.getName() + ": " + e.getCause());
            }
        }
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0 || passed == 0) System.exit(1);
    }

    // normalizeMac

    public static void testNormalizeAcceptsColons() {
        eq("F8B156BCC163", WolSender.normalizeMac("f8:b1:56:bc:c1:63"));
    }

    public static void testNormalizeAcceptsDashes() {
        eq("F8B156BCC163", WolSender.normalizeMac("F8-B1-56-BC-C1-63"));
    }

    public static void testNormalizeAcceptsCiscoDots() {
        eq("F8B156BCC163", WolSender.normalizeMac("f8b1.56bc.c163"));
    }

    public static void testNormalizeAcceptsBareHexAndSpaces() {
        eq("F8B156BCC163", WolSender.normalizeMac("  F8 B1 56 BC C1 63 "));
    }

    public static void testNormalizeRejectsShortInput() {
        eq(null, WolSender.normalizeMac("F8:B1:56:BC:C1"));
    }

    public static void testNormalizeRejectsLongInput() {
        eq(null, WolSender.normalizeMac("F8:B1:56:BC:C1:63:00"));
    }

    public static void testNormalizeRejectsNonHex() {
        eq(null, WolSender.normalizeMac("G8:B1:56:BC:C1:63"));
    }

    public static void testNormalizeRejectsNullAndEmpty() {
        eq(null, WolSender.normalizeMac(null));
        eq(null, WolSender.normalizeMac(""));
    }

    // formatMac

    public static void testFormatFullMac() {
        eq("F8:B1:56:BC:C1:63", WolSender.formatMac("F8B156BCC163"));
    }

    public static void testFormatPartialInput() {
        eq("", WolSender.formatMac(""));
        eq("F", WolSender.formatMac("F"));
        eq("F8", WolSender.formatMac("F8"));
        eq("F8:B", WolSender.formatMac("F8B"));
    }

    // hexDigits

    public static void testHexDigitsDropsSeparatorsAndUpperCases() {
        eq("AABBCC", WolSender.hexDigits("aa:bb-cc", 12));
    }

    public static void testHexDigitsDropsNonHexLetters() {
        eq("ABCDEF", WolSender.hexDigits("xyz abc def ghi", 12));
    }

    public static void testHexDigitsStopsAtMax() {
        eq("F8B156BCC163", WolSender.hexDigits("F8:B1:56:BC:C1:63:99", 12));
    }

    // buildMagicPacket

    public static void testPacketHasSyncStreamAndSixteenCopies() {
        byte[] p = WolSender.buildMagicPacket("F8:B1:56:BC:C1:63");
        check(p != null, "packet is null");
        eq(102, p.length);
        for (int i = 0; i < 6; i++) eq((byte) 0xFF, p[i]);
        byte[] mac = {(byte) 0xF8, (byte) 0xB1, 0x56, (byte) 0xBC, (byte) 0xC1, 0x63};
        for (int copy = 0; copy < 16; copy++) {
            byte[] got = Arrays.copyOfRange(p, 6 + copy * 6, 12 + copy * 6);
            check(Arrays.equals(mac, got), "copy " + copy + " is " + Arrays.toString(got));
        }
    }

    public static void testPacketIsNullForInvalidMac() {
        eq(null, WolSender.buildMagicPacket("not a mac"));
    }

    // subnetBroadcast

    public static void testBroadcastSlash24() {
        ip("192.168.1.255", WolSender.subnetBroadcast(ip("192.168.1.42"), 24));
    }

    public static void testBroadcastSlash22() {
        ip("10.0.3.255", WolSender.subnetBroadcast(ip("10.0.1.17"), 22));
    }

    public static void testBroadcastSlash16() {
        ip("172.16.255.255", WolSender.subnetBroadcast(ip("172.16.4.9"), 16));
    }

    public static void testBroadcastSlash32IsTheAddress() {
        ip("192.168.1.42", WolSender.subnetBroadcast(ip("192.168.1.42"), 32));
    }

    public static void testBroadcastSlash0IsAllOnes() {
        ip("255.255.255.255", WolSender.subnetBroadcast(ip("192.168.1.42"), 0));
    }

    public static void testBroadcastRejectsBadInput() {
        throwsIae(new Runnable() { public void run() { WolSender.subnetBroadcast(ip("10.0.0.1"), 33); } });
        throwsIae(new Runnable() { public void run() { WolSender.subnetBroadcast(ip("10.0.0.1"), -1); } });
        throwsIae(new Runnable() { public void run() { WolSender.subnetBroadcast(new byte[16], 64); } });
        throwsIae(new Runnable() { public void run() { WolSender.subnetBroadcast(null, 24); } });
    }

    // helpers

    private static byte[] ip(String dotted) {
        String[] parts = dotted.split("\\.");
        byte[] b = new byte[4];
        for (int i = 0; i < 4; i++) b[i] = (byte) Integer.parseInt(parts[i]);
        return b;
    }

    private static void ip(String expected, byte[] actual) {
        check(Arrays.equals(ip(expected), actual), "expected " + expected + ", got " + Arrays.toString(actual));
    }

    private static void eq(Object expected, Object actual) {
        boolean same = expected == null ? actual == null : expected.equals(actual);
        check(same, "expected <" + expected + ">, got <" + actual + ">");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void throwsIae(Runnable r) {
        try {
            r.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("expected IllegalArgumentException");
    }
}
