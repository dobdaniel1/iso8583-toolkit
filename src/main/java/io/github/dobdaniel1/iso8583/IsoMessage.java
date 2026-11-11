package io.github.dobdaniel1.iso8583;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** An ISO 8583 message: ASCII text fields, binary bitmap, raw bytes for binary fields. */
public final class IsoMessage {

    private final String mti;
    private final Map<Integer, FieldSpec> spec;
    private final TreeMap<Integer, String> fields = new TreeMap<>();

    public IsoMessage(String mti) {
        this(mti, Spec.DEFAULT);
    }

    public IsoMessage(String mti, Map<Integer, FieldSpec> spec) {
        this.mti = Mti.validate(mti);
        this.spec = spec;
    }

    public String mti() {
        return mti;
    }

    public IsoMessage set(int number, String value) {
        fields.put(number, specFor(number).normalize(value));
        return this;
    }

    public String get(int number) {
        return fields.get(number);
    }

    public boolean has(int number) {
        return fields.containsKey(number);
    }

    public Map<Integer, String> fields() {
        return Collections.unmodifiableMap(fields);
    }

    public byte[] pack() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(mti.getBytes(StandardCharsets.US_ASCII));
        out.writeBytes(Bitmap.build(fields.keySet()));
        fields.forEach((n, v) -> out.writeBytes(encode(spec.get(n), v)));
        return out.toByteArray();
    }

    public static IsoMessage unpack(byte[] data) {
        return unpack(data, Spec.DEFAULT);
    }

    public static IsoMessage unpack(byte[] data, Map<Integer, FieldSpec> spec) {
        if (data.length < 4) {
            throw new IsoException("Message shorter than an MTI");
        }
        IsoMessage message = new IsoMessage(new String(data, 0, 4, StandardCharsets.US_ASCII), spec);
        Bitmap.Result bitmap = Bitmap.parse(data, 4);
        int offset = bitmap.offset();
        for (int n : bitmap.fields()) {
            FieldSpec fs = message.specFor(n);
            int length = fs.maxLength();
            if (!fs.isFixed()) {
                int width = fs.lengthType().prefixWidth;
                String prefix = slice(data, offset, width, n);
                if (!prefix.matches("\\d+")) {
                    throw new IsoException("Field " + n + ": bad length prefix at offset " + offset);
                }
                length = Integer.parseInt(prefix);
                offset += width;
            }
            byte[] chunk = bytes(data, offset, length, n);
            message.set(n, fs.isBinary()
                ? HexFormat.of().withUpperCase().formatHex(chunk)
                : new String(chunk, StandardCharsets.US_ASCII));
            offset += length;
        }
        if (offset != data.length) {
            throw new IsoException((data.length - offset) + " unexpected trailing bytes");
        }
        return message;
    }

    public String describe() {
        return describe(true);
    }

    /** One line per field. Masks PAN, track 2, PIN block and MAC unless mask is false. */
    public String describe(boolean mask) {
        StringBuilder sb = new StringBuilder("MTI ").append(mti);
        fields.forEach((n, v) -> sb.append(String.format("%n  %3d  %-34s %s",
            n, spec.get(n).name(), mask ? Masking.mask(n, v) : v)));
        return sb.toString();
    }

    private FieldSpec specFor(int number) {
        if (number == 1) {
            throw new IsoException("Field 1 (secondary bitmap) is managed automatically");
        }
        FieldSpec fs = spec.get(number);
        if (fs == null) {
            throw new IsoException("Field " + number + " is not defined in the spec");
        }
        return fs;
    }

    private static byte[] encode(FieldSpec fs, String value) {
        byte[] data = fs.isBinary()
            ? HexFormat.of().parseHex(value)
            : value.getBytes(StandardCharsets.US_ASCII);
        if (fs.isFixed()) {
            return data;
        }
        String prefix = String.format("%0" + fs.lengthType().prefixWidth + "d", data.length);
        byte[] out = new byte[prefix.length() + data.length];
        System.arraycopy(prefix.getBytes(StandardCharsets.US_ASCII), 0, out, 0, prefix.length());
        System.arraycopy(data, 0, out, prefix.length(), data.length);
        return out;
    }

    private static byte[] bytes(byte[] data, int offset, int length, int field) {
        if (data.length < offset + length) {
            throw new IsoException("Field " + field + ": message truncated at offset " + offset);
        }
        byte[] chunk = new byte[length];
        System.arraycopy(data, offset, chunk, 0, length);
        return chunk;
    }

    private static String slice(byte[] data, int offset, int length, int field) {
        return new String(bytes(data, offset, length, field), StandardCharsets.US_ASCII);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof IsoMessage m && mti.equals(m.mti) && fields.equals(m.fields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mti, fields);
    }

    @Override
    public String toString() {
        return "IsoMessage(mti=" + mti + ", fields=" + fields.keySet() + ")";
    }
}
