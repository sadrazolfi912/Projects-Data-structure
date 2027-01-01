package datastructure;
import org.junit.jupiter.api.Test;import org.junit.jupiter.api.io.TempDir;import java.nio.file.Path;import static org.junit.jupiter.api.Assertions.*;
class BPlusTreeTest{
 @TempDir Path dir;
 @Test void insertsSearchesAndRanges(){BPlusTree t=new BPlusTree(4);for(int i=100;i>=0;i--)t.insert(i,"v"+i);assertEquals(101,t.size());assertEquals("v42",t.search(42).orElseThrow());assertTrue(t.search(200).isEmpty());assertEquals(11,t.range(10,20).size());assertTrue(t.isValid());}
 @Test void deletesAndUpdates(){BPlusTree t=new BPlusTree(3);for(int i=0;i<40;i++)t.insert(i,"a");t.insert(5,"updated");assertEquals("updated",t.search(5).orElseThrow());assertTrue(t.delete(5));assertFalse(t.delete(5));assertTrue(t.isValid());assertEquals(39,t.size());}
 @Test void mixedOperationsExerciseBorrowAndMerge() {
  BPlusTree tree = new BPlusTree(4);
  java.util.TreeMap<Integer, String> expected = new java.util.TreeMap<>();
  for (int i = 0; i < 250; i++) { tree.insert(i, "v" + i); expected.put(i, "v" + i); }
  for (int i = 0; i < 250; i += 2) { assertTrue(tree.delete(i)); expected.remove(i); assertTrue(tree.isValid()); }
  for (int i = 1; i < 250; i += 4) { tree.insert(i, "updated" + i); expected.put(i, "updated" + i); }
  assertEquals(expected.size(), tree.size());
  for (var entry : expected.entrySet()) assertEquals(entry.getValue(), tree.search(entry.getKey()).orElseThrow());
  assertEquals(expected.size(), tree.entries().size());
 }
 @Test void persistsAcrossInstances(){Path file=dir.resolve("records.bpt");BPlusTree first=new BPlusTree(4,file);for(int i=0;i<30;i++)first.insert(i,"record-"+i);BPlusTree second=new BPlusTree(4,file);assertEquals(30,second.size());assertEquals("record-19",second.search(19).orElseThrow());assertTrue(second.isValid());}
}
