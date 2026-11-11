package io.github.dobdaniel1.iso8583;

import static io.github.dobdaniel1.iso8583.LengthType.FIXED;
import static io.github.dobdaniel1.iso8583.LengthType.LLLVAR;
import static io.github.dobdaniel1.iso8583.LengthType.LLVAR;

import java.util.Map;
import java.util.TreeMap;

/** Common subset of ISO 8583:1987 fields. */
public final class Spec {

    public static final Map<Integer, FieldSpec> DEFAULT;

    static {
        Map<Integer, FieldSpec> m = new TreeMap<>();
        add(m, 2, "Primary account number", "n", LLVAR, 19);
        add(m, 3, "Processing code", "n", FIXED, 6);
        add(m, 4, "Amount, transaction", "n", FIXED, 12);
        add(m, 7, "Transmission date and time", "n", FIXED, 10);
        add(m, 11, "System trace audit number", "n", FIXED, 6);
        add(m, 12, "Time, local transaction", "n", FIXED, 6);
        add(m, 13, "Date, local transaction", "n", FIXED, 4);
        add(m, 14, "Date, expiration", "n", FIXED, 4);
        add(m, 18, "Merchant category code", "n", FIXED, 4);
        add(m, 22, "POS entry mode", "n", FIXED, 3);
        add(m, 23, "Card sequence number", "n", FIXED, 3);
        add(m, 25, "POS condition code", "n", FIXED, 2);
        add(m, 32, "Acquiring institution ID", "n", LLVAR, 11);
        add(m, 35, "Track 2 data", "z", LLVAR, 37);
        add(m, 37, "Retrieval reference number", "an", FIXED, 12);
        add(m, 38, "Authorization ID response", "an", FIXED, 6);
        add(m, 39, "Response code", "an", FIXED, 2);
        add(m, 41, "Card acceptor terminal ID", "ans", FIXED, 8);
        add(m, 42, "Card acceptor ID", "ans", FIXED, 15);
        add(m, 43, "Card acceptor name and location", "ans", FIXED, 40);
        add(m, 49, "Currency code, transaction", "n", FIXED, 3);
        add(m, 52, "PIN data", "b", FIXED, 8);
        add(m, 55, "ICC data", "b", LLLVAR, 255);
        add(m, 90, "Original data elements", "n", FIXED, 42);
        add(m, 95, "Replacement amounts", "an", FIXED, 42);
        add(m, 128, "Message authentication code", "b", FIXED, 8);
        DEFAULT = Map.copyOf(m);
    }

    private Spec() {}

    private static void add(Map<Integer, FieldSpec> m, int n, String name, String content, LengthType lt, int max) {
        m.put(n, new FieldSpec(n, name, content, lt, max));
    }
}
