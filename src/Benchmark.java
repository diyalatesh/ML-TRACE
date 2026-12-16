import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Benchmark {

    private static volatile double javaSink;
    private static final int N = 1_000_000;
    private static final int RUNS = 5;

    // Same arithmetic workload used by the LLVM IR program.
    private static void javaWork() {
        double x = 1.0;

        for (int i = 0; i < N; i++) {
            x += 0.000001;
            x *= 1.0000001;
        }

        javaSink = x;
    }

    // Write a small LLVM IR program that performs the same workload.
    private static Path generateIR() throws Exception {
        Path dir = Path.of("output", "llvm-benchmark");
        Files.createDirectories(dir);

        String ir = """
            @sink = global double 0.0

            define i32 @main() {
            entry:
                %i = alloca i64
                %x = alloca double
                store i64 0, ptr %i
                store double 1.0, ptr %x
                br label %loop

            loop:
                %count = load i64, ptr %i
                %value = load double, ptr %x
                %a = fadd double %value, 1.000000e-06
                %b = fmul double %a, 1.0000001
                store double %b, ptr %x
                %next = add i64 %count, 1
                store i64 %next, ptr %i
                %done = icmp sge i64 %next, 1000000
                br i1 %done, label %exit, label %loop

            exit:
                %final = load double, ptr %x
                store volatile double %final, ptr @sink
                ret i32 0
            }
            """;

        Path input = dir.resolve("benchmark.ll");
        Files.writeString(input, ir);
        return input;
    }

    private static void optimize(Path input, String level, Path output)
            throws Exception {
        Process process = new ProcessBuilder(
            "opt", "-S", "-" + level,
            input.toString(),
            "-o", output.toString()
        ).inheritIO().start();

        int exitCode = process.waitFor();
        if (exitCode != 0 || !Files.exists(output)) {
            throw new IllegalStateException(
                "LLVM " + level + " optimization failed (exit " + exitCode + ")"
            );
        }
    }

    // Includes lli process startup time; these are end-to-end timings.
    private static double measureLLVM(Path irFile) throws Exception {
        long start = System.nanoTime();

        Process process = new ProcessBuilder(
            "lli", irFile.toString()
        ).redirectOutput(ProcessBuilder.Redirect.DISCARD)
         .redirectError(ProcessBuilder.Redirect.INHERIT)
         .start();

        int exitCode = process.waitFor();
        long end = System.nanoTime();

        if (exitCode != 0) {
            throw new IllegalStateException(
                "LLVM execution failed for " + irFile
            );
        }

        return (end - start) / 1_000_000.0;
    }

    private static double measureJava() {
        long start = System.nanoTime();
        javaWork();
        long end = System.nanoTime();
        return (end - start) / 1_000_000.0;
    }

    private static double bestJavaTime() {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < RUNS; i++) {
            best = Math.min(best, measureJava());
        }
        return best;
    }

    private static double bestLLVMTime(Path irFile) throws Exception {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < RUNS; i++) {
            best = Math.min(best, measureLLVM(irFile));
        }
        return best;
    }

    public static void run() {
        try {
            Path input = generateIR();
            Path o0 = input.resolveSibling("benchmark_O0.ll");
            Path o2 = input.resolveSibling("benchmark_O2.ll");
            Path o3 = input.resolveSibling("benchmark_O3.ll");

            optimize(input, "O0", o0);
            optimize(input, "O2", o2);
            optimize(input, "O3", o3);

            // Warm up Java before collecting timings.
            for (int i = 0; i < 3; i++) {
                javaWork();
            }

            double javaTime = bestJavaTime();
            double llvmO0 = bestLLVMTime(o0);
            double llvmO2 = bestLLVMTime(o2);
            double llvmO3 = bestLLVMTime(o3);

            double o2Change = llvmO0 == 0.0
                ? 0.0 : ((llvmO0 - llvmO2) / llvmO0) * 100.0;
            double o3Change = llvmO0 == 0.0
                ? 0.0 : ((llvmO0 - llvmO3) / llvmO0) * 100.0;

            System.out.println();
            System.out.println("========== MLTRACE PERFORMANCE BENCHMARK ==========");
            System.out.printf(Locale.US, "Java:    %.3f ms%n", javaTime);
            System.out.printf(Locale.US, "LLVM O0: %.3f ms%n", llvmO0);
            System.out.printf(Locale.US, "LLVM O2: %.3f ms%n", llvmO2);
            System.out.printf(Locale.US, "LLVM O3: %.3f ms%n", llvmO3);
            System.out.printf(Locale.US, "O2 change vs O0: %.2f%%%n", o2Change);
            System.out.printf(Locale.US, "O3 change vs O0: %.2f%%%n", o3Change);
            System.out.println("LLVM IR files: " + input.getParent());
            System.out.println("====================================================");
            System.out.println(
                "Note: LLVM timings include lli process startup; compare as end-to-end timings."
            );

        } catch (Exception ex) {
            System.err.println("Benchmark Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        run();
    }
}
