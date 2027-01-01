package service;
import org.junit.jupiter.api.Test;import org.junit.jupiter.api.io.TempDir;import java.nio.file.*;import java.util.Random;import static org.junit.jupiter.api.Assertions.*;
class HuffmanCodecTest{
 @TempDir Path dir;private final HuffmanCodec codec=new HuffmanCodec();
 @Test void roundTripsTextAndBinary()throws Exception{byte[] data="the quick brown fox jumps over the lazy dog ".repeat(20).getBytes();Path in=dir.resolve("in.txt"),zip=dir.resolve("a.huf"),out=dir.resolve("out.txt");Files.write(in,data);codec.compress(in,zip);codec.decompress(zip,out);assertArrayEquals(data,Files.readAllBytes(out));}
 @Test void handlesEmptyAndSingleSymbolFiles()throws Exception{for(byte[] data:new byte[][]{new byte[0],new byte[]{7,7,7,7,7}}){Path in=dir.resolve("in"+data.length),zip=dir.resolve("x"+data.length),out=dir.resolve("o"+data.length);Files.write(in,data);codec.compress(in,zip);codec.decompress(zip,out);assertArrayEquals(data,Files.readAllBytes(out));}}
 @Test void handlesAllByteValues()throws Exception{byte[] data=new byte[256*4];for(int i=0;i<data.length;i++)data[i]=(byte)(i%256);Path in=dir.resolve("all"),zip=dir.resolve("all.huf"),out=dir.resolve("all.out");Files.write(in,data);codec.compress(in,zip);codec.decompress(zip,out);assertArrayEquals(data,Files.readAllBytes(out));}
 @Test void rejectsTruncatedAndInvalidArchives() throws Exception {
  Path badMagic = dir.resolve("bad-magic.huf"); Files.write(badMagic, new byte[]{1, 2, 3, 4});
  assertThrows(java.io.IOException.class, () -> codec.decompress(badMagic, dir.resolve("bad.out")));
  Path input = dir.resolve("source.txt"), archive = dir.resolve("source.huf");
  Files.writeString(input, "corruption detection test".repeat(30)); codec.compress(input, archive);
  byte[] bytes = Files.readAllBytes(archive); Files.write(archive, java.util.Arrays.copyOf(bytes, bytes.length - 1));
  assertThrows(java.io.IOException.class, () -> codec.decompress(archive, dir.resolve("truncated.out")));
 }
 @Test void reportsCompressionSizes()throws Exception{byte[] data=new byte[10000];new Random(4).nextBytes(data);Path in=dir.resolve("random"),zip=dir.resolve("random.huf");Files.write(in,data);var stats=codec.compress(in,zip);assertEquals(data.length,stats.originalBytes());assertEquals(Files.size(zip),stats.compressedBytes());}
}
