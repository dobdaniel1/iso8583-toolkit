package io.github.dobdaniel1.iso8583;

import java.util.HexFormat;
import java.util.Locale;

/** Definition of one data element. maxLength is in characters, or bytes for binary fields. */
public record FieldSpec(int number, String name, String content, LengthType lengthType, int maxLength) {

    private static final String DIGITS = "0123456789";

    public boolean isFixed() {
        return lengthType == LengthType.FIXED;
    }

    public boolean isBinary() {
        return content.equals("b");
    }

    /** Validates a value and returns its canonical form (binary values as upper-case hex). */
    public String normalize(String value) {
        if (value == null) {
            throw new IsoException("Field " + number + ": value must not be null");
        }
        int length;
        if (isBinary()) {
            try {
                length = HexFormat.of().parseHex(value).length;
            } catch (IllegalArgumentException e) {
                throw new IsoException("Field " + number + ": binary value must be hex");
            }
            value = value.toUpperCase(Locale.ROOT);
        } else {
            for (char c : value.toCharArray()) {
                if (!allowed(c)) {
                    throw new IsoException("Field " + number + ": invalid character '" + c + "' for " + content);
                }
            }
            length = value.length();
        }
        if (isFixed() && length != maxLength) {
            throw new IsoException("Field " + number + ": expected length " + maxLength + ", got " + length);
        }
        if (length > maxLength) {
            throw new IsoException("Field " + number + ": max length " + maxLength + ", got " + length);
        }
        return value;
    }

    private boolean allowed(char c) {
        return switch (content) {
            case "n" -> DIGITS.indexOf(c) >= 0;
            case "an" -> c == ' ' || (c < 128 && Character.isLetterOrDigit(c));
            case "ans" -> c >= 0x20 && c < 0x7F;
            case "z" -> DIGITS.indexOf(c) >= 0 || c == '=' || c == 'D';
            default -> throw new IllegalStateException("Unknown content type " + content);
        };
    }
}
