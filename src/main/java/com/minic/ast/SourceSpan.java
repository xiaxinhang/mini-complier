package com.minic.ast;

public record SourceSpan(int line, int column, int length) {
    public static final SourceSpan UNKNOWN = new SourceSpan(1, 0, 0);
}
