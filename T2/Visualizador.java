import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Visualizador extends JPanel {

    char[][] grid;
    List<LabirintoDijkstra.Pos> path;
    LabirintoDijkstra.Pos start, goal;

    private double zoom = 1.0;
    private final int cellSize = 10;

    private double offsetX = 0;
    private double offsetY = 0;

    private int lastMouseX;
    private int lastMouseY;

    public Visualizador(char[][] g, List<LabirintoDijkstra.Pos> p,
                        LabirintoDijkstra.Pos s, LabirintoDijkstra.Pos o){
        grid=g;
        path=p;
        start=s;
        goal=o;

        setFocusable(true);

        // Zoom focado no mouse
        addMouseWheelListener(e -> {
            double oldZoom = zoom;
            if(e.getPreciseWheelRotation()<0) zoom*=1.1;
            else zoom/=1.1;

            zoom = Math.max(0.2, Math.min(zoom, 6.0));

            double scale = zoom / oldZoom;

            int mx = e.getX();
            int my = e.getY();
            offsetX = mx - scale*(mx - offsetX);
            offsetY = my - scale*(my - offsetY);

            revalidate();
            repaint();
        });

        // Pan arrastando
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                offsetX += (e.getX() - lastMouseX);
                offsetY += (e.getY() - lastMouseY);
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        int w = (int)(grid[0].length * cellSize * zoom) + 500;
        int h = (int)(grid.length * cellSize * zoom) + 500;
        return new Dimension(w, h);
    }

    public void exibir(){
        JFrame f = new JFrame("Visualização do Labirinto (Dijkstra)");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JScrollPane scroll = new JScrollPane(this);
        scroll.getVerticalScrollBar().setUnitIncrement(30);

        f.add(scroll);

        f.setSize(1200,800);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.translate(offsetX, offsetY);
        g2.scale(zoom, zoom);

        for(int x=0;x<grid.length;x++){
            for(int y=0;y<grid[0].length;y++){
                char c = grid[x][y];
                if(c=='#') g2.setColor(Color.DARK_GRAY);
                else if(Character.isLetter(c)) g2.setColor(Color.ORANGE);
                else g2.setColor(Color.WHITE);

                g2.fillRect(y*cellSize, x*cellSize, cellSize, cellSize);
            }
        }

        // Path
        g2.setColor(new Color(0,200,0));
        for(LabirintoDijkstra.Pos p:path)
            g2.fillRect(p.y*cellSize, p.x*cellSize, cellSize, cellSize);

        // Start
        g2.setColor(Color.BLUE);
        g2.fillRect(start.y*cellSize, start.x*cellSize, cellSize, cellSize);

        // Goal
        g2.setColor(Color.RED);
        g2.fillRect(goal.y*cellSize, goal.x*cellSize, cellSize, cellSize);
    }
}
