package org.example.tablesymbol;

import java.lang.reflect.Parameter;
import org.example.token.IdentToken;

public class FormalParamSymbol extends TableSymbol {

  public Class<?> paramType;
  public Parameter parameterInfo;

  public FormalParamSymbol(IdentToken token, Class<?> paramType, Parameter parameterInfo) {
    super(token.line, token.column, token.value);
    this.paramType = paramType;
    this.parameterInfo = parameterInfo;
  }

  @Override
  public String toString() {
    return String.format(
        "line %d, column %d: %s - %s formalparamtype=%s",
        line, column, value, getClass().getSimpleName(),
        paramType.getTypeName()
    );
  }
}
