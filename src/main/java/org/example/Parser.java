package org.example;

import java.io.IOException;
import org.example.tablesymbol.FunctionInfo;
import org.example.token.EOFToken;
import org.example.token.IdentToken;
import org.example.token.KeywordToken;
import org.example.token.NumberToken;
import org.example.token.SpecialSymbolToken;
import org.example.token.StringToken;
import org.example.token.Token;
import org.example.utils.LocalVariableInfo;
import org.example.utils.TypeUniverse;
import org.objectweb.asm.Label;

public class Parser {

  private final Scanner scanner;
  private final Emit emit;
  private final Table symbolTable;
  private final Diagnostics diag;
  private Token token;

  private String lastPrintedPrompt = null;

  private final String className;

  private Label currentBreakLabel = null;
  private Label currentContinueLabel = null;

  public Parser(Scanner scanner, Emit emit, Table symbolTable, Diagnostics diag, String className)
      throws IOException {
    this.scanner = scanner;
    this.emit = emit;
    this.symbolTable = symbolTable;
    this.diag = diag;
    this.className = className;
    nextToken();
  }

  public boolean parse() throws Exception {
    emit.initProgramClass(className);

    while (!(token instanceof EOFToken)) {
      parseStatement();
    }

    emit.finish();
    emit.writeClassToFile(className);

    return diag.getErrorCount() == 0;
  }

  private void parseStatement() throws IOException {
      if (token instanceof KeywordToken doLoop && doLoop.getValue().equals("do")) {
          parseInfiniteLoopStatement();
          return;
      }

    if (token instanceof KeywordToken k) {
      switch (k.getValue()) {
        case "if":
          parseIfStatement();
          return;

        case "while":
          parseWhileStatement();
          return;

        case "break":
          parseBreak();
          return;

        case "continue":
          parseContinue();
          return;

        case "printf":
          parsePrint();
          return;

        case "scanf":
          parseScanfStatement();
          return;

        case "return":
          parseReturnStatement();
          return;
        default:
          if (TypeUniverse.isType(k.getValue())) {
            parseDeclaration();
            return;
          } else {
            diag.error(token.line, token.column, "Unexpected keyword: " + k.getValue());
            nextToken();
            return;
          }
      }
    } else if (token instanceof IdentToken id) {
      parseAssignment(id);
    } else if (token instanceof SpecialSymbolToken s && s.getValue().equals(";")) {
      nextToken();
    } else {
      Class<?> exprType = parseExpression();
      expect(";");
    }
  }

  private void parseDeclaration() throws IOException {
    Class<?> type = TypeUniverse.getType(token.getValue());
    nextToken();

    if (!(token instanceof IdentToken id)) {
      diag.error(token.line, token.column, "Expected identifier");
      return;
    }

    String name = id.value;
    nextToken();

    if (token instanceof SpecialSymbolToken s && s.getValue().equals("(")) {
      parseFuncDef(type, name);
      return;
    }

    if (symbolTable.containsVariable(name)) {
      diag.error(id.line, id.column, "Variable '" + name + "' already declared");
      while (!(token instanceof SpecialSymbolToken s2 && s2.getValue().equals(";"))) {
        nextToken();
      }
      expect(";");
      return;
    }

    LocalVariableInfo info = new LocalVariableInfo(type, emit.defineVariable(name, type));
    symbolTable.addVariable(name, info);

    if (token instanceof SpecialSymbolToken s3 && s3.getValue().equals("=")) {
      nextToken();
      handleAssignment(type, id, info);
    }

    expect(";");
  }

