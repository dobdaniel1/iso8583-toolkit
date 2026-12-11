package io.github.dobdaniel1.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CliTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        out.reset();
        err.reset();
        return Cli.run(args, new PrintStream(out, true, StandardCharsets.UTF_8),
            new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private String out() {
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Check that a message built on the command line parses back with the PAN masked and the response code explained")
    void buildThenParse() {
        assertEquals(0, run("build", "--mti", "0210", "-f", "2=4111111111111111", "--field", "39=51"));
        String hex = out().strip();
        assertEquals(0, run("parse", hex));
        assertTrue(out().contains("411111******1111"));
        assertTrue(out().contains("Response: 51 Insufficient funds"));
        assertFalse(out().contains("4111111111111111"));
    }

    @Test
    @DisplayName("Check that parse with the no-mask option shows the full PAN")
    void parseWithoutMasking() {
        run("build", "--mti", "0200", "-f", "2=4111111111111111");
        String hex = out().strip();
        assertEquals(0, run("parse", hex, "--no-mask"));
        assertTrue(out().contains("4111111111111111"));
    }

    @Test
    @DisplayName("Check that the mti command explains an MTI (0420 is a reversal advice)")
    void mti() {
        assertEquals(0, run("mti", "0420"));
        assertTrue(out().contains("Reversal or chargeback, Advice"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "build|-f|2=4111", "build|--mti|0200|-f|bad", "build|--mti|0200|-x|1", "build|--mti",
        "parse|zz", "parse|3032", "mti|9999", "nope|x", "parse"
    })
    @DisplayName("Check that bad commands, fields and messages exit with code 1")
    void errorsReturnOne(String argLine) {
        assertEquals(1, run(argLine.split("\\|")));
        assertTrue(err.toString(StandardCharsets.UTF_8).startsWith("error:"));
    }

    @Test
    @DisplayName("Check that response codes are described and only 00 counts as approved")
    void responseCodes() {
        assertEquals("Approved", ResponseCodes.describe("00"));
        assertEquals("Unknown", ResponseCodes.describe("ZZ"));
        assertTrue(ResponseCodes.isApproved("00"));
        assertFalse(ResponseCodes.isApproved("05"));
    }
}
