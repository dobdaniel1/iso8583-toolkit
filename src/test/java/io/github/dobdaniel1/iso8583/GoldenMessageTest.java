package io.github.dobdaniel1.iso8583;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Golden messages: building from the fields must give exactly these bytes, and parsing them must give the fields back. */
class GoldenMessageTest {

    private static final Path DIR = Path.of("src", "test", "resources", "fixtures");

    static List<Path> fixtures() throws IOException {
        try (Stream<Path> files = Files.list(DIR)) {
            return files.filter(p -> p.toString().endsWith(".properties")).sorted().toList();
        }
    }

    @Test
    @DisplayName("Check that at least four golden message fixtures are present")
    void fixturesPresent() throws IOException {
        assertTrue(fixtures().size() >= 4);
    }

    @ParameterizedTest
    @MethodSource("fixtures")
    @DisplayName("Check that each golden message (0200, 0210, 0420, 0800) packs to its recorded bytes and unpacks to its fields")
    void matchesGoldenBytes(Path path) throws IOException {
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            props.load(reader);
        }
        Map<Integer, String> expected = new TreeMap<>();
        props.stringPropertyNames().stream()
            .filter(k -> k.startsWith("field."))
            .forEach(k -> expected.put(Integer.parseInt(k.substring(6)), props.getProperty(k)));

        IsoMessage built = new IsoMessage(props.getProperty("mti"));
        expected.forEach(built::set);

        byte[] data = HexFormat.of().parseHex(props.getProperty("hex"));
        assertArrayEquals(data, built.pack());
        assertEquals(expected, IsoMessage.unpack(data).fields());
    }
}
