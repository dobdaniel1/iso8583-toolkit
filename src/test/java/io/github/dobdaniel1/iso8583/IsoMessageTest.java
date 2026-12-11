package io.github.dobdaniel1.iso8583;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class IsoMessageTest {

    private static IsoMessage sale() {
        return new IsoMessage("0200")
            .set(2, "4111111111111111")
            .set(3, "000000")
            .set(4, "000000010000")
            .set(11, "000123")
            .set(41, "TERM0001")
            .set(55, "9f2608a1b2c3d4e5f60718");
    }

    @Test
    @DisplayName("Check that a sale message packs and unpacks to an equal message")
    void roundTrip() {
        IsoMessage msg = sale();
        IsoMessage parsed = IsoMessage.unpack(msg.pack());
        assertEquals(msg, parsed);
        assertEquals(msg.hashCode(), parsed.hashCode());
        assertEquals("9F2608A1B2C3D4E5F60718", parsed.get(55));
    }

    @Test
    @DisplayName("Check that the secondary bitmap is added only when a field above 64 is set")
    void secondaryBitmapOnlyWhenNeeded() {
        byte[] small = new IsoMessage("0800").set(11, "000001").pack();
        assertEquals(4 + 8 + 6, small.length);
        byte[] big = new IsoMessage("0420").set(128, "0011223344556677").pack();
        assertTrue((big[4] & 0x80) != 0);
        assertEquals("0011223344556677", IsoMessage.unpack(big).get(128));
    }

    @ParameterizedTest
    @CsvSource({"3,12345", "3,12345A", "2,44444444444444444444", "52,ZZZZZZZZZZZZZZZZ", "41,TÉRM0001", "39,0!"})
    @DisplayName("Check that values with the wrong length or characters for their field are rejected")
    void invalidValuesRejected(int field, String value) {
        assertThrows(IsoException.class, () -> new IsoMessage("0200").set(field, value));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 99})
    @DisplayName("Check that reserved or unknown fields are rejected")
    void reservedOrUnknownFieldsRejected(int field) {
        assertThrows(IsoException.class, () -> new IsoMessage("0200").set(field, "1"));
    }

    @Test
    @DisplayName("Check that a null field value is rejected")
    void nullRejected() {
        assertThrows(IsoException.class, () -> new IsoMessage("0200").set(3, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "3032",                              // too short
        "30323030000000",                    // truncated bitmap
        "303830308000000000000000",          // truncated secondary bitmap
        "30323030400000000000000031",        // bad LL prefix
        "3032303040000000000000003230343131",// truncated field 2
        "3032303000000000000000000000",      // trailing bytes
        "30323030000000000000000100000000",  // field 64 not in spec
    })
    @DisplayName("Check that truncated or malformed messages are rejected when unpacking")
    void malformedRejected(String hex) {
        byte[] data = HexFormat.of().parseHex(hex);
        assertThrows(IsoException.class, () -> IsoMessage.unpack(data));
    }

    @Test
    @DisplayName("Check that a message description masks the PAN, track 2 and PIN block")
    void describeMasksSensitiveData() {
        IsoMessage msg = sale().set(35, "4111111111111111=2512101").set(52, "0000000000000000");
        String text = msg.describe();
        assertTrue(text.contains("411111******1111"));
        assertTrue(text.contains("411111******1111=*******"));
        assertFalse(text.contains("4111111111111111"));
    }

    @Test
    @DisplayName("Check that a message reports its MTI, its fields and whether each field is present")
    void accessors() {
        IsoMessage msg = sale();
        assertEquals("0200", msg.mti());
        assertTrue(msg.has(2));
        assertFalse(msg.has(39));
        assertEquals(6, msg.fields().size());
        assertTrue(msg.toString().contains("0200"));
        assertNotEquals(msg, "0200");
        assertArrayEquals("0200".getBytes(StandardCharsets.US_ASCII), java.util.Arrays.copyOf(msg.pack(), 4));
    }
}
