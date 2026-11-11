package io.github.dobdaniel1.iso8583;

public final class Mti {

    private static final String[] VERSIONS = {"ISO 8583:1987", "ISO 8583:1993", "ISO 8583:2003"};
    private static final String[] CLASSES = {
        null, "Authorization", "Financial", "File action", "Reversal or chargeback",
        "Reconciliation", "Administrative", "Fee collection", "Network management"
    };
    private static final String[] FUNCTIONS = {
        "Request", "Request response", "Advice", "Advice response", "Notification", "Notification acknowledgement"
    };
    private static final String[] ORIGINS = {
        "Acquirer", "Acquirer repeat", "Issuer", "Issuer repeat", "Other", "Other repeat"
    };

    private Mti() {}

    public static String validate(String mti) {
        if (mti == null || !mti.matches("\\d{4}")) {
            throw new IsoException("MTI must be 4 digits, got " + mti);
        }
        lookup(VERSIONS, mti, 0);
        lookup(CLASSES, mti, 1);
        lookup(FUNCTIONS, mti, 2);
        lookup(ORIGINS, mti, 3);
        return mti;
    }

    public static String describe(String mti) {
        validate(mti);
        return String.join(", ",
            lookup(VERSIONS, mti, 0), lookup(CLASSES, mti, 1), lookup(FUNCTIONS, mti, 2), lookup(ORIGINS, mti, 3));
    }

    /** 0200 to 0210, 0420 to 0430. */
    public static String response(String mti) {
        validate(mti);
        int function = mti.charAt(2) - '0';
        if (function % 2 == 1) {
            throw new IsoException(mti + " is already a response");
        }
        return mti.substring(0, 2) + (function + 1) + mti.charAt(3);
    }

    private static String lookup(String[] table, String mti, int pos) {
        int i = mti.charAt(pos) - '0';
        if (i >= table.length || table[i] == null) {
            throw new IsoException("Unknown MTI digit at position " + (pos + 1) + ": " + mti);
        }
        return table[i];
    }
}
