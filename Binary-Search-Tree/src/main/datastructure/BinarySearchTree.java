package datastructure;
import java.util.*;

// Implements an unbalanced binary search tree with unique integer keys.
public final class BinarySearchTree {
 private static final class Node{int key;Node left,right;Node(int k){key=k;}}
 private Node root;private int size;
 public int size(){return size;}public boolean isEmpty(){return size==0;}
 public boolean insert(int key){if(root==null){root=new Node(key);size++;return true;}Node n=root;while(true){if(key==n.key)return false;if(key<n.key){if(n.left==null){n.left=new Node(key);size++;return true;}n=n.left;}else{if(n.right==null){n.right=new Node(key);size++;return true;}n=n.right;}}}
 public boolean search(int key){Node n=root;while(n!=null){if(key==n.key)return true;n=key<n.key?n.left:n.right;}return false;}
 public boolean delete(int key){int before=size;root=delete(root,key);return size<before;}
 private Node delete(Node n,int k){if(n==null)return null;if(k<n.key)n.left=delete(n.left,k);else if(k>n.key)n.right=delete(n.right,k);else{size--;if(n.left==null)return n.right;if(n.right==null)return n.left;Node s=min(n.right);n.key=s.key;n.right=deleteSuccessor(n.right,s.key);}return n;}
 private Node deleteSuccessor(Node n,int k){if(k<n.key)n.left=deleteSuccessor(n.left,k);else if(k>n.key)n.right=deleteSuccessor(n.right,k);else return n.right;return n;}
 public OptionalInt min(){return root==null?OptionalInt.empty():OptionalInt.of(min(root).key);}public OptionalInt max(){if(root==null)return OptionalInt.empty();Node n=root;while(n.right!=null)n=n.right;return OptionalInt.of(n.key);}
 private Node min(Node n){while(n.left!=null)n=n.left;return n;}
 public OptionalInt successor(int key){Node n=root;Integer best=null;while(n!=null){if(key<n.key){best=n.key;n=n.left;}else n=n.right;}return best==null?OptionalInt.empty():OptionalInt.of(best);}
 public OptionalInt predecessor(int key){Node n=root;Integer best=null;while(n!=null){if(key>n.key){best=n.key;n=n.right;}else n=n.left;}return best==null?OptionalInt.empty():OptionalInt.of(best);}
 public int height(){return height(root);}private int height(Node n){return n==null?-1:1+Math.max(height(n.left),height(n.right));}
 public List<Integer> inorder(){List<Integer> r=new ArrayList<>();in(root,r);return List.copyOf(r);}private void in(Node n,List<Integer>r){if(n!=null){in(n.left,r);r.add(n.key);in(n.right,r);}}
 public List<Integer> preorder(){List<Integer>r=new ArrayList<>();pre(root,r);return List.copyOf(r);}private void pre(Node n,List<Integer>r){if(n!=null){r.add(n.key);pre(n.left,r);pre(n.right,r);}}
 public List<Integer> postorder(){List<Integer>r=new ArrayList<>();post(root,r);return List.copyOf(r);}private void post(Node n,List<Integer>r){if(n!=null){post(n.left,r);post(n.right,r);r.add(n.key);}}
 public List<Integer> levelOrder(){List<Integer>r=new ArrayList<>();if(root==null)return r;ArrayDeque<Node>q=new ArrayDeque<>();q.add(root);while(!q.isEmpty()){Node n=q.remove();r.add(n.key);if(n.left!=null)q.add(n.left);if(n.right!=null)q.add(n.right);}return List.copyOf(r);}
 public boolean isValidBST(){return valid(root,Long.MIN_VALUE,Long.MAX_VALUE);}private boolean valid(Node n,long low,long high){return n==null||(n.key>low&&n.key<high&&valid(n.left,low,n.key)&&valid(n.right,n.key,high));}
}
