package com.impactslash.compat;

/** Compares mod version strings like {@code 1.2.2}, {@code 1.1.7.10} or {@code 2.4.0+1.21.1}. */
public final class Versions {
    private Versions() {
    }

    /** Whether {@code version} is at least {@code minimum}, comparing the numeric release parts only. */
    public static boolean atLeast(String version, String minimum) {
        int[] have = parse(version);
        int[] want = parse(minimum);
        for (int i = 0; i < Math.max(have.length, want.length); i++) {
            int a = i < have.length ? have[i] : 0;
            int b = i < want.length ? want[i] : 0;
            if (a != b) {
                return a > b;
            }
        }
        return true;
    }

    /** The leading dotted numbers, stopping at build metadata or a pre-release tag: "1.2.2+1.21.1" is 1.2.2. */
    static int[] parse(String version) {
        String release = version.split("[+\\-]", 2)[0];
        String[] parts = release.split("\\.");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String digits = parts[i].replaceAll("\\D.*", "");
            numbers[i] = digits.isEmpty() ? 0 : Integer.parseInt(digits);
        }
        return numbers;
    }
}
