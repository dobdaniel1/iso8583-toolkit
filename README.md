# iso8583-toolkit

[![ci](https://github.com/dobdaniel1/iso8583-toolkit/actions/workflows/ci.yml/badge.svg)](https://github.com/dobdaniel1/iso8583-toolkit/actions/workflows/ci.yml)
![coverage](https://img.shields.io/badge/coverage-98%25-brightgreen)
![java](https://img.shields.io/badge/java-17%2B-orange)

Parse, build and inspect ISO 8583 card payment messages in Java. No runtime dependencies.

ISO 8583 is the message format behind most card transactions: a POS terminal or ATM sends a `0200` to the acquirer, the switch routes it, and a `0210` comes back with a response code. When a transaction fails, the answer is usually in one of these messages. This toolkit makes them readable and testable.

## Features

- Pack and unpack messages with primary and secondary bitmaps
- Fixed, LLVAR and LLLVAR fields; numeric, alphanumeric, track 2 and binary content
- Strict validation of length and character set on every field
- PAN, track 2, PIN block and MAC masking for safe logging
- MTI and response code lookups, request to response MTI mapping
- Command line tool for quick decoding
- Pluggable field spec for network-specific variants

## Build

```bash
mvn verify
```

Requires Java 17 or later.

## Library

```java
IsoMessage request = new IsoMessage("0200")
    .set(2, "4111111111111111")
    .set(3, "000000")
    .set(4, "000000010000")   // 100.00
    .set(11, "000123")
    .set(41, "TERM0001");

byte[] raw = request.pack();

IsoMessage reply = new IsoMessage(Mti.response(request.mti()));
request.fields().forEach(reply::set);
reply.set(39, "00");

System.out.println(IsoMessage.unpack(reply.pack()).describe());
```

## CLI

```console
$ java -jar target/iso8583-toolkit-0.1.0.jar parse 30323130702000000280000031363431...
MTI 0210
    2  Primary account number             411111******1111
    3  Processing code                    000000
    4  Amount, transaction                000000010000
   11  System trace audit number          000123
   39  Response code                      51
   41  Card acceptor terminal ID          TERM0001

Response: 51 Insufficient funds

$ java -jar target/iso8583-toolkit-0.1.0.jar build --mti 0800 -f 11=000001 -f 7=1111093000
$ java -jar target/iso8583-toolkit-0.1.0.jar mti 0420
ISO 8583:1987, Reversal or chargeback, Advice, Acquirer
```

Add `--no-mask` to `parse` to show card data in clear (test data only).

## Design

```mermaid
flowchart LR
    A[Field values] --> B[FieldSpec.normalize<br/>length and charset checks]
    B --> C[Bitmap.build]
    C --> D[Encode fields<br/>ASCII, LL/LLL prefix, raw binary]
    D --> E[bytes on the wire]
    E --> F[IsoMessage.unpack: MTI, bitmap, fields]
    F --> B
```

Wire format: ASCII MTI, binary bitmap (8 or 16 bytes), ASCII text fields with ASCII length prefixes, raw bytes for binary fields such as PIN block (52) and ICC data (55). Many networks use this layout; others use BCD or EBCDIC. The field spec is a plain map, so variants can be passed to `IsoMessage` without changing the codec.

## Supported fields

2, 3, 4, 7, 11, 12, 13, 14, 18, 22, 23, 25, 32, 35, 37, 38, 39, 41, 42, 43, 49, 52, 55, 90, 95, 128. See [Spec.java](src/main/java/io/github/dobdaniel1/iso8583/Spec.java).

## Testing approach

| Layer | What it checks |
|---|---|
| Unit and negative cases | Every field type, length rule and malformed message path (JUnit 5, parametrized) |
| Property style round trips | 200 seeded random messages must survive pack then unpack unchanged |
| Golden messages | [Known messages](src/test/resources/fixtures/) must build to exactly the stored bytes and parse back to the same fields |
| CLI | Every command and error path |
| Coverage gate | JaCoCo fails the build below 85% line coverage (currently 98%) |

CI runs on Java 17 and 21. All card numbers in this repo are public test numbers.

## License

MIT
