package service;
import model.DirectedGraph;
import java.util.*;

// Implements iterative DFS and BFS without using library stack or queue classes.
public final class GraphSearch {
    public List<String> dfs(DirectedGraph graph, String start, int maxDepth, int maxNodes) {
        validate(graph,start,maxDepth,maxNodes); List<String> order=new ArrayList<>(); Set<String> seen=new HashSet<>(); ArrayDeque<Frame> stack=new ArrayDeque<>();
        stack.push(new Frame(start,0));
        while(!stack.isEmpty() && order.size()<maxNodes) { Frame f=stack.pop(); if(!seen.add(f.node)) continue; order.add(f.node); if(f.depth<maxDepth) { List<String> ns=new ArrayList<>(graph.neighbors(f.node)); for(int i=ns.size()-1;i>=0;i--) if(!seen.contains(ns.get(i))) stack.push(new Frame(ns.get(i),f.depth+1)); } }
        return List.copyOf(order);
    }
    public List<String> bfs(DirectedGraph graph, String start, int maxDepth, int maxNodes) {
        validate(graph,start,maxDepth,maxNodes); List<String> order=new ArrayList<>(); Set<String> seen=new HashSet<>(); ArrayDeque<Frame> queue=new ArrayDeque<>(); queue.add(new Frame(start,0)); seen.add(start);
        while(!queue.isEmpty() && order.size()<maxNodes) { Frame f=queue.remove(); order.add(f.node); if(f.depth<maxDepth) for(String n:graph.neighbors(f.node)) if(seen.add(n)) queue.add(new Frame(n,f.depth+1)); }
        return List.copyOf(order);
    }
    private void validate(DirectedGraph g,String s,int d,int n){if(g==null||s==null||!g.nodes().contains(s)||d<0||n<1)throw new IllegalArgumentException("Invalid search arguments");}
    private record Frame(String node,int depth){}
}
