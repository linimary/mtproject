package org.example.token;

public class OtherToken extends Token {

  public String value;

  public OtherToken(int line, int column, String value) {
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
