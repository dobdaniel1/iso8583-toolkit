package io.github.dobdaniel1.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HelpersTest {

    @ParameterizedTest
    @CsvSource({"0100,0110", "0200,0210", "0420,0430", "0800,0810"})
    void responseMti(String request, String response) {
        assertEquals(response, Mti.response(request));
    }

    @Test
    void describeMti() {
        assertEquals("ISO 8583:1987, Financial, Request, Acquirer", Mti.describe("0200"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"020", "02A0", "0900", "0260", "0209", "3200"})
    void invalidMti(String mti) {
        assertThrows(IsoException.class, () -> Mti.validate(mti));
    }

    @Test
    void responseOfResponseRejected() {
        assertThrows(IsoException.class, () -> Mti.response("0210"));
        assertThrows(IsoException.class, () -> Mti.validate(null));
    }

    @Test
    void bitmapRoundTrip() {
        Set<Integer> fields = Set.of(2, 3, 64, 65, 128);
        Bitmap.Result result = Bitmap.parse(Bitmap.build(fields), 0);
        assertEquals(List.of(2, 3, 64, 65, 128), result.fields());
        assertEquals(16, result.offset());
        assertThrows(IsoException.class, () -> Bitmap.build(List.of(129)));
    }

    @Test
    void masking() {
        assertEquals("539983******7890", Masking.maskPan("5399831234567890"));
        assertEquals("****", Masking.maskPan("1234"));
        assertEquals("411111******1111D****", Masking.mask(35, "4111111111111111D2512"));
        assertEquals("*****", Masking.mask(35, "12345"));
        assertEquals("000000", Masking.mask(3, "000000"));
    }
}