  private void parseAssignment(IdentToken id) throws IOException {
    String name = id.getValue();
    nextToken();

    LocalVariableInfo info = symbolTable.getVariableInfo(name);
    if (info == null) {
      diag.error(id.line, id.column, "Variable '" + name + "' not declared");
      while (!(token instanceof SpecialSymbolToken s && s.getValue().equals(";"))) {
        nextToken();
      }
      expect(";");
      return;
    }

    Class<?> varType = info.getLocalType();

    if (token instanceof SpecialSymbolToken s) {
      String op = s.getValue();
      if (op.equals("=")) {
        nextToken();
        handleAssignment(varType, id, info);
      } else if (op.equals("+=") || op.equals("-=") || op.equals("*=") || op.equals("/=")
          || op.equals("%=")) {

        nextToken();

        emit.emitLoad(varType, info.getLocalIndex());

        Class<?> exprType = parseExpression();

        Class<?> resultType =
            (varType == double.class || exprType == double.class) ? double.class : int.class;

        if (varType == double.class && exprType == int.class) {
          emit.emitIntToDouble();
        } else if (varType == int.class && exprType == double.class) {
          diag.error(id.line, id.column, "Cannot assign double to int without cast");
        }

        switch (op) {
          case "+=" -> emit.emitAdd(resultType);
          case "-=" -> emit.emitSub(resultType);
          case "*=" -> emit.emitMul(resultType);
          case "/=" -> emit.emitDiv(resultType);
          case "%=" -> {
            if (resultType == int.class) {
              emit.emitRem();
            } else {
              diag.error(id.line, id.column, "Modulo not supported for doubles");
            }
          }
        }

        emit.emitStore(varType, info.getLocalIndex());

      } else {
        diag.error(s.line, s.column, "Expected assignment operator but found " + op);
        nextToken();
      }
    }

    expect(";");
  }

  private void handleAssignment(Class<?> varType, IdentToken id, LocalVariableInfo info)
      throws IOException {
    Class<?> exprType = parseExpression();
    if (varType == double.class && exprType == int.class) {
      emit.emitIntToDouble();
    } else if (varType == int.class && exprType == double.class) {
      diag.error(id.line, id.column, "Cannot assign double to int without cast");
    }

    emit.emitStore(varType, info.getLocalIndex());
  }

