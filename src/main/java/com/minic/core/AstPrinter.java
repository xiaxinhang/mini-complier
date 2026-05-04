package com.minic.core;

import com.minic.ast.Ast;

import java.util.stream.Collectors;

public class AstPrinter {
    public String print(Ast.Program p) {
        StringBuilder sb = new StringBuilder();
        for (Ast.FunctionDecl f : p.functions()) {
            sb.append("Function ").append(f.returnType()).append(" ").append(f.name()).append("\n");
            sb.append("  Params: ").append(f.params().stream().map(x -> x.type() + " " + x.name()).collect(Collectors.joining(", "))).append("\n");
            sb.append("  Body statements: ").append(f.body().statements().size()).append("\n");
        }
        return sb.toString();
    }
}
