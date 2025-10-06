package org.example.token;

public class StringToken extends LiteralToken {

  public String value;

  public StringToken(int line, int column, String value) {
    super(line, column);
    this.value = value;
  }

  @Override
  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return String.format("line %d, column %d: %s - %s",
        line, column, value, getClass().getSimpleName());
  }
}
