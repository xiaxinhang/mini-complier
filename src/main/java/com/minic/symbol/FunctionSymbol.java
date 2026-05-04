package com.minic.symbol;

import com.minic.ast.TypeName;

import java.util.List;

public record FunctionSymbol(String name, TypeName returnType, List<TypeName> paramTypes) {
}
