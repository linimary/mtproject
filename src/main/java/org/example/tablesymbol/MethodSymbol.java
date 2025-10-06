package org.example.tablesymbol;

import java.lang.reflect.Method;
import org.example.token.IdentToken;

public class MethodSymbol extends TableSymbol {

  public Class<?> returnType;
  public FormalParamSymbol[] formalParams;
  public Method methodInfo;

  public MethodSymbol(IdentToken token, Class<?> returnType, FormalParamSymbol[] formalParams,
      Method methodInfo) {
    super(token.line, token.column, token.value);
    this.returnType = returnType;
    this.formalParams = formalParams;
    this.methodInfo = methodInfo;
  }

    /*
    public Class<?>[] getParamTypes() {
        Class<?>[] paramTypes = new Class<?>[formalParams.length];
        for (int i = 0; i < formalParams.length; i++) {
            paramTypes[i] = formalParams[i].paramType;
        }
        return paramTypes;
    }
    */

  @Override
  public String toString() {
    StringBuilder s = new StringBuilder();
    s.append(String.format("line %d, column %d: %s - %s methodsignature=%s %s(",
        line, column, value, getClass().getSimpleName(), returnType.getTypeName(), value));

    for (FormalParamSymbol param : formalParams) {
      s.append(String.format("%s %s, ", param.paramType.getTypeName(), param.value));
    }

    if (formalParams.length != 0) {
      s.setLength(s.length() - 2); // remove last comma
    }
    s.append(")");

    return s.toString();
  }
}
