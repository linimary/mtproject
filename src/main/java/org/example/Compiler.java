package org.example;

import java.io.FileReader;

public class Compiler {

  public static void compile(String file, String className) throws Exception {
    Scanner scanner = new Scanner(new FileReader(file));
    Emit emit = new Emit();
    Table table = new Table();
    Diagnostics diag = new DefaultDiagnostics();
    Parser parser = new Parser(scanner, emit, table, diag, className);

    if (parser.parse()) {
      System.out.println("Parsed successfully!");
      emit.writeClassToFile(className);
    } else {
      System.out.println("Parse failed!");
    }

    if (diag.getErrorCount() == 0) {
      runGeneratedClass(className);
    }
  }

  private static void runGeneratedClass(String className) {
    try {
      System.out.println("\n=== Running generated program ===");
      ProcessBuilder pb = new ProcessBuilder(
          "java", "-cp", "out/classes", className
      );
      pb.inheritIO();
      Process process = pb.start();
      process.waitFor();
    } catch (Exception e) {
      System.err.println("Error running generated class: " + e.getMessage());
    }
  }
}
