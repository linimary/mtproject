package org.example.tablesymbol;

public class FunctionInfo {

  private final String name;
  private final Class<?> returnType;
  private final Class<?> paramType;

  public FunctionInfo(String name, Class<?> returnType, Class<?> paramType) {
    this.name = name;
    this.returnType = returnType;
    this.paramType = paramType;
  }

  public String getName() {
    return name;
  }

  public Class<?> getReturnType() {
    return returnType;
  }

  public Class<?> getParamType() {
    return paramType;
  }
}

