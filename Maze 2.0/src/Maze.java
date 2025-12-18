import java.util.*;

public class Maze {
    private final int rows;
    private final int cols;
    private final Cell[][] grid;
    private final Random random = new Random();

    private List<Cell> pathBFS = Collections.emptyList();
    private List<Cell> pathDFS = Collections.emptyList();
    private List<Cell> pathDijkstra = Collections.emptyList();
    private List<Cell> pathAStar = Collections.emptyList();

    private List<Cell> visitedBFS = Collections.emptyList();
    private List<Cell> visitedDFS = Collections.emptyList();
    private List<Cell> visitedDijkstra = Collections.emptyList();
    private List<Cell> visitedAStar = Collections.emptyList();

    public Maze(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        initializeGrid();
        generateMaze(0, 0);
        resetCellStatus();
    }

    private void initializeGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = new Cell(r, c);

                // Pola Medan yang Lebih Sulit: 50% Grass, 25% Mud, 25% Water
                String type;
                int rand = random.nextInt(100);

                if (rand < 50) {
                    type = "Grass";
                } else if (rand < 75) {
                    type = "Mud";
                } else {
                    type = "Water";
                }

                switch (type) {
                    case "Mud": cell.weight = 5; break;
                    case "Water": cell.weight = 10; break;
                    default: cell.weight = 1; break;
                }
                cell.terrainType = type;
                grid[r][c] = cell;
            }
        }

        // Pastikan Start dan End adalah Grass
        grid[0][0].terrainType = "Grass"; grid[0][0].weight = 1;
        grid[rows-1][cols-1].terrainType = "Grass"; grid[rows-1][cols-1].weight = 1;
    }

    private void generateMaze(int startRow, int startCol) {
        Stack<Cell> stack = new Stack<>();
        Cell current = grid[startRow][startCol];
        current.setVisited(true);
        stack.push(current);

        while (!stack.isEmpty()) {
            current = stack.peek();
            Cell next = findUnvisitedNeighbor(current);

            if (next != null) {
                removeWall(current, next);
                next.setVisited(true);
                stack.push(next);
            } else {
                stack.pop();
            }
        }
    }

    private Cell findUnvisitedNeighbor(Cell cell) {
        int r = cell.row;
        int c = cell.col;
        List<Cell> neighbors = new ArrayList<>();

        if (r > 0 && !grid[r - 1][c].isVisited()) neighbors.add(grid[r - 1][c]);
        if (c < cols - 1 && !grid[r][c + 1].isVisited()) neighbors.add(grid[r][c + 1]);
        if (r < rows - 1 && !grid[r + 1][c].isVisited()) neighbors.add(grid[r + 1][c]);
        if (c > 0 && !grid[r][c - 1].isVisited()) neighbors.add(grid[r][c - 1]);

        if (!neighbors.isEmpty()) {
            return neighbors.get(random.nextInt(neighbors.size()));
        }
        return null;
    }

    private void removeWall(Cell current, Cell next) {
        int dRow = next.row - current.row;
        int dCol = next.col - current.col;

        if (dRow == -1) { current.walls[0] = false; next.walls[2] = false; }
        else if (dRow == 1) { current.walls[2] = false; next.walls[0] = false; }
        else if (dCol == 1) { current.walls[1] = false; next.walls[3] = false; }
        else if (dCol == -1) { current.walls[3] = false; next.walls[1] = false; }
    }

    private List<Cell> getValidNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();
        int r = cell.row;
        int c = cell.col;

        if (!cell.walls[0] && r > 0) neighbors.add(grid[r - 1][c]);
        if (!cell.walls[1] && c < cols - 1) neighbors.add(grid[r][c + 1]);
        if (!cell.walls[2] && r < rows - 1) neighbors.add(grid[r + 1][c]);
        if (!cell.walls[3] && c > 0) neighbors.add(grid[r][c - 1]);

        return neighbors;
    }

    // --- Algoritma A* ---
    public boolean solveAStar() {
        resetCellStatus();

        Cell start = grid[0][0];
        Cell end = grid[rows - 1][cols - 1];

        PriorityQueue<Cell> openSet = new PriorityQueue<>(Comparator.comparingInt(c -> c.fCost));
        List<Cell> visitedOrder = new ArrayList<>();

        start.gCost = 0;
        start.hCost = calculateManhattanDistance(start, end);
        start.fCost = start.hCost;

        openSet.offer(start);

        while (!openSet.isEmpty()) {
            Cell current = openSet.poll();

            if (current.isVisited()) continue;
            current.setVisited(true);
            visitedOrder.add(current);

            if (current == end) {
                pathAStar = reconstructPathAStar(start, end);
                visitedAStar = visitedOrder;
                return true;
            }

            for (Cell neighbor : getValidNeighbors(current)) {
                int tentativeGCost = current.gCost + neighbor.weight;

                if (tentativeGCost < neighbor.gCost) {
                    neighbor.predecessor = current;
                    neighbor.gCost = tentativeGCost;
                    neighbor.hCost = calculateManhattanDistance(neighbor, end);
                    neighbor.fCost = neighbor.gCost + neighbor.hCost;

                    openSet.remove(neighbor);
                    openSet.offer(neighbor);
                }
            }
        }
        pathAStar = Collections.emptyList();
        visitedAStar = visitedOrder;
        return false;
    }

    private int calculateManhattanDistance(Cell cell, Cell target) {
        return Math.abs(cell.row - target.row) + Math.abs(cell.col - target.col);
    }

    // --- Algoritma Dijkstra ---
    public boolean solveDijkstra() {
        resetCellStatus();

        Cell start = grid[0][0];
        Cell end = grid[rows - 1][cols - 1];

        PriorityQueue<Cell> queue = new PriorityQueue<>(Comparator.comparingInt(c -> c.minCost));
        List<Cell> visitedOrder = new ArrayList<>();

        start.minCost = 0;
        queue.offer(start);

        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            if (current.isVisited()) continue;
            current.setVisited(true);
            visitedOrder.add(current);

            if (current == end) {
                pathDijkstra = reconstructPathDijkstra(start, end);
                visitedDijkstra = visitedOrder;
                return true;
            }

            for (Cell neighbor : getValidNeighbors(current)) {
                int newCost = current.minCost + neighbor.weight;

                if (newCost < neighbor.minCost) {
                    neighbor.minCost = newCost;
                    neighbor.predecessor = current;
                    queue.remove(neighbor);
                    queue.offer(neighbor);
                }
            }
        }
        pathDijkstra = Collections.emptyList();
        visitedDijkstra = visitedOrder;
        return false;
    }

    // --- Algoritma BFS ---
    public boolean solveBFS() {
        resetCellStatus();
        Queue<Cell> queue = new LinkedList<>();
        Cell start = grid[0][0];
        Cell end = grid[rows - 1][cols - 1];
        start.setVisited(true);
        queue.offer(start);

        Cell[][] predecessor = new Cell[rows][cols];
        List<Cell> visitedOrder = new ArrayList<>();

        while (!queue.isEmpty()) {
            Cell current = queue.poll();
            visitedOrder.add(current);

            if (current == end) {
                pathBFS = reconstructPath(predecessor, start, end);
                visitedBFS = visitedOrder;
                return true;
            }

            for (Cell neighbor : getValidNeighbors(current)) {
                if (!neighbor.isVisited()) {
                    neighbor.setVisited(true);
                    predecessor[neighbor.row][neighbor.col] = current;
                    queue.offer(neighbor);
                }
            }
        }
        pathBFS = Collections.emptyList();
        visitedBFS = visitedOrder;
        return false;
    }

    // --- Algoritma DFS ---
    public boolean solveDFS() {
        resetCellStatus();
        Stack<Cell> stack = new Stack<>();
        Cell start = grid[0][0];
        Cell end = grid[rows - 1][cols - 1];
        start.setVisited(true);
        stack.push(start);

        Cell[][] predecessor = new Cell[rows][cols];
        List<Cell> visitedOrder = new ArrayList<>();

        while (!stack.isEmpty()) {
            Cell current = stack.pop();
            visitedOrder.add(current);

            if (current == end) {
                pathDFS = reconstructPath(predecessor, start, end);
                visitedDFS = visitedOrder;
                return true;
            }

            for (Cell neighbor : getValidNeighbors(current)) {
                if (!neighbor.isVisited()) {
                    neighbor.setVisited(true);
                    predecessor[neighbor.row][neighbor.col] = current;
                    stack.push(neighbor);
                }
            }
        }
        pathDFS = Collections.emptyList();
        visitedDFS = visitedOrder;
        return false;
    }

    // Rekonstruksi jalur
    private List<Cell> reconstructPath(Cell[][] predecessor, Cell start, Cell end) {
        List<Cell> path = new LinkedList<>();
        Cell current = end;

        while (current != null && current != start) {
            ((LinkedList<Cell>) path).addFirst(current);
            current = predecessor[current.row][current.col];
        }
        if (current == start) {
            ((LinkedList<Cell>) path).addFirst(start);
        }
        return path;
    }

    private List<Cell> reconstructPathDijkstra(Cell start, Cell end) { return reconstructPathAStar(start, end); }
    private List<Cell> reconstructPathAStar(Cell start, Cell end) {
        List<Cell> path = new LinkedList<>();
        Cell current = end;

        while (current != null && current != start) {
            ((LinkedList<Cell>) path).addFirst(current);
            current = current.predecessor;
        }
        if (current == start) {
            ((LinkedList<Cell>) path).addFirst(start);
        }
        return path;
    }

    private void resetCellStatus() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid[r][c];
                cell.setVisited(false);
                cell.minCost = Integer.MAX_VALUE;
                cell.predecessor = null;
                cell.gCost = Integer.MAX_VALUE;
                cell.fCost = Integer.MAX_VALUE;
            }
        }
    }

    // --- Getter ---
    public Cell[][] getGrid() { return grid; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }

    public List<Cell> getPathBFS() { return pathBFS; }
    public List<Cell> getPathDFS() { return pathDFS; }
    public List<Cell> getPathDijkstra() { return pathDijkstra; }
    public List<Cell> getPathAStar() { return pathAStar; }

    public List<Cell> getVisitedBFS() { return visitedBFS; }
    public List<Cell> getVisitedDFS() { return visitedDFS; }
    public List<Cell> getVisitedDijkstra() { return visitedDijkstra; }
    public List<Cell> getVisitedAStar() { return visitedAStar; }
}