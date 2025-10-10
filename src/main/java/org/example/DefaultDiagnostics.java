package org.example;

public class DefaultDiagnostics extends Diagnostics {

  private int errorCount = 0;
  private int warningCount = 0;
  private int noteCount = 0;

  public int getErrorCount() {
    return errorCount;
  }

  public int getWarningCount() {
    return warningCount;
  }

  public int getNoteCount() {
    return noteCount;
  }

  @Override
  public void error(int line, int column, String message) {
    System.out.printf("Error at line %d, column %d: %s%n", line, column, message);
    errorCount++;
  }

  @Override
  public void warning(int line, int column, String message) {
    System.out.printf("Warning at line %d, column %d: %s%n", line, column, message);
    warningCount++;
  }

  @Override
  public void note(int line, int column, String message) {
    System.out.printf("Note at line %d, column %d: %s%n", line, column, message);
    noteCount++;
  }
}
