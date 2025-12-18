import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class MazePanel extends JPanel {
    private final Maze maze;
    private final int CELL_SIZE = 10; // Dikecilkan untuk 60x80

    // State Animasi
    private List<Cell> animatedVisitedCells = new ArrayList<>();
    public String currentAnimationType = "";

    // Status Permanen (TRACKING)
    private List<Cell> trackBFSVisited = new ArrayList<>();
    private List<Cell> trackDFSVisited = new ArrayList<>();
    private List<Cell> trackDijkstraVisited = new ArrayList<>();
    private List<Cell> trackAStarVisited = new ArrayList<>();

    // Status Tampilan Permanen
    private boolean showBFS = false;
    private boolean showDFS = false;
    private boolean showDijkstra = false;
    private boolean showAStar = false;

    // Konstanta Warna
    private static final Color WALL_COLOR = Color.decode("#333333");
    private static final Color BFS_COLOR = Color.decode("#3498DB");
    private static final Color DFS_COLOR = Color.decode("#E74C3C");
    private static final Color DIJKSTRA_COLOR = Color.decode("#27AE60");
    private static final Color A_STAR_COLOR = Color.decode("#F1C40F");

    private static final Color START_COLOR = Color.decode("#2ECC71");
    private static final Color END_COLOR = Color.decode("#9B59B6");

    // Warna Medan
    private static final Color COLOR_GRASS = Color.decode("#D4EFDF");
    private static final Color COLOR_MUD = Color.decode("#AF601A");
    private static final Color COLOR_WATER = Color.decode("#A9CCE3");

    // Warna Transparan dan Animasi
    private static final Color BFS_LIGHT = new Color(52, 152, 219, 80);
    private static final Color DFS_LIGHT = new Color(231, 76, 60, 80);
    private static final Color DIJKSTRA_LIGHT = new Color(39, 174, 96, 80);
    private static final Color A_STAR_LIGHT = new Color(241, 196, 15, 80);
    private static final Color BFS_ANIM = new Color(52, 152, 219, 180);
    private static final Color DFS_ANIM = new Color(231, 76, 60, 180);
    private static final Color DIJKSTRA_ANIM = new Color(39, 174, 96, 180);
    private static final Color A_STAR_ANIM = new Color(241, 196, 15, 180);


    public MazePanel(Maze maze) {
        this.maze = maze;
        setPreferredSize(new Dimension(
                maze.getCols() * CELL_SIZE,
                maze.getRows() * CELL_SIZE
        ));
        setBackground(Color.decode("#ECF0F1"));
    }

    public void setShowStatus(String type, boolean show) {
        if ("BFS".equals(type)) {
            this.showBFS = show;
        } else if ("DFS".equals(type)) {
            this.showDFS = show;
        } else if ("DIJKSTRA".equals(type)) {
            this.showDijkstra = show;
        } else if ("ASTAR".equals(type)) {
            this.showAStar = show;
        }
        if (currentAnimationType.isEmpty()) {
            repaint();
        }
    }

    public void startAnimation(String type) {
        this.currentAnimationType = type;
        this.animatedVisitedCells.clear();
        repaint();
    }

    public void finalizeTrack(String type) {
        if ("BFS".equals(type)) {
            trackBFSVisited.clear(); trackBFSVisited.addAll(maze.getVisitedBFS());
        } else if ("DFS".equals(type)) {
            trackDFSVisited.clear(); trackDFSVisited.addAll(maze.getVisitedDFS());
        } else if ("DIJKSTRA".equals(type)) {
            trackDijkstraVisited.clear(); trackDijkstraVisited.addAll(maze.getVisitedDijkstra());
        } else if ("ASTAR".equals(type)) {
            trackAStarVisited.clear(); trackAStarVisited.addAll(maze.getVisitedAStar());
        }
        setShowStatus(type, true);
        repaint();
    }

    public void clearAllTracks() {
        trackBFSVisited.clear(); trackDFSVisited.clear(); trackDijkstraVisited.clear();
        trackAStarVisited.clear();
        this.showBFS = false; this.showDFS = false; this.showDijkstra = false; this.showAStar = false;
        repaint();
    }

    public boolean nextStep(int visitedIndex, int pathIndex) {
        List<Cell> visitedOrder;

        if ("BFS".equals(currentAnimationType)) { visitedOrder = maze.getVisitedBFS(); }
        else if ("DFS".equals(currentAnimationType)) { visitedOrder = maze.getVisitedDFS(); }
        else if ("DIJKSTRA".equals(currentAnimationType)) { visitedOrder = maze.getVisitedDijkstra(); }
        else if ("ASTAR".equals(currentAnimationType)) { visitedOrder = maze.getVisitedAStar(); }
        else { return false; }

        if (visitedIndex < visitedOrder.size()) {
            animatedVisitedCells.add(visitedOrder.get(visitedIndex));
            repaint();
            return true;
        }

        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        Cell[][] grid = maze.getGrid();
        int rows = maze.getRows();
        int cols = maze.getCols();

        // --- 0. Gambar Latar Belakang Medan (Terrain) ---
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid[r][c];
                int x = c * CELL_SIZE;
                int y = r * CELL_SIZE;

                switch (cell.terrainType) {
                    case "Mud": g2d.setColor(COLOR_MUD); break;
                    case "Water": g2d.setColor(COLOR_WATER); break;
                    default: g2d.setColor(COLOR_GRASS); break;
                }
                g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
            }
        }

        // --- 1. Gambar TRACK Permanen (Area Explored) ---
        if (showDFS && !trackDFSVisited.isEmpty()) { g2d.setColor(DFS_LIGHT); drawCells(g2d, trackDFSVisited); }
        if (showBFS && !trackBFSVisited.isEmpty()) { g2d.setColor(BFS_LIGHT); drawCells(g2d, trackBFSVisited); }
        if (showDijkstra && !trackDijkstraVisited.isEmpty()) { g2d.setColor(DIJKSTRA_LIGHT); drawCells(g2d, trackDijkstraVisited); }
        if (showAStar && !trackAStarVisited.isEmpty()) { g2d.setColor(A_STAR_LIGHT); drawCells(g2d, trackAStarVisited); }

        // --- 2. Gambar Animasi Aktif (Overlay) ---
        if (!currentAnimationType.isEmpty()) {
            Color baseColor, pathColor;

            if ("BFS".equals(currentAnimationType)) { baseColor = BFS_ANIM; pathColor = BFS_COLOR; }
            else if ("DFS".equals(currentAnimationType)) { baseColor = DFS_ANIM; pathColor = DFS_COLOR; }
            else if ("DIJKSTRA".equals(currentAnimationType)) { baseColor = DIJKSTRA_ANIM; pathColor = DIJKSTRA_COLOR; }
            else { baseColor = A_STAR_ANIM; pathColor = A_STAR_COLOR; }

            g2d.setColor(baseColor);
            drawCells(g2d, animatedVisitedCells);

            // Gambar jalur final (jika animasi selesai)
            List<Cell> path = getPathList(currentAnimationType);
            List<Cell> visited = getVisitedList(currentAnimationType);

            if (animatedVisitedCells.size() == visited.size() && !path.isEmpty()) {
                g2d.setColor(pathColor);
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                drawPathLine(g2d, path);
            }
        }

        // --- 3. Gambar Jalur Final Permanen (Di Atas Track Area) ---
        if (showDFS && !trackDFSVisited.isEmpty()) { g2d.setColor(DFS_COLOR); g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); drawPathLine(g2d, maze.getPathDFS()); }
        if (showBFS && !trackBFSVisited.isEmpty()) { g2d.setColor(BFS_COLOR); g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); drawPathLine(g2d, maze.getPathBFS()); }
        if (showDijkstra && !trackDijkstraVisited.isEmpty()) { g2d.setColor(DIJKSTRA_COLOR); g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); drawPathLine(g2d, maze.getPathDijkstra()); }
        if (showAStar && !trackAStarVisited.isEmpty()) { g2d.setColor(A_STAR_COLOR); g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); drawPathLine(g2d, maze.getPathAStar()); }

        // --- 4. Gambar Dinding ---
        g2d.setColor(WALL_COLOR);
        g2d.setStroke(new BasicStroke(2));
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid[r][c];
                int x = c * CELL_SIZE;
                int y = r * CELL_SIZE;
                if (cell.walls[0]) g2d.drawLine(x, y, x + CELL_SIZE, y);
                if (cell.walls[1]) g2d.drawLine(x + CELL_SIZE, y, x + CELL_SIZE, y + CELL_SIZE);
                if (cell.walls[2]) g2d.drawLine(x, y + CELL_SIZE, x + CELL_SIZE, y + CELL_SIZE);
                if (cell.walls[3]) g2d.drawLine(x, y, x, y + CELL_SIZE);
            }
        }

        // --- 5. Gambar Titik Awal/Akhir (Digambar PALING AKHIR) ---
        g2d.setStroke(new BasicStroke(1));
        g2d.setColor(START_COLOR);
        g2d.fillRect(0, 0, CELL_SIZE, CELL_SIZE);
        g2d.setColor(END_COLOR);
        g2d.fillRect((cols - 1) * CELL_SIZE, (rows - 1) * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    // ... (Metode pembantu getPathList, getVisitedList, drawCells, drawPathLine tetap sama) ...
    private List<Cell> getPathList(String type) {
        return switch (type) {
            case "BFS" -> maze.getPathBFS();
            case "DFS" -> maze.getPathDFS();
            case "DIJKSTRA" -> maze.getPathDijkstra();
            case "ASTAR" -> maze.getPathAStar();
            default -> Collections.emptyList();
        };
    }

    private List<Cell> getVisitedList(String type) {
        return switch (type) {
            case "BFS" -> maze.getVisitedBFS();
            case "DFS" -> maze.getVisitedDFS();
            case "DIJKSTRA" -> maze.getVisitedDijkstra();
            case "ASTAR" -> maze.getVisitedAStar();
            default -> Collections.emptyList();
        };
    }

    private void drawCells(Graphics2D g2d, List<Cell> cells) {
        for (Cell cell : cells) {
            int x = cell.col * CELL_SIZE;
            int y = cell.row * CELL_SIZE;
            g2d.fillRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);
        }
    }

    private void drawPathLine(Graphics2D g2d, List<Cell> path) {
        for (int i = 0; i < path.size() - 1; i++) {
            Cell c1 = path.get(i);
            Cell c2 = path.get(i + 1);

            int x1 = c1.col * CELL_SIZE + CELL_SIZE / 2;
            int y1 = c1.row * CELL_SIZE + CELL_SIZE / 2;
            int x2 = c2.col * CELL_SIZE + CELL_SIZE / 2;
            int y2 = c2.row * CELL_SIZE + CELL_SIZE / 2;

            g2d.drawLine(x1, y1, x2, y2);
        }
    }
}