  private Class<?> parsePrimary() throws IOException {
    if (token instanceof SpecialSymbolToken s) {
      switch (s.getValue()) {
        case "~":
          nextToken();
          Class<?> t = parsePrimary();
          emit.emitBitwiseNot();
          return t;

        case "!":
          nextToken();
          Class<?> condType = parsePrimary();
          if (condType != int.class && condType != boolean.class) {
            diag.error(token.line, token.column, "Logical NOT requires int or boolean");
          }
          emit.emitLogicalNot();
          return int.class;

        case "-":
          nextToken();
          Class<?> numType = parsePrimary();
          if (numType != int.class && numType != double.class) {
            diag.error(token.line, token.column, "Unary '-' requires int or double");
          }
          emit.emitNegate(numType);
          return numType;

        case "++":
        case "--":
          String op = s.getValue();
          nextToken();
          if (!(token instanceof IdentToken id)) {
            diag.error(token.line, token.column, "Expected identifier after " + op);
            return int.class;
          }
          LocalVariableInfo info = symbolTable.getVariableInfo(id.getValue());
          if (info == null) {
            diag.error(id.line, id.column, "Undefined variable: " + id.getValue());
            nextToken();
            return int.class;
          }
          emit.emitLoad(info.getLocalType(), info.getLocalIndex());
          emit.emitPushInt(1);
          if (op.equals("++")) {
            emit.emitAdd(int.class);
          } else {
            emit.emitSub(int.class);
          }
          emit.emitStore(info.getLocalType(), info.getLocalIndex());
          emit.emitLoad(info.getLocalType(), info.getLocalIndex());
          nextToken();
          return int.class;
      }
    }

    if (token instanceof IdentToken id) {
      String name = id.getValue();
      nextToken();

      if (token instanceof SpecialSymbolToken s && s.getValue().equals("(")) {
        nextToken();
        Class<?> argType = null;
        if (!(token instanceof SpecialSymbolToken s2 && s2.getValue().equals(")"))) {
          argType = parseExpression();
        }
        expect(")");

        if (!symbolTable.containsFunction(name)) {
          diag.error(id.line, id.column, "Undefined function: " + name);
          return int.class;
        }

        emit.setTable(symbolTable);
        emit.emitCallFunction(name);
        return symbolTable.getFunctionReturnType(name);
      }

      if (token instanceof SpecialSymbolToken ss &&
          (ss.getValue().equals("=") ||
              ss.getValue().equals("+=") ||
              ss.getValue().equals("-=") ||
              ss.getValue().equals("*=") ||
              ss.getValue().equals("/=") ||
              ss.getValue().equals("%="))) {

        String op = ss.getValue();
        nextToken();

        LocalVariableInfo info = symbolTable.getVariableInfo(name);
        if (info == null) {
          diag.error(id.line, id.column, "Undefined variable: " + name);
          return int.class;
        }

        Class<?> varType = info.getLocalType();

        if (!op.equals("=")) {
          emit.emitLoad(varType, info.getLocalIndex());
        }

        Class<?> rhsType = parseExpression();

        if (varType == double.class && rhsType == int.class) {
          emit.emitIntToDouble();
        } else if (varType == int.class && rhsType == double.class) {
          diag.error(id.line, id.column, "Cannot assign double to int");
        }

        switch (op) {
          case "=" -> {
          }
          case "+=" -> emit.emitAdd(varType);
          case "-=" -> emit.emitSub(varType);
          case "*=" -> emit.emitMul(varType);
          case "/=" -> emit.emitDiv(varType);
          case "%=" -> emit.emitRem();
        }

        emit.emitStore(varType, info.getLocalIndex());
        emit.emitLoad(varType, info.getLocalIndex());
        return varType;
      }

      LocalVariableInfo info = symbolTable.getVariableInfo(name);
      if (info == null) {
        diag.error(id.line, id.column, "Undefined variable: " + name);
        return int.class;
      }

      if (token instanceof SpecialSymbolToken s2 &&
          (s2.getValue().equals("++") || s2.getValue().equals("--"))) {

        String op2 = s2.getValue();
        nextToken();

        emit.emitLoad(info.getLocalType(), info.getLocalIndex());
        emit.emitDup(info.getLocalType());
        emit.emitPushInt(1);
        if (op2.equals("++")) {
          emit.emitAdd(int.class);
        } else {
          emit.emitSub(int.class);
        }

        emit.emitStore(info.getLocalType(), info.getLocalIndex());
        return int.class;
      }

      emit.emitLoad(info.getLocalType(), info.getLocalIndex());
      return info.getLocalType();
    }

    if (token instanceof NumberToken n) {
      String val = n.getValue();
      nextToken();
      if (val.contains(".")) {
        emit.emitPushDouble(Double.parseDouble(val));
        return double.class;
      } else {
        emit.emitPushInt(Integer.parseInt(val));
        return int.class;
      }
    }

    if (token instanceof SpecialSymbolToken s && s.getValue().equals("(")) {
      nextToken();
      Class<?> t = parseExpression();
      expect(")");
      return t;
    }

    if (token instanceof KeywordToken k && k.getValue().equals("scanf")) {
      return parseScanf();
    }
    diag.error(token.line, token.column, "Unexpected token in expression: " + token.getValue());
    nextToken();
    return int.class;
  }


  private Class<?> parseExpression() throws IOException {
    return parseLogicalOrExpression();
  }

  private Class<?> parseLogicalOrExpression() throws IOException {
    Class<?> left = parseLogicalAndExpression();
    while (token instanceof SpecialSymbolToken s && s.getValue().equals("||")) {
      nextToken();
      Class<?> right = parseLogicalAndExpression();
      emit.emitLogicalOr();
      left = int.class;
    }
    return left;
  }

  private Class<?> parseLogicalAndExpression() throws IOException {
    Class<?> left = parseBitwiseOrExpression();
    while (token instanceof SpecialSymbolToken s && s.getValue().equals("&&")) {
      nextToken();
      Class<?> right = parseBitwiseOrExpression();
      emit.emitLogicalAnd();
      left = int.class;
    }
    return left;
  }

  private Class<?> parseBitwiseOrExpression() throws IOException {
    Class<?> left = parseBitwiseAndExpression();
    while (token instanceof SpecialSymbolToken s && s.getValue().equals("|")) {
      nextToken();
      Class<?> right = parseBitwiseAndExpression();
      emit.emitBitwiseOr(int.class);
      left = int.class;
    }
    return left;
  }

  private Class<?> parseBitwiseAndExpression() throws IOException {
    Class<?> left = parseRelationalExpression();
    while (token instanceof SpecialSymbolToken s && s.getValue().equals("&")) {
      nextToken();
      Class<?> right = parseRelationalExpression();
      emit.emitBitwiseAnd(int.class);
      left = int.class;
    }
    return left;
  }

