import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class LabirintoDijkstra {

    /**
     * Classe simples para representar uma posição no grid (x,y)
     */
    public static class Pos {
        public int x, y;
        public Pos(int x, int y) {
            this.x = x; this.y = y;
        }
    }

    /**
     * Classe nó usada no Dijkstra
     * g = custo acumulado até este nó
     * parent = referência para reconstruir o caminho final
     */
    static class Node {
        int x, y;
        int g;
        Node parent;
        Node(int x, int y, int g, Node p) {
            this.x = x;
            this.y = y;
            this.g = g;
            this.parent = p;
        }
    }

    // Matriz do labirinto
    static char[][] grid;
    static int rows, cols;

    /**
     * Cada letra do mapa pode ter 2 posições (portais)
     * Mapeamos char -> lista de posições
     */
    static Map<Character, List<Pos>> portals = new HashMap<>();

    // Movimentos possíveis: baixo, cima, direita, esquerda
    static final int[][] DIRS = {{1,0},{-1,0},{0,1},{0,-1}};

    public static void main(String[] args) throws IOException {

        // Lê arquivo de mapa
        List<String> lines = Files.readAllLines(Paths.get(
                "11//caso1.txt"
        ));

        // Primeira linha contém o símbolo inicial e final
        String[] tokens = lines.get(0).trim().split(" ");
        char startSymbol = tokens[0].charAt(0);
        char goalSymbol  = tokens[1].charAt(0);

        // O restante do arquivo é o labirinto
        lines = lines.subList(1, lines.size());
        rows = lines.size();
        cols = lines.get(0).length();
        grid = new char[rows][cols];

        // Converte linhas para matriz
        for(int i=0;i<rows;i++)
            grid[i] = lines.get(i).toCharArray();

        // Agrupa cada letra encontrada
        detectarPortais();

        // Acha a letra externa
        Pos start = encontrarExterno(startSymbol);

        // Acha a letra interna
        Pos goal  = encontrarInterno(goalSymbol);

        // Executa Dijkstra
        List<Pos> path = dijkstra(start, goal);

        if(path == null){
            System.out.println("Nenhum caminho encontrado.");
            return;
        }

        System.out.println("Caminho encontrado com " + (path.size()-1) + " passos.");

        // Exibe visualizador do caminho
        Visualizador viz = new Visualizador(grid, path, start, goal);
        viz.exibir();
    }

    /**
     * Verifica se uma célula é caminhável
     * '.' caminho livre
     * letra = portal
     */
    static boolean isWalkable(int x,int y){
        if(x<0||x>=rows||y<0||y>=cols) return false;
        char c = grid[x][y];
        return c == '.' || Character.isLetter(c);
    }

    /**
     * Verifica se está na borda do labirinto
     * (isso define portal externo)
     */
    static boolean isExterna(Pos p){
        return p.x==0 || p.y==0 || p.x==rows-1 || p.y==cols-1;
    }

    static boolean isExterna(int x,int y){
        return x==0 || y==0 || x==rows-1 || y==cols-1;
    }

    /**
     * Algoritmo de Dijkstra básico usando matriz
     * (não grafo explícito)
     */
    static List<Pos> dijkstra(Pos start, Pos goal){

        // Fila de prioridade ordenada pelo menor custo
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n->n.g));

        // Matriz de custos mínimos encontrados
        int[][] dist = new int[rows][cols];
        for(int[] r : dist) Arrays.fill(r, Integer.MAX_VALUE/4);

        Node startNode = new Node(start.x,start.y,0,null);
        dist[start.x][start.y] = 0;
        open.add(startNode);

        // Loop principal do Dijkstra
        while(!open.isEmpty()){

            Node cur = open.poll();

            // Chegamos ao destino
            if(cur.x==goal.x && cur.y==goal.y) return reconstr(cur);

            // Ignorar caso exista um caminho melhor já encontrado
            if(cur.g > dist[cur.x][cur.y]) continue;

            char c = grid[cur.x][cur.y];

            // TELEPORTE
            if(Character.isLetter(c)){
                Pos dest = portalCorrespondente(c,cur.x,cur.y);
                if(dest != null){
                    int ng = cur.g + 1;
                    //teletransporta sempre que possivel
                        dist[dest.x][dest.y] = ng;
                        open.add(new Node(dest.x,dest.y,ng,cur));
                    
                }
            }

            // Movimentos normais
            for(int[] d:DIRS){
                int nx = cur.x+d[0], ny = cur.y+d[1];

                if(!isWalkable(nx,ny)) continue;

                int ng = cur.g + 1;
                if(ng < dist[nx][ny]){
                    dist[nx][ny] = ng;
                    open.add(new Node(nx,ny,ng,cur));
                }
            }
        }

        return null; // impossível chegar
    }

    /**
     * Reconstrói caminho final a partir do parent
     */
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

    /**
     * Encontra todas as letras do mapa e agrupa
     * Exemplo:
     *   'A' -> [pos1, pos2]
     *   'B' -> [pos3, pos4]
     */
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

    /**
     * Lógica de teleporte:
     * Se a posição atual é EXTERNA → teleporta para a INTERNA da mesma letra
     * Se é INTERNA → teleporta para a EXTERNA
     */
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

    /**
     * Retorna a posição externa daquela letra
     * (menor distância da borda)
     */
    static Pos encontrarExterno(char c){
        return portals.get(c).stream().min(Comparator.comparingInt(p ->
                Math.min(Math.min(p.x, rows-1-p.x), Math.min(p.y, cols-1-p.y))
        )).get();
    }

    /**
     * Retorna a posição interna daquela letra
     */
    static Pos encontrarInterno(char c){
        return portals.get(c).stream().max(Comparator.comparingInt(p -> distDaBorda(p))).get();
    }

    /**
     * Mede quão longe da borda a posição está
     */
    static int distDaBorda(Pos p){
        return Math.min(Math.min(p.x, rows-p.x), Math.min(p.y, cols-p.y));
    }
}
