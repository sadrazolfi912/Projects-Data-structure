package model;
import java.util.*;

// Stores a directed graph in insertion order for reproducible traversal.
public final class DirectedGraph {
    private final Map<String, LinkedHashSet<String>> edges = new LinkedHashMap<>();
    public void addNode(String node) { edges.computeIfAbsent(require(node), k -> new LinkedHashSet<>()); }
    public void addEdge(String from, String to) { addNode(from); addNode(to); edges.get(from).add(to); }
    public Set<String> nodes() { return Collections.unmodifiableSet(edges.keySet()); }
    public Set<String> neighbors(String node) { return Collections.unmodifiableSet(edges.getOrDefault(node, new LinkedHashSet<>())); }
    public Map<String, List<String>> snapshot() { Map<String,List<String>> copy=new LinkedHashMap<>(); edges.forEach((k,v)->copy.put(k,List.copyOf(v))); return Collections.unmodifiableMap(copy); }
    private static String require(String s) { if(s==null || s.isBlank()) throw new IllegalArgumentException("Node must not be blank"); return s; }
}
