package com.minic;

import com.minic.diagnostic.DiagnosticReporter;
import com.minic.lexer.LexerRunner;
import org.antlr.v4.runtime.Token;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LexerTest {
    @Test
    void lexShouldSkipCommentsAndReadTokens() {
        String src = "int main(){//x\nreturn 1;}";
        DiagnosticReporter reporter = new DiagnosticReporter();
        List<Token> tokens = new LexerRunner().lex(src, reporter);
        assertFalse(tokens.isEmpty());
        assertTrue(reporter.diagnostics().isEmpty());
    }

    @Test
    void lexShouldReportIllegalChar() {
        DiagnosticReporter reporter = new DiagnosticReporter();
        new LexerRunner().lex("int main(){ @ }", reporter);
        assertFalse(reporter.diagnostics().isEmpty());
    }
}
