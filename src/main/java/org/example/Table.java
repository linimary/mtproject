package org.example;

import java.util.*;
import org.example.tablesymbol.FunctionInfo;
import org.example.utils.LocalVariableInfo;

public class Table {

  private final Deque<Map<String, LocalVariableInfo>> scopes = new ArrayDeque<>();
  private final Map<String, FunctionInfo> functions = new HashMap<>();

  private int nextIndex = 1;

  public Table() {
    enterScope();
  }

  public void enterScope() {
    scopes.push(new HashMap<>());
  }

  public void exitScope() {
    scopes.pop();
  }

  private Map<String, LocalVariableInfo> currentScope() {
    return scopes.peek();
  }

  public void addVariable(String name, LocalVariableInfo info) {
    currentScope().put(name, info);
  }

  public void addVariable(String name, Class<?> type) {
    currentScope().put(name, new LocalVariableInfo(type, nextIndex++));
  }

  public LocalVariableInfo getVariableInfo(String name) {
    for (Map<String, LocalVariableInfo> scope : scopes) {
      if (scope.containsKey(name)) {
        return scope.get(name);
      }
    }
    return null;
  }

  public boolean containsVariable(String name) {
    return getVariableInfo(name) != null;
  }

  public void addFunction(String name, FunctionInfo info) {
    functions.put(name, info);
  }

  public boolean containsFunction(String name) {
    return functions.containsKey(name);
  }

  public FunctionInfo getFunctionInfo(String name) {
    return functions.get(name);
  }

  public void addFunction(String name, Class<?> returnType, Class<?> paramType) {
    if (!functions.containsKey(name)) {
      FunctionInfo info = new FunctionInfo(name, returnType, paramType);
      functions.put(name, info);
    }
  }

  public Class<?> getFunctionReturnType(String name) {
    FunctionInfo info = functions.get(name);
    return (info != null) ? info.getReturnType() : null;
  }

  public Class<?> getFunctionParamType(String name) {
    FunctionInfo info = functions.get(name);
    return (info != null) ? info.getParamType() : null;
  }
}
