package com.minic.symbol;

import java.util.HashMap;
import java.util.Map;

public class Scope {
    private final Scope parent;
    private final Map<String, Object> symbols = new HashMap<>();

    public Scope(Scope parent) { this.parent = parent; }

    public boolean define(String name, Object symbol) {
        if (symbols.containsKey(name)) return false;
        symbols.put(name, symbol);
        return true;
    }

    public Object resolve(String name) {
        if (symbols.containsKey(name)) return symbols.get(name);
        return parent == null ? null : parent.resolve(name);
    }

    public Scope parent() { return parent; }
}
