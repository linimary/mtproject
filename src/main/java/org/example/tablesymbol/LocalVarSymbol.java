package org.example.tablesymbol;

import org.example.token.IdentToken;

public class LocalVarSymbol extends TableSymbol {

  public Class<?> localType;
  public int localIndex;

  public LocalVarSymbol(IdentToken token, Class<?> localType, int localIndex) {
    super(token.line, token.column, token.value);
    this.localType = localType;
    this.localIndex = localIndex;
  }

  @Override
  public String toString() {
    return String.format(
        "line %d, column %d: %s - %s localvartype=%s localindex=%d",
        line, column, value, getClass().getSimpleName(),
        localType.getTypeName(), localIndex
    );
  }
}
