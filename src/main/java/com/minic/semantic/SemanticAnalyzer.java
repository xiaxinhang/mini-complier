package com.minic.semantic;

import com.minic.ast.Ast;
import com.minic.ast.SourceSpan;
import com.minic.ast.TypeName;
import com.minic.diagnostic.DiagnosticReporter;
import com.minic.diagnostic.Phase;
import com.minic.symbol.FunctionSymbol;
import com.minic.symbol.Scope;
import com.minic.symbol.VariableSymbol;

import java.util.ArrayList;
import java.util.List;

public class SemanticAnalyzer {
    private final DiagnosticReporter reporter;
    private Scope currentScope;
    private TypeName currentFunctionType;

    public SemanticAnalyzer(DiagnosticReporter reporter) {
        this.reporter = reporter;
    }

    public void analyze(Ast.Program program) {
        currentScope = new Scope(null);
        for (Ast.FunctionDecl fn : program.functions()) {
            List<TypeName> params = fn.params().stream().map(Ast.Param::type).toList();
            if (!currentScope.define(fn.name(), new FunctionSymbol(fn.name(), fn.returnType(), params))) {
                error(fn.span(), "SEM001", "Duplicate function: " + fn.name());
            }
        }
        for (Ast.FunctionDecl fn : program.functions()) {
            visitFunction(fn);
        }
    }

    private void visitFunction(Ast.FunctionDecl fn) {
        Scope saved = currentScope;
        currentScope = new Scope(currentScope);
        currentFunctionType = fn.returnType();
        for (Ast.Param p : fn.params()) {
            if (!currentScope.define(p.name(), new VariableSymbol(p.name(), p.type()))) {
                error(p.span(), "SEM002", "Duplicate parameter: " + p.name());
            }
        }
        visitBlock(fn.body(), false);
        currentScope = saved;
    }

    private void visitBlock(Ast.BlockStmt block, boolean createScope) {
        Scope saved = currentScope;
        if (createScope) currentScope = new Scope(currentScope);
        for (Ast.Stmt s : block.statements()) visitStmt(s);
        if (createScope) currentScope = saved;
    }

    private void visitStmt(Ast.Stmt stmt) {
        if (stmt instanceof Ast.BlockStmt b) {
            visitBlock(b, true);
        } else if (stmt instanceof Ast.VarDeclStmt v) {
            if (!currentScope.define(v.name(), new VariableSymbol(v.name(), v.type()))) {
                error(v.span(), "SEM003", "Duplicate variable: " + v.name());
            }
            if (v.init() != null) inferExpr(v.init());
        } else if (stmt instanceof Ast.IfStmt i) {
            inferExpr(i.condition());
            if (i.thenBranch() != null) visitStmt(i.thenBranch());
            if (i.elseBranch() != null) visitStmt(i.elseBranch());
        } else if (stmt instanceof Ast.WhileStmt w) {
            inferExpr(w.condition());
            if (w.body() != null) visitStmt(w.body());
        } else if (stmt instanceof Ast.ReturnStmt r) {
            TypeName t = r.value() == null ? TypeName.VOID : inferExpr(r.value());
            if (currentFunctionType == TypeName.VOID && r.value() != null) {
                error(r.span(), "SEM004", "Void function should not return a value");
            }
            if (currentFunctionType == TypeName.INT && t == TypeName.VOID) {
                error(r.span(), "SEM005", "int function must return int value");
            }
        } else if (stmt instanceof Ast.ExprStmt e) {
            if (e.expr() != null) inferExpr(e.expr());
        }
    }

    private TypeName inferExpr(Ast.Expr expr) {
        if (expr instanceof Ast.LiteralExpr) return TypeName.INT;
        if (expr instanceof Ast.VarExpr v) {
            Object sym = currentScope.resolve(v.name());
            if (!(sym instanceof VariableSymbol vs)) {
                error(v.span(), "SEM006", "Undefined variable: " + v.name());
                return TypeName.INT;
            }
            return vs.type();
        }
        if (expr instanceof Ast.UnaryExpr u) {
            inferExpr(u.expr());
            return TypeName.INT;
        }
        if (expr instanceof Ast.BinaryExpr b) {
            inferExpr(b.left());
            inferExpr(b.right());
            return TypeName.INT;
        }
        if (expr instanceof Ast.AssignExpr a) {
            if (!(a.target() instanceof Ast.VarExpr)) {
                error(a.span(), "SEM007", "Assignment target must be variable");
            }
            TypeName left = inferExpr(a.target());
            TypeName right = inferExpr(a.value());
            if (left == TypeName.VOID || right == TypeName.VOID) {
                error(a.span(), "SEM008", "Cannot assign void expression");
            }
            return left;
        }
        if (expr instanceof Ast.CallExpr c) {
            Object sym = currentScope.resolve(c.callee());
            if (!(sym instanceof FunctionSymbol fs)) {
                error(c.span(), "SEM009", "Undefined function: " + c.callee());
                for (Ast.Expr arg : c.args()) inferExpr(arg);
                return TypeName.INT;
            }
            if (fs.paramTypes().size() != c.args().size()) {
                error(c.span(), "SEM010", "Function args count mismatch for: " + c.callee());
            }
            for (Ast.Expr arg : c.args()) inferExpr(arg);
            return fs.returnType();
        }
        return TypeName.INT;
    }

    private void error(SourceSpan span, String code, String message) {
        reporter.error(Phase.SEMANTIC, code, message, span.line(), span.column(), span.length());
    }
}
