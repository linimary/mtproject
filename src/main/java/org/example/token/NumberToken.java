package org.example.token;

public class NumberToken extends LiteralToken {

  public long value;

  public NumberToken(int line, int column, long value) {
    super(line, column);
    this.value = value;
  }

  @Override
  public String getValue() {
    return Long.toString(value);
  }

  @Override
  public String toString() {
    return String.format("line %d, column %d: %d - %s",
        line, column, value, getClass().getSimpleName());
  }
}
