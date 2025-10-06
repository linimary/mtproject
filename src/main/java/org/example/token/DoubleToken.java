package org.example.token;

public class DoubleToken extends LiteralToken {

  public final double value;

  public DoubleToken(int line, int column, double value) {
    super(line, column);
    this.value = value;
  }

  @Override
  public String getValue() {
    return Double.toString(value);
  }

  @Override
  public String toString() {
    return String.format("line %d, column %d: %s - %s",
        line, column, value, getClass().getSimpleName());
  }
}