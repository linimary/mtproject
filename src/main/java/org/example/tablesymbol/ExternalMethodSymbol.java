package org.example.tablesymbol;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import org.example.token.IdentToken;

public class ExternalMethodSymbol extends TableSymbol {

  public Method[] methodInfo;

  public ExternalMethodSymbol(IdentToken token, Method[] methodInfo) {
    super(token.line, token.column, token.value);
    this.methodInfo = methodInfo;
  }

  @Override
  public String toString() {
    StringBuilder s = new StringBuilder();
    s.append(String.format(
        "line %d, column %d: %s - %s methodsignatures:",
        line, column, value, getClass().getSimpleName()
    ));

    for (Method m : methodInfo) {
      s.append(String.format("\n\t%s %s(", m.getReturnType().getTypeName(), m.getName()));
      Parameter[] params = m.getParameters();
      for (int i = 0; i < params.length; i++) {
        s.append(params[i].getType().getTypeName());
        if (i < params.length - 1) {
          s.append(", ");
        }
      }
      s.append(")");
    }

    return s.toString();
  }
}