  private Class<?> parseRelationalExpression() throws IOException {
    Class<?> left = parseAdditiveExpression();
    while (token instanceof SpecialSymbolToken s &&
        (s.getValue().equals(">") || s.getValue().equals("<") ||
            s.getValue().equals(">=") || s.getValue().equals("<=") ||
            s.getValue().equals("==") || s.getValue().equals("!="))) {
      String op = s.getValue();
      nextToken();
      Class<?> right = parseAdditiveExpression();
      emit.emitCompare(op, left, right);
      left = int.class;
    }
    return left;
  }

  private Class<?> parseAdditiveExpression() throws IOException {
    Class<?> left = parseMultiplicativeExpression();
    while (token instanceof SpecialSymbolToken s &&
        (s.getValue().equals("+") || s.getValue().equals("-"))) {
      String op = s.getValue();
      nextToken();
      Class<?> right = parseMultiplicativeExpression();
      Class<?> resultType =
          (left == double.class || right == double.class) ? double.class : int.class;
      if (left == int.class && resultType == double.class) {
        emit.emitIntToDouble();
      }
      if (right == int.class && resultType == double.class) {
        emit.emitIntToDouble();
      }
      if (op.equals("+")) {
        emit.emitAdd(resultType);
      } else {
        emit.emitSub(resultType);
      }
      left = resultType;
    }
    return left;
  }

  private Class<?> parseMultiplicativeExpression() throws IOException {
    Class<?> left = parsePrimary();
    while (token instanceof SpecialSymbolToken s &&
        (s.getValue().equals("*") || s.getValue().equals("/") || s.getValue().equals("%"))) {
      String op = s.getValue();
      nextToken();
      Class<?> right = parsePrimary();
      Class<?> resultType =
          (left == double.class || right == double.class) ? double.class : int.class;
      if (left == int.class && resultType == double.class) {
        emit.emitIntToDouble();
      }
      if (right == int.class && resultType == double.class) {
        emit.emitIntToDouble();
      }
      switch (op) {
        case "*":
          emit.emitMul(resultType);
          break;
        case "/":
          emit.emitDiv(resultType);
          break;
        case "%":
          if (resultType == int.class) {
            emit.emitRem();
          } else {
            diag.error(s.line, s.column, "Modulo not supported for doubles");
          }
          break;
      }
      left = resultType;
    }
    return left;
  }

  private void parseIfStatement() throws IOException {
    expect("if");
    expect("(");
    Class<?> condType = parseExpression();
    expect(")");

    Label elseLabel = new Label();
    Label endLabel = new Label();

    emit.emitJumpIfFalse(condType, elseLabel);

    if (token instanceof SpecialSymbolToken s && s.getValue().equals("{")) {
      parseBlock();
    } else {
      parseStatement();
    }

    emit.emitGoto(endLabel);
    emit.emitLabel(elseLabel);

    if (token instanceof KeywordToken k && k.getValue().equals("else")) {
      nextToken();
      if (token instanceof SpecialSymbolToken s && s.getValue().equals("{")) {
        parseBlock();
      } else {
        parseStatement();
      }
    }

    emit.emitLabel(endLabel);
  }

  private void parseInfiniteLoopStatement() throws IOException {
    expect("do");

    Label startLabel = new Label();
    Label endLabel = new Label();

    Label oldBreak = currentBreakLabel;
    Label oldContinue = currentContinueLabel;

    currentBreakLabel = endLabel;
    currentContinueLabel = startLabel;

    emit.emitLabel(startLabel);

    if (token instanceof SpecialSymbolToken s && s.getValue().equals("{")) {
      parseBlock();
    } else {
      parseStatement();
    }

    expect("loop");

    emit.emitGoto(startLabel);
    emit.emitLabel(endLabel);

    currentBreakLabel = oldBreak;
    currentContinueLabel = oldContinue;
  }

