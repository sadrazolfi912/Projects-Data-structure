package crawler;
import model.DirectedGraph;
import java.net.*; import java.net.http.*; import java.time.Duration; import java.util.*; import java.util.regex.*;

// Downloads bounded Wikipedia pages and extracts same-language article links.
public final class WikipediaCrawler {
    private static final Pattern LINK=Pattern.compile("href=\"(/wiki/[^\"#?:]+)(?:#[^\"]*)?\"",Pattern.CASE_INSENSITIVE);
    private final HttpClient client; private final String host; private final Duration delay;
    public WikipediaCrawler(String host, Duration delay) { if(host==null||!host.startsWith("https://")||delay==null||delay.isNegative()) throw new IllegalArgumentException("Invalid crawler settings"); this.host=host.replaceAll("/$",""); this.delay=delay; this.client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(); }
    public DirectedGraph crawl(String startPath,int maxDepth,int maxNodes,int linksPerPage) throws Exception {
        if(maxDepth<0||maxNodes<1||linksPerPage<1) throw new IllegalArgumentException("Invalid crawl limits");
        String normalizedStart=normalize(startPath); if(normalizedStart==null) throw new IllegalArgumentException("Start path must be a Wikipedia article path");
        DirectedGraph graph=new DirectedGraph(); ArrayDeque<Page> q=new ArrayDeque<>(); Set<String> visited=new HashSet<>(); q.add(new Page(normalizedStart,0));
        while(!q.isEmpty()&&visited.size()<maxNodes) { Page page=q.remove(); if(!visited.add(page.path)) continue; graph.addNode(page.path); if(page.depth>=maxDepth) continue;
            HttpRequest req=HttpRequest.newBuilder(URI.create(host+page.path)).timeout(Duration.ofSeconds(20)).header("User-Agent","EducationalDataStructuresCrawler/1.0 (course project)").GET().build();
            HttpResponse<String> res=client.send(req,HttpResponse.BodyHandlers.ofString()); if(res.statusCode()!=200) continue;
            Matcher m=LINK.matcher(res.body()); int count=0; while(m.find()&&count<linksPerPage) { String target=normalize(m.group(1)); if(target==null) continue; graph.addEdge(page.path,target); if(!visited.contains(target)&&visited.size()+q.size()<maxNodes) q.add(new Page(target,page.depth+1)); count++; }
            if(!delay.isZero()) Thread.sleep(delay.toMillis());
        }
        return graph;
    }
    private String normalize(String p){ if(p==null||!p.startsWith("/wiki/")||p.contains(":")) return null; return p.replace(' ','_'); }
    private record Page(String path,int depth){}
}
