import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.example.Compiler;

public class TestRunnerUtil {

  public static void runTests(String testDir) throws Exception {
    int passed = 0, failed = 0;

    List<Path> sources = Files.list(Path.of(testDir))
        .filter(p -> p.toString().endsWith(".scs"))
        .sorted()
        .toList();

    for (Path sourceFile : sources) {
      String baseName = sourceFile.getFileName().toString().replace(".scs", "");
      Path resultFile = Path.of(testDir, baseName + ".result");

      System.out.println("▶️  " + baseName);

      try {
        Compiler.compile(sourceFile.toString(), baseName);

        ProcessBuilder pb = new ProcessBuilder("java", "-cp", "out/classes", baseName);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        String actualOutput = normalize(new String(process.getInputStream().readAllBytes()));
        process.waitFor();

        String expectedOutput = normalize(Files.readString(resultFile));

        if (actualOutput.equals(expectedOutput)) {
          System.out.println("✅ Passed\n");
          passed++;
        } else {
          System.out.println("❌ Failed");
          System.out.println("Expected:\n" + expectedOutput);
          System.out.println("Got:\n" + actualOutput + "\n");
          failed++;
        }

      } catch (Exception e) {
        System.out.println("💥 Crashed: " + e.getMessage() + "\n");
        failed++;
      }
    }

    System.out.println("=== SUMMARY ===");
    System.out.println("✅ Passed: " + passed);
    System.out.println("❌ Failed: " + failed);
  }

  private static String normalize(String s) {
    return s.replace("\r\n", "\n")
        .replace("\r", "\n")
        .lines()
        .map(String::trim)
        .reduce((a, b) -> a + "\n" + b)
        .orElse("");
  }
}
