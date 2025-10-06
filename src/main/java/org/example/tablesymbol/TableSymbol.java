package org.example.tablesymbol;

import org.example.token.IdentToken;

public abstract class TableSymbol extends IdentToken {

  public TableSymbol(int line, int column, String value) {
    super(line, column, value);
  }
}
