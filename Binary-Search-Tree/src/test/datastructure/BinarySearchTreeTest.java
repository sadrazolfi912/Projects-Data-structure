package datastructure;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import java.util.List;
class BinarySearchTreeTest{
 @Test void insertSearchAndTraversals(){BinarySearchTree t=new BinarySearchTree();for(int x:new int[]{8,3,10,1,6,14,4,7,13})t.insert(x);assertTrue(t.search(7));assertFalse(t.search(99));assertEquals(List.of(1,3,4,6,7,8,10,13,14),t.inorder());assertEquals(List.of(8,3,1,6,4,7,10,14,13),t.preorder());assertEquals(List.of(1,4,7,6,3,13,14,10,8),t.postorder());assertEquals(3,t.height());assertTrue(t.isValidBST());}
 @Test void deleteLeafOneChildAndTwoChildren(){BinarySearchTree t=new BinarySearchTree();for(int x:new int[]{8,3,10,1,6,14,4,7,13})t.insert(x);assertTrue(t.delete(1));assertTrue(t.delete(14));assertTrue(t.delete(3));assertFalse(t.search(3));assertTrue(t.isValidBST());assertEquals(6,t.size());}
 @Test void duplicateAndExtremes(){BinarySearchTree t=new BinarySearchTree();assertTrue(t.insert(Integer.MIN_VALUE));assertTrue(t.insert(Integer.MAX_VALUE));assertFalse(t.insert(Integer.MIN_VALUE));assertEquals(Integer.MIN_VALUE,t.min().orElseThrow());assertEquals(Integer.MAX_VALUE,t.max().orElseThrow());assertTrue(t.isValidBST());}
 @Test void predecessorSuccessorAndLevelOrder(){BinarySearchTree t=new BinarySearchTree();for(int x:new int[]{5,2,8,1,3,7,9})t.insert(x);assertEquals(7,t.successor(5).orElseThrow());assertEquals(3,t.predecessor(5).orElseThrow());assertEquals(List.of(5,2,8,1,3,7,9),t.levelOrder());}
}
