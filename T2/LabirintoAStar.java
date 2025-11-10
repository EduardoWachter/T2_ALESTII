import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class LabirintoAStar {

    public static class Pos {
        public int x, y;
        public Pos(int x, int y) {
            this.x = x; this.y = y;
        }
    }

    static class Node {
        int x, y;
        int g;
        int h;
        int f;
        Node parent;
        Node(int x, int y, int g, int h, Node p) {
            this.x = x; 
            this.y = y; 
            this.g = g; 
            this.h = h; 
            this.f = g+h; 
            this.parent = p;
        }
    }

    static char[][] grid;
    static int rows, cols;

    static Map<Character, List<Pos>> portals = new HashMap<>();

    static final int[][] DIRS = {{1,0},{-1,0},{0,1},{0,-1}};

    public static void main(String[] args) throws IOException {

        List<String> lines = Files.readAllLines(Paths.get(
                "C:\\Users\\eduar\\OneDrive\\Documentos\\EDUARDO\\EDUARDO\\ESTUDO\\PUC\\3 SEM\\ALEST2\\T2\\11\\caso8.txt"
        ));

        // Primeira linha: início e fim
        String[] tokens = lines.get(0).trim().split(" ");
        char startSymbol = tokens[0].charAt(0);
        char goalSymbol  = tokens[1].charAt(0);

        // Resto é mapa
        lines = lines.subList(1, lines.size());
        rows = lines.size();
        cols = lines.get(0).length();
        grid = new char[rows][cols];

        for(int i=0;i<rows;i++)
            grid[i] = lines.get(i).toCharArray();

        detectarPortais();

        Pos start = encontrarExterno(startSymbol);
        Pos goal  = encontrarInterno(goalSymbol);

        List<Pos> path = aStar(start, goal);

        if(path == null){
            System.out.println("Nenhum caminho encontrado.");
            return;
        }

        System.out.println("Caminho encontrado com " + (path.size()-1) + " passos.");

        // Visualização externa
        Visualizador viz = new Visualizador(grid, path, start, goal);
        viz.exibir();
    }

    static boolean isWalkable(int x,int y){
        if(x<0||x>=rows||y<0||y>=cols) return false;
        char c = grid[x][y];
        if(c == '.') return true;
        if(Character.isLetter(c)) return true;
        return false;
    }

    static boolean isExterna(Pos p){
        return p.x==0 || p.y==0 || p.x==rows-1 || p.y==cols-1;
    }

    static boolean isExterna(int x,int y){
        return x==0 || y==0 || x==rows-1 || y==cols-1;
    }

    static int heur(Pos a, Pos b){
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    static List<Pos> aStar(Pos start, Pos goal){
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n->n.f));
        int[][] gscore = new int[rows][cols];
        for(int[] r:gscore) Arrays.fill(r, Integer.MAX_VALUE/4);

        Node startNode = new Node(start.x,start.y,0,heur(start,goal),null);
        open.add(startNode);
        gscore[start.x][start.y] = 0;

        while(!open.isEmpty()){
            Node cur = open.poll();
            if(cur.x==goal.x && cur.y==goal.y) return reconstr(cur);
            if(cur.g > gscore[cur.x][cur.y]) continue;

            char c = grid[cur.x][cur.y];

            // Teleporte com paridade externa <-> interna
            if(Character.isLetter(c)){
                Pos dest = portalCorrespondente(c,cur.x,cur.y);
                if(dest != null){
                    int ng = cur.g+1;
                    if(ng < gscore[dest.x][dest.y]){
                        gscore[dest.x][dest.y] = ng;
                        open.add(new Node(dest.x,dest.y,ng,heur(dest,goal),cur));
                    }
                }
            }

            for(int[] d:DIRS){
                int nx = cur.x+d[0], ny = cur.y+d[1];
                if(!isWalkable(nx,ny)) continue;
                int ng = cur.g+1;
                if(ng < gscore[nx][ny]){
                    gscore[nx][ny] = ng;
                    open.add(new Node(nx,ny,ng,heur(new Pos(nx,ny),goal),cur));
                }
            }
        }
        return null;
    }

    static List<Pos> reconstr(Node end){
        List<Pos> p = new ArrayList<>();
        Node c = end;
        while(c!=null){
            p.add(new Pos(c.x,c.y));
            c = c.parent;
        }
        Collections.reverse(p);
        return p;
    }

    static void detectarPortais(){
        portals.clear();
        for(int x=0;x<rows;x++){
            for(int y=0;y<cols;y++){
                char c = grid[x][y];
                if(Character.isLetter(c)){
                    portals.putIfAbsent(c,new ArrayList<>());
                    portals.get(c).add(new Pos(x,y));
                }
            }
        }
    }

    static Pos portalCorrespondente(char letra,int x,int y){
        List<Pos> L = portals.get(letra);
        if(L == null || L.size() != 2) return null;

        Pos p1 = L.get(0);
        Pos p2 = L.get(1);

        boolean aExt = isExterna(p1);
        boolean bExt = isExterna(p2);

        // externo -> interno
        if(x==p1.x && y==p1.y && aExt && !bExt) return p2;
        if(x==p2.x && y==p2.y && bExt && !aExt) return p1;

        // interno -> externo
        if(x==p1.x && y==p1.y && !aExt && bExt) return p2;
        if(x==p2.x && y==p2.y && !bExt && aExt) return p1;

        return null;
    }

    static Pos encontrarExterno(char c){
        return portals.get(c).stream().min(Comparator.comparingInt(p ->
            Math.min(Math.min(p.x, rows-1-p.x), Math.min(p.y, cols-1-p.y))
        )).get();
    }

    static Pos encontrarInterno(char c){
        return portals.get(c).stream().max(Comparator.comparingInt(p -> distDaBorda(p))).get();
    }

    static int distDaBorda(Pos p){
        return Math.min(Math.min(p.x, rows-p.x), Math.min(p.y, cols-p.y));
    }
}
