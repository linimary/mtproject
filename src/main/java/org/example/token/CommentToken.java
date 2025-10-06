package org.example.token;

public class CommentToken extends Token {

  public final String value;
  public final boolean isInline;

  public CommentToken(int line, int column, String value, boolean isInline) {
    super(line, column);
    this.value = value;
    this.isInline = isInline;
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
