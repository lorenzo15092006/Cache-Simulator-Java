/*
 * Automatic correction - Programming Project 2026-27, Dati e Algoritmi.
 *
 * Usage: put cacheSim.java in this folder (next to Grader.java and the tests/ folder), then
 *     javac Grader.java
 *     java Grader
 *
 * The grader:
 *  1. compiles cacheSim.java (javac cacheSim.java);
 *  2. runs java cacheSim on each small test, saving the output in outputs/, and compares it
 *     line by line with the expected output in tests/
 *  3. runs java cacheSim on the large test with k=10 and k=100000, each with a 1-minute cap
 */
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class Grader {

    static final String[] SMALL_TESTS = {"test1", "test2", "test3", "test4"};
    static final int[] SMALL_K = {5, 10};
    static final String LARGE_TEST = "test5";
    static final int[] LARGE_K = {10, 100000};
    static final long TIMEOUT_SEC = 60;

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Paths.get("outputs"));

        // ---- 1. compilation ----
        System.out.println("Compiling cacheSim.java ...");
        File compileLog = new File("outputs/compile_log.txt");
        ProcessBuilder pb = new ProcessBuilder("javac", "cacheSim.java");
        pb.redirectErrorStream(true);
        pb.redirectOutput(compileLog);
        Process p = pb.start();
        if (!p.waitFor(120, TimeUnit.SECONDS) || p.exitValue() != 0) {
            p.destroyForcibly();
            System.out.println("compilation failed (check file " + compileLog.getPath() + "), 0 points assigned");
            return;
        }

        // ---- 2. correctness on small tests ----
        for (String test : SMALL_TESTS) {
            for (int k : SMALL_K) {
                String name = test + "_k" + k;
                long ms = run(test, k, name, TIMEOUT_SEC);
                if (ms < 0) {
                    System.out.println("test " + name + " did not terminate within " + TIMEOUT_SEC
                            + " seconds, 0 points assigned");
                    return;
                }
                if (!sameContent(name)) {
                    System.out.println("file outputs/output_" + name + ".txt is different from what expected (check file tests/expected_"
                            + name + ".txt), 0 points assigned");
                    return;
                }
                System.out.println("test " + name + ": OK (" + ms + " ms)");
            }
        }
        System.out.println("All small tests are correct.");

        // ---- 3. efficiency on the large test ----
        boolean efficient = true;
        for (int k : LARGE_K) {
            String name = LARGE_TEST + "_k" + k;
            System.out.println("Running " + name + " (time limit: " + TIMEOUT_SEC + " seconds) ...");
            long ms = run(LARGE_TEST, k, name, TIMEOUT_SEC);
            if (ms < 0) {
                System.out.println("test " + name + ": did not terminate within " + TIMEOUT_SEC + " seconds");
                efficient = false;
                continue;
            }
            if (!sameContent(name)) {
                System.out.println("file outputs/output_" + name + ".txt is different from what expected (check file tests/expected_"
                        + name + ".txt), 0 points assigned");
                return;
            }
            System.out.println("test " + name + ": OK (" + ms + " ms)");
        }
        if (efficient) System.out.println("program correct and efficient, 2 points assigned");
        else System.out.println("program is correct but not efficient, 1 point assigned");
    }

    /* Runs "java cacheSim tests/<test>.txt k", saving stdout to outputs/output_<name>.txt. */
    static long run(String test, int k, String name, long timeoutSec) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("java", "cacheSim", "tests/" + test + ".txt", Integer.toString(k));
        pb.redirectOutput(new File("outputs/output_" + name + ".txt"));
        pb.redirectError(new File("outputs/stderr_" + name + ".txt"));
        long start = System.nanoTime();
        Process p = pb.start();
        boolean finished = p.waitFor(timeoutSec, TimeUnit.SECONDS);
        long ms = (System.nanoTime() - start) / 1_000_000;
        if (!finished) {
            p.destroyForcibly();
            p.waitFor();
            return -1;
        }
        return ms;
    }

    /* Line-by-line comparison of the produced output with the expected one. */
    static boolean sameContent(String name) throws IOException {
        try (BufferedReader got = new BufferedReader(new FileReader("outputs/output_" + name + ".txt"));
             BufferedReader exp = new BufferedReader(new FileReader("tests/expected_" + name + ".txt"))) {
            while (true) {
                String g = nextLine(got);
                String e = nextLine(exp);
                if (g == null || e == null) return g == null && e == null;
                if (!g.equals(e)) return false;
            }
        }
    }
    static String nextLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.replaceAll("\\s+", "");
            if (!line.isEmpty()) return line;
        }
        return null;
    }
}
