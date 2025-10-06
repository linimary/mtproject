package org.example.tablesymbol;

import java.lang.reflect.Type;
import org.example.token.IdentToken;

public abstract class TypeSymbol extends TableSymbol {

  public Type type;

  public TypeSymbol(IdentToken token, Type type) {
    super(token.line, token.column, token.value);
    this.type = type;
  }

  @Override
  public String toString() {
    return String.format(
        "line %d, column %d: %s - %s type=%s",
        line, column, value, getClass().getSimpleName(),
        type != null ? type.getTypeName() : "null"
    );
  }
}