  private void parseWhileStatement() throws IOException {
    expect("while");
    expect("(");

    Label startLabel = new Label();
    Label endLabel = new Label();

    emit.emitLabel(startLabel);

    Class<?> condType = parseExpression();
    expect(")");

    emit.emitJumpIfFalse(condType, endLabel);

    Label oldBreak = currentBreakLabel;
    Label oldContinue = currentContinueLabel;

    currentBreakLabel = endLabel;
    currentContinueLabel = startLabel;

    if (token instanceof SpecialSymbolToken s && s.getValue().equals("{")) {
      parseBlock();
    } else {
      parseStatement();
    }

    currentBreakLabel = oldBreak;
    currentContinueLabel = oldContinue;

    emit.emitGoto(startLabel);
    emit.emitLabel(endLabel);
  }


  private void parseContinue() throws IOException {
    expect("continue");
    expect(";");

    if (currentContinueLabel == null) {
      diag.error(token.line, token.column, "continue not inside loop");
      return;
    }

    emit.emitGoto(currentContinueLabel);
  }

  private void parseBreak() throws IOException {
    expect("break");
    expect(";");

    if (currentBreakLabel == null) {
      diag.error(token.line, token.column, "break not inside loop");
      return;
    }

    emit.emitGoto(currentBreakLabel);
  }

  private void parseFuncDef(Class<?> returnType, String name) throws IOException {
    expect("(");

    Class<?> paramType = null;
    String paramName = null;

    if (!(token instanceof SpecialSymbolToken s && s.getValue().equals(")"))) {
      if (!(token instanceof KeywordToken)) {
        diag.error(token.line, token.column, "Expected parameter type");
      }
      KeywordToken kt = (KeywordToken) token;
      paramType = TypeUniverse.getType(kt.getValue());
      nextToken();

      if (!(token instanceof IdentToken)) {
        diag.error(token.line, token.column, "Expected parameter name");
      }
      IdentToken id = (IdentToken) token;
      paramName = id.getValue();
      nextToken();
    }

    expect(")");

    FunctionInfo info = new FunctionInfo(name, returnType, paramType);
    symbolTable.addFunction(name, info);

    emit.emitBeginFunction(name, paramType, returnType);

    symbolTable.enterScope();

    if (paramName != null) {
      LocalVariableInfo pinfo = emit.defineFunctionParameter(paramName, paramType);
      symbolTable.addVariable(paramName, pinfo);
    }

    parseBlock();

    symbolTable.exitScope();
    emit.emitEndFunction();
  }

  private void parseReturnStatement() throws IOException {
    nextToken();
    Class<?> t = null;

    if (!(token instanceof SpecialSymbolToken s && s.getValue().equals(";"))) {
      t = parseExpression();
    }

    emit.emitReturn(t == null ? void.class : t);

    expect(";");
  }

  private void parseBlock() throws IOException {
    expect("{");
    while (!(token instanceof SpecialSymbolToken s && s.getValue().equals("}"))) {
      parseStatement();
    }
    expect("}");
  }

  private void parsePrint() throws IOException {
    nextToken();
    expect("(");

    if (token instanceof StringToken str) {
      emit.emitPrintString(str.getValue());
      nextToken();
    } else {
      Class<?> type = parseExpression();
      emit.emitPrint(type);
    }

    expect(")");
    expect(";");
  }

  private Class<?> parseScanf() throws IOException {
    nextToken();
    expect("(");
    expect(")");

    if (lastPrintedPrompt != null) {
      emit.emitPrintString(lastPrintedPrompt);
      lastPrintedPrompt = null;
    }

    emit.emitCallScanInt(className);
    return int.class;
  }

  private void parseScanfStatement() throws IOException {
    nextToken();
    expect("(");
    expect(")");

    if (lastPrintedPrompt != null) {
      emit.emitPrintString(lastPrintedPrompt);
      lastPrintedPrompt = null;
    }
  }

  private void nextToken() throws IOException {
    token = scanner.next();
  }

  private void expect(String expected) throws IOException {
    if ((token instanceof SpecialSymbolToken s && s.getValue().equals(expected)) ||
        (token instanceof KeywordToken k && k.getValue().equals(expected))) {
      nextToken();
    } else {
      diag.error(token.line, token.column,
          "Expected '" + expected + "' but found '" + token.getValue() + "'");
    }
  }

  private boolean isInt(Class<?> t) {
    return t == int.class || t == boolean.class;
  }
}