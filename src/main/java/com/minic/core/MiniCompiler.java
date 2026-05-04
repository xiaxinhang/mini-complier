package com.minic.core;

import com.minic.ast.Ast;
import com.minic.diagnostic.DiagnosticReporter;
import com.minic.lexer.LexerRunner;
import com.minic.parser.Parser;
import com.minic.semantic.SemanticAnalyzer;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class MiniCompiler {
    public CompilationResult compile(String source) {
        DiagnosticReporter reporter = new DiagnosticReporter();
        LexerRunner lexer = new LexerRunner();
        List<Token> tokens = lexer.lex(source, reporter);
        Parser parser = new Parser(tokens, reporter);
        Ast.Program program = parser.parseProgram();
        SemanticAnalyzer semantic = new SemanticAnalyzer(reporter);
        semantic.analyze(program);
        return new CompilationResult(program, reporter.diagnostics());
    }
}
