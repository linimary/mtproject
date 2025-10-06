package org.example.token;

public class IdentToken extends Token {

  public final String value;

  public IdentToken(int line, int column, String value) {
    super(line, column);
    this.value = value;
  }

  @Override
  public String getValue() {
    return value;
  }
}
