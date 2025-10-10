package org.example;

import java.io.IOException;
import org.example.token.EOFToken;
import org.example.token.IdentToken;
import org.example.token.KeywordToken;
import org.example.token.NumberToken;
import org.example.token.SpecialSymbolToken;
import org.example.token.Token;

public class Parser {

  private final Scanner scanner;
  private final Emit emit;
  private final Table symbolTable;
  private final Diagnostics diag;
  private Token token;

  public Parser(Scanner scanner, Emit emit, Table symbolTable, Diagnostics diag)
      throws IOException {
    this.scanner = scanner;
    this.emit = emit;
    this.symbolTable = symbolTable;
    this.diag = diag;
    nextToken();
  }

  public boolean parse(String className) throws Exception {
    emit.initProgramClass(className);

    while (!(token instanceof EOFToken)) {
      parseStatement();
    }

    emit.finish();
    emit.writeClassToFile(className);

    return diag.getErrorCount() == 0;
  }

  private void parseStatement() throws IOException {
    if (token instanceof IdentToken id) {
      parseAssignment(id);
    } else if (token instanceof KeywordToken k && k.getValue().equals("printf")) {
      parsePrint();
    } else if (token instanceof SpecialSymbolToken s && s.getValue().equals(";")) {
      nextToken();
    } else {
      diag.error(token.line, token.column,
          "Unexpected token in statement: " + token.getValue());
      nextToken();
    }
  }

  private void parseAssignment(IdentToken id) throws IOException {
    String name = id.value;
    nextToken();
    expect("=");

    parseExpression();

    int idx = symbolTable.getVariableIndex(name);
    if (idx == -1) {
      idx = emit.defineIntVariable(name);
      symbolTable.addVariable(name);
    }

    emit.emitStoreInt(idx);
    expect(";");
  }

  private void parsePrint() throws IOException {
    nextToken();
    expect("(");
    parseExpression();
    emit.emitPrintInt();
    expect(")");
    expect(";");
  }

  private void parseExpression() throws IOException {
    parseAdditiveExpression();
  }

  private void parseAdditiveExpression() throws IOException {
    parseMultiplicativeExpression();
    while (token instanceof SpecialSymbolToken s &&
        (s.getValue().equals("+") || s.getValue().equals("-"))) {
      String op = s.getValue();
      nextToken();
      parseMultiplicativeExpression();
      if (op.equals("+")) {
        emit.emitAdd();
      } else {
        emit.emitSub();
      }
    }
  }

  private void parseMultiplicativeExpression() throws IOException {
    parsePrimary();
    while (token instanceof SpecialSymbolToken s &&
        (s.getValue().equals("*") || s.getValue().equals("/") || s.getValue().equals("%"))) {
      String op = s.getValue();
      nextToken();
      parsePrimary();
      switch (op) {
        case "*":
          emit.emitMul();
          break;
        case "/":
          emit.emitDiv();
          break;
        case "%":
          emit.emitRem();
          break;
      }
    }
  }

  private void parsePrimary() throws IOException {
    if (token instanceof NumberToken n) {
      emit.emitPushInt(Integer.parseInt(n.getValue()));
      nextToken();
    } else if (token instanceof IdentToken id) {
      String name = id.getValue();
      nextToken();
      int idx = symbolTable.getVariableIndex(name);
      if (idx == -1) {
        diag.error(id.line, id.column, "Undefined variable: " + name);
      } else {
        emit.emitLoadInt(idx);
      }
    } else if (token instanceof SpecialSymbolToken s && s.getValue().equals("(")) {
      nextToken();
      parseExpression();
      expect(")");
    } else {
      diag.error(token.line, token.column, "Unexpected token in expression: " + token.getValue());
      nextToken();
    }
  }

  private void nextToken() throws IOException {
    token = scanner.next();
  }

  private void expect(String expected) throws IOException {
    if (token instanceof SpecialSymbolToken s && s.getValue().equals(expected)) {
      nextToken();
    } else {
      diag.error(token.line, token.column,
          "Expected '" + expected + "' but found '" + token.getValue() + "'");
    }
  }
}