
import java.nio.file.*;
import java.util.Locale;

public class LLVMBridge {

    public static void executePrediction(double prediction) {
        try {
            Files.createDirectories(Path.of("output"));

            String value = String.format(
                Locale.US, "%.17e", prediction
            );

            String ir =
                "@.str = private unnamed_addr constant [26 x i8] " +
                "c\"MLTRACE prediction: %.2f\\0A\\00\"\n\n" +

                "declare i32 @printf(ptr, ...)\n\n" +

                "define i32 @main() {\n" +
                "entry:\n" +
                "  %format = getelementptr inbounds [26 x i8], " +
                "ptr @.str, i64 0, i64 0\n" +
                "  %printed = call i32 (ptr, ...) @printf(" +
                "ptr %format, double " + value + ")\n" +
                "  ret i32 0\n" +
                "}\n";

            Files.writeString(
                Path.of("output/generated.ll"), ir
            );

            System.out.println("\n=== LLVM ENGINE ===");
            System.out.println("LLVM IR generated from Java!");

            Process optimize = new ProcessBuilder(
                "opt", "-S", "-passes=default<O2>",
                "output/generated.ll",
                "-o", "output/optimized.ll"
            ).inheritIO().start();

            if (optimize.waitFor() != 0)
                throw new RuntimeException("LLVM optimization failed");

            System.out.println("Optimization completed!");

            Process execute = new ProcessBuilder(
                "lli", "output/optimized.ll"
            ).inheritIO().start();

            if (execute.waitFor() != 0)
                throw new RuntimeException("LLVM execution failed");

        } catch (Exception e) {
            System.out.println("LLVM Error: " + e.getMessage());
        }
    }
}
