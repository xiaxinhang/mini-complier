package com.minic.core;

import com.minic.ast.Ast;
import com.minic.diagnostic.Diagnostic;

import java.util.List;

public record CompilationResult(Ast.Program astRoot, List<Diagnostic> diagnostics) {
}
