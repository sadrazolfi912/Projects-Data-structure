package application;
import service.HuffmanCodec;

import java.nio.file.*;
import java.util.Locale;

/** Prints a compression-ratio table for four or more supplied files. */
public final class CompressionBenchmark {
    private CompressionBenchmark() {}
    public static void main(String[] args) throws Exception {
        if (args.length < 4) {
            System.err.println("Usage: CompressionBenchmark <file1> <file2> <file3> <file4> [...]");
            System.exit(2);
        }
        HuffmanCodec codec = new HuffmanCodec();
        System.out.printf("%-28s %12s %12s %12s %12s%n", "File", "Original(B)", "Archive(B)", "Ratio(%)", "Saved(%)");
        for (String arg : args) {
            Path input = Path.of(arg);
            Path archive = Files.createTempFile("huffman-benchmark-", ".huf");
            try {
                HuffmanCodec.Stats stats = codec.compress(input, archive);
                double ratio = stats.originalBytes() == 0 ? 0.0 : 100.0 * stats.compressedBytes() / stats.originalBytes();
                System.out.printf(Locale.ROOT, "%-28s %12d %12d %11.2f%% %11.2f%%%n",
                        input.getFileName(), stats.originalBytes(), stats.compressedBytes(), ratio, stats.savingsPercent());
            } finally { Files.deleteIfExists(archive); }
        }
    }
}
