package com.minic.parser;

import com.minic.antlr.MiniCLexer;
import com.minic.ast.Ast;
import com.minic.ast.SourceSpan;
import com.minic.ast.TypeName;
import com.minic.diagnostic.DiagnosticReporter;
import com.minic.diagnostic.Phase;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private final DiagnosticReporter reporter;
    private int current = 0;

    public Parser(List<Token> tokens, DiagnosticReporter reporter) {
        this.tokens = tokens;
        this.reporter = reporter;
    }

    public Ast.Program parseProgram() {
        List<Ast.FunctionDecl> funcs = new ArrayList<>();
        while (!isAtEnd()) {
            Ast.FunctionDecl f = parseFunction();
            if (f != null) {
                funcs.add(f);
            } else {
                synchronize();
            }
        }
        return new Ast.Program(funcs, SourceSpan.UNKNOWN);
    }

    private Ast.FunctionDecl parseFunction() {
        TypeName ret = parseType();
        if (ret == null) return null;
        Token name = consume(MiniCLexer.IDENTIFIER, "Expected function name");
        consume(MiniCLexer.LPAREN, "Expected '(' after function name");
        List<Ast.Param> params = new ArrayList<>();
        if (!check(MiniCLexer.RPAREN)) {
            do {
                TypeName pt = parseType();
                Token pn = consume(MiniCLexer.IDENTIFIER, "Expected parameter name");
                if (pt != null && pn != null) params.add(new Ast.Param(pt, pn.getText(), span(pn)));
            } while (match(MiniCLexer.COMMA));
        }
        consume(MiniCLexer.RPAREN, "Expected ')' after parameters");
        Ast.BlockStmt body = parseBlock();
        if (ret == null || name == null || body == null) return null;
        return new Ast.FunctionDecl(ret, name.getText(), params, body, span(name));
    }

    private Ast.BlockStmt parseBlock() {
        Token open = consume(MiniCLexer.LBRACE, "Expected '{'");
        if (open == null) return null;
        List<Ast.Stmt> stmts = new ArrayList<>();
        while (!check(MiniCLexer.RBRACE) && !isAtEnd()) {
            Ast.Stmt s = parseStatement();
            if (s != null) stmts.add(s); else synchronize();
        }
        consume(MiniCLexer.RBRACE, "Expected '}'");
        return new Ast.BlockStmt(stmts, span(open));
    }

    private Ast.Stmt parseStatement() {
        if (match(MiniCLexer.LBRACE)) { current--; return parseBlock(); }
        if (match(MiniCLexer.IF)) return parseIf();
        if (match(MiniCLexer.WHILE)) return parseWhile();
        if (match(MiniCLexer.RETURN)) return parseReturn(previous());
        if (check(MiniCLexer.INT)) return parseVarDecl();
        if (match(MiniCLexer.SEMI)) return new Ast.EmptyStmt(span(previous()));
        Ast.Expr expr = parseExpression();
        Token semi = consume(MiniCLexer.SEMI, "Expected ';' after expression");
        return new Ast.ExprStmt(expr, semi != null ? span(semi) : (expr != null ? expr.span() : SourceSpan.UNKNOWN));
    }

    private Ast.Stmt parseVarDecl() {
        TypeName type = parseType();
        Token name = consume(MiniCLexer.IDENTIFIER, "Expected variable name");
        Ast.Expr init = null;
        if (match(MiniCLexer.ASSIGN)) init = parseExpression();
        Token semi = consume(MiniCLexer.SEMI, "Expected ';' after declaration");
        if (type == null || name == null) return null;
        return new Ast.VarDeclStmt(type, name.getText(), init, semi != null ? span(semi) : span(name));
    }

    private Ast.IfStmt parseIf() {
        Token start = previous();
        consume(MiniCLexer.LPAREN, "Expected '(' after if");
        Ast.Expr cond = parseExpression();
        consume(MiniCLexer.RPAREN, "Expected ')' after if condition");
        Ast.Stmt thenBranch = parseStatement();
        Ast.Stmt elseBranch = null;
        if (match(MiniCLexer.ELSE)) elseBranch = parseStatement();
        return new Ast.IfStmt(cond, thenBranch, elseBranch, span(start));
    }

    private Ast.WhileStmt parseWhile() {
        Token start = previous();
        consume(MiniCLexer.LPAREN, "Expected '(' after while");
        Ast.Expr cond = parseExpression();
        consume(MiniCLexer.RPAREN, "Expected ')' after while condition");
        Ast.Stmt body = parseStatement();
        return new Ast.WhileStmt(cond, body, span(start));
    }

    private Ast.ReturnStmt parseReturn(Token start) {
        Ast.Expr value = null;
        if (!check(MiniCLexer.SEMI)) value = parseExpression();
        consume(MiniCLexer.SEMI, "Expected ';' after return");
        return new Ast.ReturnStmt(value, span(start));
    }

    private Ast.Expr parseExpression() { return parseAssign(); }
    private Ast.Expr parseAssign() {
        Ast.Expr left = parseOr();
        if (match(MiniCLexer.ASSIGN)) {
            Token op = previous();
            Ast.Expr right = parseAssign();
            return new Ast.AssignExpr(left, right, span(op));
        }
        return left;
    }
    private Ast.Expr parseOr() { return parseLeftAssoc(this::parseAnd, MiniCLexer.OR); }
    private Ast.Expr parseAnd() { return parseLeftAssoc(this::parseEquality, MiniCLexer.AND); }
    private Ast.Expr parseEquality() { return parseLeftAssoc(this::parseRel, MiniCLexer.EQ, MiniCLexer.NEQ); }
    private Ast.Expr parseRel() { return parseLeftAssoc(this::parseAdd, MiniCLexer.LT, MiniCLexer.LE, MiniCLexer.GT, MiniCLexer.GE); }
    private Ast.Expr parseAdd() { return parseLeftAssoc(this::parseMul, MiniCLexer.PLUS, MiniCLexer.MINUS); }
    private Ast.Expr parseMul() { return parseLeftAssoc(this::parseUnary, MiniCLexer.STAR, MiniCLexer.SLASH, MiniCLexer.PERCENT); }

    private interface ExprSupplier { Ast.Expr get(); }
    private Ast.Expr parseLeftAssoc(ExprSupplier supplier, int... ops) {
        Ast.Expr expr = supplier.get();
        while (match(ops)) {
            Token op = previous();
            Ast.Expr right = supplier.get();
            expr = new Ast.BinaryExpr(op.getText(), expr, right, span(op));
        }
        return expr;
    }

    private Ast.Expr parseUnary() {
        if (match(MiniCLexer.NOT, MiniCLexer.MINUS, MiniCLexer.PLUS)) {
            Token op = previous();
            return new Ast.UnaryExpr(op.getText(), parseUnary(), span(op));
        }
        return parsePrimary();
    }

    private Ast.Expr parsePrimary() {
        if (match(MiniCLexer.INTEGER_LITERAL)) {
            Token t = previous();
            return new Ast.LiteralExpr(Integer.parseInt(t.getText()), span(t));
        }
        if (match(MiniCLexer.IDENTIFIER)) {
            Token id = previous();
            if (match(MiniCLexer.LPAREN)) {
                List<Ast.Expr> args = new ArrayList<>();
                if (!check(MiniCLexer.RPAREN)) {
                    do { args.add(parseExpression()); } while (match(MiniCLexer.COMMA));
                }
                consume(MiniCLexer.RPAREN, "Expected ')' after call args");
                return new Ast.CallExpr(id.getText(), args, span(id));
            }
            return new Ast.VarExpr(id.getText(), span(id));
        }
        if (match(MiniCLexer.LPAREN)) {
            Ast.Expr expr = parseExpression();
            consume(MiniCLexer.RPAREN, "Expected ')' after expression");
            return expr;
        }
        error(peek(), "PARSE_PRIMARY", "Expected expression");
        advance();
        return new Ast.LiteralExpr(0, SourceSpan.UNKNOWN);
    }

    private TypeName parseType() {
        if (match(MiniCLexer.INT)) return TypeName.INT;
        if (match(MiniCLexer.VOID)) return TypeName.VOID;
        error(peek(), "PARSE_TYPE", "Expected type 'int' or 'void'");
        return null;
    }

    private void synchronize() {
        while (!isAtEnd()) {
            if (previous().getType() == MiniCLexer.SEMI || previous().getType() == MiniCLexer.RBRACE) return;
            switch (peek().getType()) {
                case MiniCLexer.INT, MiniCLexer.VOID, MiniCLexer.IF, MiniCLexer.WHILE, MiniCLexer.RETURN -> { return; }
                default -> advance();
            }
        }
    }

    private boolean match(int... types) {
        for (int t : types) {
            if (check(t)) { advance(); return true; }
        }
        return false;
    }
    private Token consume(int type, String message) {
        if (check(type)) return advance();
        error(peek(), "PARSE_EXPECT", message);
        return null;
    }
    private boolean check(int type) { return !isAtEnd() && peek().getType() == type; }
    private Token advance() { if (!isAtEnd()) current++; return previous(); }
    private boolean isAtEnd() { return peek().getType() == Token.EOF; }
    private Token peek() { return tokens.get(current); }
    private Token previous() { return tokens.get(Math.max(0, current - 1)); }
    private void error(Token token, String code, String message) {
        reporter.error(Phase.PARSER, code, message, token.getLine(), token.getCharPositionInLine(), Math.max(1, token.getText() == null ? 1 : token.getText().length()));
    }
    private SourceSpan span(Token token) {
        return new SourceSpan(token.getLine(), token.getCharPositionInLine(), Math.max(1, token.getText() == null ? 1 : token.getText().length()));
    }
}
