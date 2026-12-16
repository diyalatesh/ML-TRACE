
import java.io.*;

public class ReportGenerator {

    public static void generate(
        double slope, double intercept,
        double mae, double prediction,
        double javaTime, double llvmO0,
        double llvmO2
    ) {
        try {
            File folder = new File("output/reports");
            folder.mkdirs();

            PrintWriter out = new PrintWriter(
                "output/reports/MLTRACE_Report.txt"
            );

            out.println("===== MLTRACE PROJECT REPORT =====");
            out.println("Machine Learning Performance Analyzer");
            out.println();

            out.println("===== MODEL ANALYSIS =====");
            out.println("Algorithm: Linear Regression");
            out.println("Slope: " + slope);
            out.println("Intercept: " + intercept);
            out.println("MAE: " + mae);
            out.println("Predicted Score: " + prediction);

            out.println();
            out.println("===== PERFORMANCE =====");
            out.println("Java: " + javaTime + " ms");
            out.println("LLVM O0: " + llvmO0 + " ms");
            out.println("LLVM O2: " + llvmO2 + " ms");

            out.println();
            out.println("===== SYSTEM =====");
            out.println("Language: Java 17");
            out.println("Compiler Infrastructure: LLVM");
            out.println("Status: Completed");

            out.close();

            System.out.println(
                "Report saved successfully!"
            );

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
