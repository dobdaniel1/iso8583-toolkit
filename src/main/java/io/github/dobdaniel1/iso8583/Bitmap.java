package io.github.dobdaniel1.iso8583;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Binary primary and secondary bitmaps. Bit 1 is the most significant bit of the first byte. */
public final class Bitmap {

    private Bitmap() {}

    public static byte[] build(Collection<Integer> fields) {
        boolean secondary = false;
        for (int n : fields) {
            if (n < 2 || n > 128) {
                throw new IsoException("Field numbers must be between 2 and 128");
            }
            secondary |= n > 64;
        }
        byte[] bitmap = new byte[secondary ? 16 : 8];
        if (secondary) {
            set(bitmap, 1);
        }
        fields.forEach(n -> set(bitmap, n));
        return bitmap;
    }

    /** Returns the field numbers present (excluding bit 1) and the offset after the bitmap(s). */
    public static Result parse(byte[] data, int offset) {
        if (data.length < offset + 8) {
            throw new IsoException("Message truncated in primary bitmap");
        }
        int size = isSet(data, offset, 1) ? 16 : 8;
        if (data.length < offset + size) {
            throw new IsoException("Message truncated in secondary bitmap");
        }
        List<Integer> fields = new ArrayList<>();
        for (int n = 2; n <= size * 8; n++) {
            if (isSet(data, offset, n)) {
                fields.add(n);
            }
        }
        return new Result(fields, offset + size);
    }

    private static void set(byte[] bitmap, int n) {
        bitmap[(n - 1) / 8] |= (byte) (0x80 >>> ((n - 1) % 8));
    }

    private static boolean isSet(byte[] data, int offset, int n) {
        return (data[offset + (n - 1) / 8] & (0x80 >>> ((n - 1) % 8))) != 0;
    }

    public record Result(List<Integer> fields, int offset) {}
}
