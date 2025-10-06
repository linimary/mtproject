package org.example.token;

public class EOFToken extends Token {

  public EOFToken(int line, int column) {
    super(line, column);
  }

  @Override
  public String getValue() {
    return "EOF";
  }

  @Override
  public String toString() {
    return String.format("line %d, column %d: EOF - %s",
        line, column, getClass().getSimpleName());
  }
}
