package org.example.token;

public abstract class Token {

  public final int line;
  public final int column;

  public Token(int line, int column) {
    this.line = line;
    this.column = column;
  }

  public abstract String getValue();
}
