package com.minic.lexer;

import com.minic.antlr.MiniCLexer;
import com.minic.diagnostic.DiagnosticReporter;
import com.minic.diagnostic.Phase;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public class LexerRunner {
    public List<Token> lex(String source, DiagnosticReporter reporter) {
        MiniCLexer lexer = new MiniCLexer(CharStreams.fromString(source));
        CommonTokenStream stream = new CommonTokenStream(lexer);
        stream.fill();
        List<Token> out = new ArrayList<>();
        for (Token t : stream.getTokens()) {
            if (t.getType() == Token.EOF) {
                out.add(t);
                continue;
            }
            String tokenName = lexer.getVocabulary().getSymbolicName(t.getType());
            if ("ERROR_CHAR".equals(tokenName)) {
                reporter.error(Phase.LEXER, "LEX001", "Illegal character: " + t.getText(), t.getLine(), t.getCharPositionInLine(), t.getText().length());
                continue;
            }
            if ("UNCLOSED_BLOCK_COMMENT".equals(tokenName)) {
                reporter.error(Phase.LEXER, "LEX002", "Unclosed block comment", t.getLine(), t.getCharPositionInLine(), t.getText().length());
                continue;
            }
            out.add(t);
        }
        return out;
    }
}
