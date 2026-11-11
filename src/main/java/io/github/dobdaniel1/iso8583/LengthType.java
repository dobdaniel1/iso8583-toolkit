package io.github.dobdaniel1.iso8583;

public enum LengthType {
    FIXED(0),
    LLVAR(2),
    LLLVAR(3);

    final int prefixWidth;

    LengthType(int prefixWidth) {
        this.prefixWidth = prefixWidth;
    }
}
