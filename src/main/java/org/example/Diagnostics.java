package org.example;

public abstract class Diagnostics {

  public abstract void error(int line, int column, String message);

  public abstract void warning(int line, int column, String message);

  public abstract void note(int line, int column, String message);

  public abstract int getErrorCount();
}
