import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Visualizador extends JPanel {

    char[][] grid;
    List<LabirintoAStar.Pos> path;
    LabirintoAStar.Pos start, goal;

    private double zoom = 1.0;
    private int cellSize = 10;

    private int offsetX = 0;
    private int offsetY = 0;

    private int lastMouseX;
    private int lastMouseY;

    public Visualizador(char[][] g, List<LabirintoAStar.Pos> p,
                        LabirintoAStar.Pos s, LabirintoAStar.Pos o){
        grid=g; path=p; start=s; goal=o;

        // Permite foco para detectar wheel
        setFocusable(true);

        // Scroll de zoom
        addMouseWheelListener(e -> {
            double oldZoom = zoom;
            if (e.getPreciseWheelRotation() < 0)
                zoom *= 1.1;
            else
                zoom /= 1.1;

            // limita zoom mínimo
            zoom = Math.max(0.2, Math.min(zoom, 8.0));

            // aproxima progressivamente
            revalidate();
            repaint();
        });

        // Pan arrastando com mouse
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                offsetX += e.getX() - lastMouseX;
                offsetY += e.getY() - lastMouseY;
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        // calcula tamanho real com zoom
        int w = (int)(grid[0].length * cellSize * zoom);
        int h = (int)(grid.length * cellSize * zoom);
        return new Dimension(w, h);
    }

    public void exibir(){
        JFrame f = new JFrame("Visualização do Labirinto - A* (Zoom + Pan)");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JScrollPane scroll = new JScrollPane(this);
        f.add(scroll);

        f.pack();
        f.setSize(1200,800);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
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
        g2.setColor(Color.GREEN);
        for(LabirintoAStar.Pos p:path)
            g2.fillRect(p.y*cellSize, p.x*cellSize, cellSize, cellSize);

        // Start
        g2.setColor(Color.BLUE);
        g2.fillRect(start.y*cellSize, start.x*cellSize, cellSize, cellSize);

        // Goal
        g2.setColor(Color.RED);
        g2.fillRect(goal.y*cellSize, goal.x*cellSize, cellSize, cellSize);
    }
}
