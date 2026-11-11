package io.github.dobdaniel1.iso8583;

import java.util.Map;

/** Common field 39 response codes. Meanings vary by network; these are widely used. */
public final class ResponseCodes {

    private static final Map<String, String> CODES = Map.ofEntries(
        Map.entry("00", "Approved"),
        Map.entry("01", "Refer to card issuer"),
        Map.entry("03", "Invalid merchant"),
        Map.entry("05", "Do not honour"),
        Map.entry("12", "Invalid transaction"),
        Map.entry("13", "Invalid amount"),
        Map.entry("14", "Invalid card number"),
        Map.entry("30", "Format error"),
        Map.entry("41", "Lost card"),
        Map.entry("43", "Stolen card"),
        Map.entry("51", "Insufficient funds"),
        Map.entry("54", "Expired card"),
        Map.entry("55", "Incorrect PIN"),
        Map.entry("57", "Transaction not permitted to cardholder"),
        Map.entry("58", "Transaction not permitted to terminal"),
        Map.entry("61", "Exceeds withdrawal amount limit"),
        Map.entry("65", "Exceeds withdrawal frequency limit"),
        Map.entry("68", "Response received too late"),
        Map.entry("75", "PIN tries exceeded"),
        Map.entry("91", "Issuer or switch inoperative"),
        Map.entry("94", "Duplicate transmission"),
        Map.entry("96", "System malfunction"));

    private ResponseCodes() {}

    public static String describe(String code) {
        return CODES.getOrDefault(code, "Unknown");
    }

    public static boolean isApproved(String code) {
        return "00".equals(code);
    }
}
