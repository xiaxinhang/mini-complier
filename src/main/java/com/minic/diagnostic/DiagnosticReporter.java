package com.minic.diagnostic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DiagnosticReporter {
    private final List<Diagnostic> diagnostics = new ArrayList<>();

    public void error(Phase phase, String code, String message, int line, int column, int length) {
        diagnostics.add(new Diagnostic(phase, code, message, line, column, length));
    }

    public List<Diagnostic> diagnostics() {
        return Collections.unmodifiableList(diagnostics);
    }

    public boolean hasErrors() {
        return !diagnostics.isEmpty();
    }
}
