package com.minic;

import com.minic.core.CompilationResult;
import com.minic.core.MiniCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SemanticTest {
    @Test
    void semanticShouldCatchUndefinedVariable() {
        String src = "int main(){return x;}";
        CompilationResult result = new MiniCompiler().compile(src);
        assertTrue(result.diagnostics().stream().anyMatch(d -> d.code().equals("SEM006")));
    }

    @Test
    void semanticShouldCatchArgCountMismatch() {
        String src = "int foo(int a){return a;} int main(){return foo();}";
        CompilationResult result = new MiniCompiler().compile(src);
        assertTrue(result.diagnostics().stream().anyMatch(d -> d.code().equals("SEM010")));
    }
}
