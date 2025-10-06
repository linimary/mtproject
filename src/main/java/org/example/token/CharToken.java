package org.example.token;

public class CharToken extends LiteralToken {

  public final char value;

  public CharToken(int line, int column, char value) {
    super(line, column);
    this.value = value;
  }

  @Override
  public String getValue() {
    return Character.toString(value);
  }

  @Override
  public String toString() {
    return String.format("line %d, column %d: '%c' - %s",
        line, column, value, getClass().getSimpleName());
  }
}
