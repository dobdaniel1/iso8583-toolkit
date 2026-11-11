package io.github.dobdaniel1.iso8583;

public final class Masking {

    private Masking() {}

    /** Keeps the first 6 and last 4 digits. */
    public static String maskPan(String pan) {
        if (pan.length() <= 10) {
            return "*".repeat(pan.length());
        }
        return pan.substring(0, 6) + "*".repeat(pan.length() - 10) + pan.substring(pan.length() - 4);
    }

    public static String mask(int field, String value) {
        return switch (field) {
            case 2 -> maskPan(value);
            case 35 -> {
                int sep = Math.max(value.indexOf('='), value.indexOf('D'));
                yield sep < 0 ? "*".repeat(value.length())
                    : maskPan(value.substring(0, sep)) + value.charAt(sep) + "*".repeat(value.length() - sep - 1);
            }
            case 52, 128 -> "*".repeat(value.length());
            default -> value;
        };
    }
}
