package com.minic.ast;

import java.util.List;

public final class Ast {
    private Ast() {}

    public record Program(List<FunctionDecl> functions, SourceSpan span) implements Node {}
    public record FunctionDecl(TypeName returnType, String name, List<Param> params, BlockStmt body, SourceSpan span) implements Node {}
    public record Param(TypeName type, String name, SourceSpan span) implements Node {}

    public sealed interface Stmt extends Node permits BlockStmt, VarDeclStmt, IfStmt, WhileStmt, ReturnStmt, ExprStmt, EmptyStmt {}
    public sealed interface Expr extends Node permits AssignExpr, BinaryExpr, UnaryExpr, LiteralExpr, VarExpr, CallExpr {}

    public record BlockStmt(List<Stmt> statements, SourceSpan span) implements Stmt {}
    public record VarDeclStmt(TypeName type, String name, Expr init, SourceSpan span) implements Stmt {}
    public record IfStmt(Expr condition, Stmt thenBranch, Stmt elseBranch, SourceSpan span) implements Stmt {}
    public record WhileStmt(Expr condition, Stmt body, SourceSpan span) implements Stmt {}
    public record ReturnStmt(Expr value, SourceSpan span) implements Stmt {}
    public record ExprStmt(Expr expr, SourceSpan span) implements Stmt {}
    public record EmptyStmt(SourceSpan span) implements Stmt {}

    public record AssignExpr(Expr target, Expr value, SourceSpan span) implements Expr {}
    public record BinaryExpr(String op, Expr left, Expr right, SourceSpan span) implements Expr {}
    public record UnaryExpr(String op, Expr expr, SourceSpan span) implements Expr {}
    public record LiteralExpr(int value, SourceSpan span) implements Expr {}
    public record VarExpr(String name, SourceSpan span) implements Expr {}
    public record CallExpr(String callee, List<Expr> args, SourceSpan span) implements Expr {}
}
