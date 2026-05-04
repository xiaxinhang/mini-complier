package com.minic;

import com.minic.ast.Ast;
import com.minic.diagnostic.DiagnosticReporter;
import com.minic.lexer.LexerRunner;
import com.minic.parser.Parser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {
    @Test
    void parseShouldBuildFunction() {
        String src = "int main(){int a=1;return a;}";
        DiagnosticReporter reporter = new DiagnosticReporter();
        Parser parser = new Parser(new LexerRunner().lex(src, reporter), reporter);
        Ast.Program p = parser.parseProgram();
        assertEquals(1, p.functions().size());
        assertEquals("main", p.functions().get(0).name());
    }
}
