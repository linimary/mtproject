package org.example.tablesymbol;

import java.lang.reflect.Field;
import org.example.token.IdentToken;

public class FieldSymbol extends TableSymbol {

  public Field fieldInfo;

  public FieldSymbol(IdentToken token, Field fieldInfo) {
    super(token.line, token.column, token.value);
    this.fieldInfo = fieldInfo;
  }

  @Override
  public String toString() {
    return String.format(
        "line %d, column %d: %s - %s fieldtype=%s",
        line, column, value, getClass().getSimpleName(),
        fieldInfo.getType().getTypeName()
    );
  }
}
