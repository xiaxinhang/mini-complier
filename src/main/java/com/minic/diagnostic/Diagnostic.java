package com.minic.diagnostic;

public record Diagnostic(
    Phase phase,
    String code,
    String message,
    int line,
    int column,
    int length
) {
}
