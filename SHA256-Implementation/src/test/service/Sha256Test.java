package service;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import java.util.HexFormat;
class Sha256Test{
 private final Sha256 sha=new Sha256();
 @Test void knownVectors(){assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",sha.hex(""));assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",sha.hex("abc"));}
 @Test void paddingBoundaries(){assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",sha.hex(new byte[0]));assertEquals(64,sha.hex(new byte[56]).length());assertEquals(64,sha.hex(new byte[64]).length());}
 @Test void standardBlockBoundaryVectorsMatchReference() throws Exception{for(int length:new int[]{55,56,63,64,65}){byte[] input=new byte[length];java.util.Arrays.fill(input,(byte)'a');String expected=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(input));assertEquals(expected,sha.hex(input));}}
 @Test void avalancheEffectChangesAboutHalfOfDigestBits() {
  byte[] original = "Avalanche effect demonstration".getBytes(java.nio.charset.StandardCharsets.UTF_8);
  byte[] changed = original.clone(); changed[0] ^= 0x01;
  byte[] a = sha.digest(original), b = sha.digest(changed); int differentBits = 0;
  for (int i = 0; i < a.length; i++) differentBits += Integer.bitCount((a[i] ^ b[i]) & 0xff);
  // A single input-bit flip should change roughly half of the 256 output bits.
  assertTrue(differentBits >= 90 && differentBits <= 166, "Changed bits: " + differentBits);
 }
 @Test void rejectsNullInput() { assertThrows(IllegalArgumentException.class, () -> sha.digest(null)); }
 @Test void binaryDataIsSupported() throws Exception{byte[] b={0,1,-1,42};assertEquals(HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(b)),sha.hex(b));}
}
