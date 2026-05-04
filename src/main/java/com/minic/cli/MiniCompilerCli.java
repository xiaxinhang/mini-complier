package com.minic.cli;

import com.minic.core.AstPrinter;
import com.minic.core.CompilationResult;
import com.minic.core.MiniCompiler;
import com.minic.diagnostic.Diagnostic;

import java.nio.file.Files;
import java.nio.file.Path;

public class MiniCompilerCli {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java -jar mini-compiler.jar <source.c> [--ast]");
            return;
        }
        String source = Files.readString(Path.of(args[0]));
        CompilationResult result = new MiniCompiler().compile(source);
        boolean showAst = args.length > 1 && "--ast".equals(args[1]);
        if (showAst) {
            System.out.println(new AstPrinter().print(result.astRoot()));
        }
        if (result.diagnostics().isEmpty()) {
            System.out.println("Compile success: no errors");
        } else {
            for (Diagnostic d : result.diagnostics()) {
                System.out.printf("[%s][%s] %d:%d %s%n", d.phase(), d.code(), d.line(), d.column(), d.message());
            }
        }
    }
}
