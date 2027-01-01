package service;
import model.DirectedGraph;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*; import java.util.List;
class GraphSearchTest {
 @Test void dfsAndBfsVisitEachNodeOnce(){ DirectedGraph g=new DirectedGraph(); g.addEdge("A","B");g.addEdge("A","C");g.addEdge("B","D");g.addEdge("C","D"); GraphSearch s=new GraphSearch(); assertEquals(List.of("A","B","D","C"),s.dfs(g,"A",4,10)); assertEquals(List.of("A","B","C","D"),s.bfs(g,"A",4,10)); }
 @Test void depthAndNodeLimitsAreRespected(){ DirectedGraph g=new DirectedGraph();g.addEdge("A","B");g.addEdge("B","C");assertEquals(List.of("A","B"),new GraphSearch().bfs(g,"A",1,9));assertEquals(1,new GraphSearch().dfs(g,"A",9,1).size()); }
 @Test void rejectsUnknownStart(){assertThrows(IllegalArgumentException.class,()->new GraphSearch().bfs(new DirectedGraph(),"x",1,2));}
}
