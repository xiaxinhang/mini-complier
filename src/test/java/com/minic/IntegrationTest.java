package com.minic;

import com.minic.core.CompilationResult;
import com.minic.core.MiniCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {
    @Test
    void e2eSuccess() {
        String src = "int add(int a,int b){return a+b;} int main(){int x=add(1,2);if(x>0){return x;}else{return 0;}}";
        CompilationResult result = new MiniCompiler().compile(src);
        assertTrue(result.diagnostics().isEmpty());
    }
}
