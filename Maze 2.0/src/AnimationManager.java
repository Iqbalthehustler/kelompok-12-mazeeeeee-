import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AnimationManager implements ActionListener {
    private final Maze maze;
    private final MazePanel mazePanel;

    private Timer timer;
    private int visitedIndex;
    private String currentType;

    public AnimationManager(Maze maze, MazePanel mazePanel, int delay) {
        this.maze = maze;
        this.mazePanel = mazePanel;
        this.timer = new Timer(delay, this);
    }

    public void start(String type) {
        if (timer.isRunning()) {
            timer.stop();
        }

        if ("BFS".equals(type)) { mazePanel.setShowStatus("BFS", false); }
        else if ("DFS".equals(type)) { mazePanel.setShowStatus("DFS", false); }
        else if ("DIJKSTRA".equals(type)) { mazePanel.setShowStatus("DIJKSTRA", false); }
        else if ("ASTAR".equals(type)) { mazePanel.setShowStatus("ASTAR", false); }

        this.currentType = type;
        this.visitedIndex = 0;

        mazePanel.startAnimation(type);
        timer.start();
    }

    public void stop() {
        if (timer.isRunning()) {
            timer.stop();
        }
        mazePanel.startAnimation("");
        this.currentType = "";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        List<Cell> visitedOrder;

        if ("BFS".equals(currentType)) { visitedOrder = maze.getVisitedBFS(); }
        else if ("DFS".equals(currentType)) { visitedOrder = maze.getVisitedDFS(); }
        else if ("DIJKSTRA".equals(currentType)) { visitedOrder = maze.getVisitedDijkstra(); }
        else if ("ASTAR".equals(currentType)) { visitedOrder = maze.getVisitedAStar(); }
        else { timer.stop(); return; }

        if (visitedIndex < visitedOrder.size()) {
            mazePanel.nextStep(visitedIndex, 0);
            visitedIndex++;
        } else {
            timer.stop();
            mazePanel.finalizeTrack(currentType);
            mazePanel.currentAnimationType = "";
            mazePanel.repaint();
        }
    }
}