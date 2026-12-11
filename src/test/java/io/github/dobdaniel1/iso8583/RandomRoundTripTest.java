package io.github.dobdaniel1.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HexFormat;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

/** Property-style tests: 200 seeded random messages must survive pack then unpack unchanged. */
class RandomRoundTripTest {

    private static final String N = "0123456789";
    private static final String AN = N + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz ";
    private static final String Z = N + "=D";
    private static final String[] MTIS = {"0100", "0110", "0200", "0210", "0420", "0430", "0800"};

    @RepeatedTest(200)
    @DisplayName("Check that randomly generated messages pack and unpack without losing anything")
    void packThenUnpackIsLossless(RepetitionInfo info) {
        Random random = new Random(info.getCurrentRepetition());
        IsoMessage msg = new IsoMessage(MTIS[random.nextInt(MTIS.length)]);
        for (FieldSpec fs : Spec.DEFAULT.values()) {
            if (random.nextBoolean()) {
                msg.set(fs.number(), randomValue(fs, random));
            }
        }
        assertEquals(msg, IsoMessage.unpack(msg.pack()));
    }

    private static String randomValue(FieldSpec fs, Random random) {
        int length = fs.isFixed() ? fs.maxLength() : random.nextInt(fs.maxLength() + 1);
        if (fs.isBinary()) {
            byte[] bytes = new byte[length];
            random.nextBytes(bytes);
            return HexFormat.of().formatHex(bytes);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(switch (fs.content()) {
                case "n" -> N.charAt(random.nextInt(N.length()));
                case "an" -> AN.charAt(random.nextInt(AN.length()));
                case "z" -> Z.charAt(random.nextInt(Z.length()));
                default -> (char) (0x20 + random.nextInt(0x5F));
            });
        }
        return sb.toString();
    }
}
