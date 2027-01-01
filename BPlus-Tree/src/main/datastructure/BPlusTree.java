package datastructure;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** B+ tree with local split/borrow/merge rebalancing and a simple persistent file. */
public final class BPlusTree {
    private static final int MAGIC = 0x42505431;
    private final int degree;
    private final Path storage;
    private Node root;
    private int size;

    private abstract static class Node {
        final List<Integer> keys = new ArrayList<>();
        Internal parent;
    }
    private static final class Internal extends Node {
        final List<Node> children = new ArrayList<>();
    }
    private static final class Leaf extends Node {
        final List<String> values = new ArrayList<>();
        Leaf next;
    }

    public BPlusTree(int degree) { this(degree, null); }

    public BPlusTree(int degree, Path storage) {
        if (degree < 3) throw new IllegalArgumentException("Degree must be at least 3");
        this.degree = degree;
        this.storage = storage;
        root = new Leaf();
        if (storage != null && Files.exists(storage)) load();
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public Optional<String> search(int key) {
        Leaf leaf = findLeaf(key);
        int index = Collections.binarySearch(leaf.keys, key);
        return index < 0 ? Optional.empty() : Optional.of(leaf.values.get(index));
    }

    public void insert(int key, String value) {
        Objects.requireNonNull(value, "Value is required");
        Leaf leaf = findLeaf(key);
        int index = Collections.binarySearch(leaf.keys, key);
        if (index >= 0) {
            leaf.values.set(index, value);
            persist();
            return;
        }
        index = -index - 1;
        leaf.keys.add(index, key);
        leaf.values.add(index, value);
        size++;
        if (leaf.keys.size() > maxKeys()) splitLeaf(leaf);
        else refreshAncestors(leaf.parent);
        persist();
    }

    /** Removes one key and repairs underflow by borrowing or merging nodes. */
    public boolean delete(int key) {
        Leaf leaf = findLeaf(key);
        int index = Collections.binarySearch(leaf.keys, key);
        if (index < 0) return false;
        leaf.keys.remove(index);
        leaf.values.remove(index);
        size--;

        if (leaf == root) {
            persist();
            return true;
        }
        if (leaf.keys.size() >= minLeafKeys()) {
            refreshAncestors(leaf.parent);
        } else {
            rebalanceLeaf(leaf);
        }
        persist();
        return true;
    }

    public List<Map.Entry<Integer, String>> range(int from, int to) {
        if (from > to) throw new IllegalArgumentException("Invalid range");
        List<Map.Entry<Integer, String>> result = new ArrayList<>();
        Leaf leaf = findLeaf(from);
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                int key = leaf.keys.get(i);
                if (key > to) return List.copyOf(result);
                if (key >= from) result.add(Map.entry(key, leaf.values.get(i)));
            }
            leaf = leaf.next;
        }
        return List.copyOf(result);
    }

    public List<Map.Entry<Integer, String>> entries() {
        List<Map.Entry<Integer, String>> result = new ArrayList<>();
        for (Leaf leaf = leftmost(); leaf != null; leaf = leaf.next)
            for (int i = 0; i < leaf.keys.size(); i++)
                result.add(Map.entry(leaf.keys.get(i), leaf.values.get(i)));
        return List.copyOf(result);
    }

    /** Performs a recursive structural and leaf-chain consistency check. */
    public boolean isValid() {
        try {
            if (root.parent != null) return false;
            Validation v = validate(root, true);
            if (v.count != size) return false;
            List<Map.Entry<Integer, String>> all = entries();
            if (all.size() != size) return false;
            for (int i = 1; i < all.size(); i++)
                if (all.get(i - 1).getKey() >= all.get(i).getKey()) return false;
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private record Validation(int count, int min, int max, int leafDepth) {}

    private Validation validate(Node node, boolean isRoot) {
        if (node instanceof Leaf leaf) {
            if (leaf.keys.size() != leaf.values.size() || leaf.keys.size() > maxKeys()) throw new IllegalStateException();
            if (!isRoot && leaf.keys.size() < minLeafKeys()) throw new IllegalStateException();
            for (int i = 1; i < leaf.keys.size(); i++) if (leaf.keys.get(i - 1) >= leaf.keys.get(i)) throw new IllegalStateException();
            int min = leaf.keys.isEmpty() ? Integer.MAX_VALUE : leaf.keys.get(0);
            int max = leaf.keys.isEmpty() ? Integer.MIN_VALUE : leaf.keys.get(leaf.keys.size() - 1);
            return new Validation(leaf.keys.size(), min, max, 0);
        }
        Internal in = (Internal) node;
        if (in.children.size() != in.keys.size() + 1 || in.children.size() > degree) throw new IllegalStateException();
        if (isRoot ? in.children.size() < 2 : in.children.size() < minChildren()) throw new IllegalStateException();
        int count = 0, min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, depth = -1;
        for (int i = 0; i < in.children.size(); i++) {
            Node child = in.children.get(i);
            if (child.parent != in) throw new IllegalStateException();
            Validation cv = validate(child, false);
            if (depth != -1 && depth != cv.leafDepth) throw new IllegalStateException();
            depth = cv.leafDepth;
            count += cv.count;
            min = Math.min(min, cv.min);
            max = Math.max(max, cv.max);
            if (i > 0 && in.keys.get(i - 1) != cv.min) throw new IllegalStateException();
        }
        return new Validation(count, min, max, depth + 1);
    }

    private int maxKeys() { return degree - 1; }
    private int minLeafKeys() { return degree / 2; }
    private int minChildren() { return (degree + 1) / 2; }

    private Leaf findLeaf(int key) {
        Node node = root;
        while (node instanceof Internal in) {
            int i = 0;
            while (i < in.keys.size() && key >= in.keys.get(i)) i++;
            node = in.children.get(i);
        }
        return (Leaf) node;
    }

    private Leaf leftmost() {
        Node node = root;
        while (node instanceof Internal in) node = in.children.get(0);
        return (Leaf) node;
    }

    private int firstKey(Node node) {
        while (node instanceof Internal in) node = in.children.get(0);
        Leaf leaf = (Leaf) node;
        if (leaf.keys.isEmpty()) throw new IllegalStateException("Non-root subtree has no keys");
        return leaf.keys.get(0);
    }

    private void rebuildKeys(Internal node) {
        node.keys.clear();
        for (int i = 1; i < node.children.size(); i++) node.keys.add(firstKey(node.children.get(i)));
    }

    private void refreshAncestors(Internal node) {
        while (node != null) {
            rebuildKeys(node);
            node = node.parent;
        }
    }

    private void splitLeaf(Leaf leaf) {
        int mid = (leaf.keys.size() + 1) / 2;
        Leaf right = new Leaf();
        right.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
        right.values.addAll(leaf.values.subList(mid, leaf.values.size()));
        leaf.keys.subList(mid, leaf.keys.size()).clear();
        leaf.values.subList(mid, leaf.values.size()).clear();
        right.next = leaf.next;
        leaf.next = right;
        insertRightSibling(leaf, right);
    }

    private void insertRightSibling(Node left, Node right) {
        if (left.parent == null) {
            Internal newRoot = new Internal();
            newRoot.children.add(left);
            newRoot.children.add(right);
            left.parent = newRoot;
            right.parent = newRoot;
            rebuildKeys(newRoot);
            root = newRoot;
            return;
        }
        Internal parent = left.parent;
        int index = parent.children.indexOf(left);
        parent.children.add(index + 1, right);
        right.parent = parent;
        rebuildKeys(parent);
        if (parent.children.size() > degree) splitInternal(parent);
        else refreshAncestors(parent.parent);
    }

    private void splitInternal(Internal node) {
        int mid = node.children.size() / 2;
        Internal right = new Internal();
        right.children.addAll(node.children.subList(mid, node.children.size()));
        node.children.subList(mid, node.children.size()).clear();
        for (Node child : right.children) child.parent = right;
        rebuildKeys(node);
        rebuildKeys(right);
        insertRightSibling(node, right);
    }

    private void rebalanceLeaf(Leaf leaf) {
        Internal parent = leaf.parent;
        int index = parent.children.indexOf(leaf);
        Leaf left = index > 0 ? (Leaf) parent.children.get(index - 1) : null;
        Leaf right = index + 1 < parent.children.size() ? (Leaf) parent.children.get(index + 1) : null;

        if (left != null && left.keys.size() > minLeafKeys()) {
            leaf.keys.add(0, left.keys.remove(left.keys.size() - 1));
            leaf.values.add(0, left.values.remove(left.values.size() - 1));
            refreshAncestors(parent);
            return;
        }
        if (right != null && right.keys.size() > minLeafKeys()) {
            leaf.keys.add(right.keys.remove(0));
            leaf.values.add(right.values.remove(0));
            refreshAncestors(parent);
            return;
        }
        if (left != null) {
            left.keys.addAll(leaf.keys);
            left.values.addAll(leaf.values);
            left.next = leaf.next;
            parent.children.remove(index);
        } else if (right != null) {
            leaf.keys.addAll(right.keys);
            leaf.values.addAll(right.values);
            leaf.next = right.next;
            parent.children.remove(index + 1);
        }
        rebuildKeys(parent);
        rebalanceInternal(parent);
    }

    private void rebalanceInternal(Internal node) {
        if (node == root) {
            if (node.children.size() == 1) {
                root = node.children.get(0);
                root.parent = null;
            } else rebuildKeys(node);
            return;
        }
        if (node.children.size() >= minChildren()) {
            refreshAncestors(node);
            return;
        }
        Internal parent = node.parent;
        int index = parent.children.indexOf(node);
        Internal left = index > 0 ? (Internal) parent.children.get(index - 1) : null;
        Internal right = index + 1 < parent.children.size() ? (Internal) parent.children.get(index + 1) : null;

        if (left != null && left.children.size() > minChildren()) {
            Node moved = left.children.remove(left.children.size() - 1);
            node.children.add(0, moved);
            moved.parent = node;
            rebuildKeys(left);
            rebuildKeys(node);
            refreshAncestors(parent);
            return;
        }
        if (right != null && right.children.size() > minChildren()) {
            Node moved = right.children.remove(0);
            node.children.add(moved);
            moved.parent = node;
            rebuildKeys(right);
            rebuildKeys(node);
            refreshAncestors(parent);
            return;
        }
        if (left != null) {
            left.children.addAll(node.children);
            for (Node child : node.children) child.parent = left;
            parent.children.remove(index);
            rebuildKeys(left);
        } else if (right != null) {
            node.children.addAll(right.children);
            for (Node child : right.children) child.parent = node;
            parent.children.remove(index + 1);
            rebuildKeys(node);
        }
        rebuildKeys(parent);
        rebalanceInternal(parent);
    }

    private void persist() {
        if (storage == null) return;
        try {
            Path absolute = storage.toAbsolutePath();
            Path parent = absolute.getParent();
            if (parent != null) Files.createDirectories(parent);
            Path temp = absolute.resolveSibling(absolute.getFileName() + ".tmp");
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(MAGIC);
                out.writeInt(degree);
                out.writeInt(size);
                for (Map.Entry<Integer, String> entry : entries()) {
                    out.writeInt(entry.getKey());
                    out.writeUTF(entry.getValue());
                }
            }
            try { Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** Inserts a record while loading without rewriting the file being read. */
    private void insertLoaded(int key, String value) {
        Leaf leaf = findLeaf(key);
        int index = Collections.binarySearch(leaf.keys, key);
        if (index >= 0) throw new UncheckedIOException(new IOException("Duplicate key in B+ tree file"));
        index = -index - 1;
        leaf.keys.add(index, key);
        leaf.values.add(index, value);
        size++;
        if (leaf.keys.size() > maxKeys()) splitLeaf(leaf);
        else refreshAncestors(leaf.parent);
    }

    private void load() {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(storage)))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid B+ tree file");
            if (in.readInt() != degree) throw new IOException("Degree mismatch");
            int count = in.readInt();
            if (count < 0) throw new IOException("Invalid record count");
            for (int i = 0; i < count; i++) insertLoaded(in.readInt(), in.readUTF());
            if (in.read() != -1) throw new IOException("Unexpected trailing data");
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
