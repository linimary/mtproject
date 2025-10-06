package org.example.token;

public class BooleanToken extends LiteralToken {

  public final boolean value;

  public BooleanToken(int line, int column, boolean value) {
    super(line, column);
    this.value = value;
  }

  @Override
  public String getValue() {
    return Boolean.toString(value);
  }

  @Override
  public String toString() {
    return String.format("line %d, column %d: %s - %s",
        line, column, value, getClass().getSimpleName());
  }
}
