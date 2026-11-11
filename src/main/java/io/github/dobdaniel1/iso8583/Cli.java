package io.github.dobdaniel1.iso8583;

import java.io.PrintStream;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

/** Command line: parse, build and mti. */
public final class Cli {

    private static final String USAGE = String.join(System.lineSeparator(),
        "usage: iso8583 parse <hex> [--no-mask]",
        "       iso8583 build --mti <mti> [-f NUM=VALUE ...]",
        "       iso8583 mti <mti>");

    private Cli() {}

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            if (args.length < 2) {
                throw new IllegalArgumentException(USAGE);
            }
            switch (args[0]) {
                case "parse" -> parse(args, out);
                case "build" -> out.println(HexFormat.of().withUpperCase().formatHex(build(args).pack()));
                case "mti" -> out.println(Mti.describe(args[1]));
                default -> throw new IllegalArgumentException(USAGE);
            }
            return 0;
        } catch (IllegalArgumentException | IsoException e) {
            err.println("error: " + e.getMessage());
            return 1;
        }
    }

    private static void parse(String[] args, PrintStream out) {
        boolean mask = !(args.length > 2 && args[2].equals("--no-mask"));
        IsoMessage message = IsoMessage.unpack(HexFormat.of().parseHex(args[1].replaceAll("\\s", "")));
        out.println(message.describe(mask));
        if (message.has(39)) {
            out.printf("%nResponse: %s %s%n", message.get(39), ResponseCodes.describe(message.get(39)));
        }
    }

    private static IsoMessage build(String[] args) {
        String mti = null;
        Map<Integer, String> fields = new TreeMap<>();
        for (int i = 1; i < args.length; i++) {
            String flag = args[i];
            if (i + 1 >= args.length) {
                throw new IllegalArgumentException("Missing value after " + flag);
            }
            String value = args[++i];
            if (flag.equals("--mti")) {
                mti = value;
            } else if (flag.equals("-f") || flag.equals("--field")) {
                int eq = value.indexOf('=');
                if (eq < 1 || !value.substring(0, eq).matches("\\d+")) {
                    throw new IllegalArgumentException("Use NUM=VALUE, got " + value);
                }
                fields.put(Integer.parseInt(value.substring(0, eq)), value.substring(eq + 1));
            } else {
                throw new IllegalArgumentException("Unknown option " + flag);
            }
        }
        if (mti == null) {
            throw new IllegalArgumentException("--mti is required");
        }
        IsoMessage message = new IsoMessage(mti);
        fields.forEach(message::set);
        return message;
    }
}
