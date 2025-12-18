public class Cell {
    public final int row;
    public final int col;
    private boolean visited = false;

    public boolean[] walls = {true, true, true, true};

    // Properti Graf Berbobot
    public String terrainType;
    public int weight; // Bobot (1, 5, atau 10)
    public Cell predecessor = null;

    // Digunakan untuk A* dan Dijkstra
    public int minCost = Integer.MAX_VALUE;

    // Properti untuk A*
    public int gCost = Integer.MAX_VALUE; // Biaya dari start ke node ini
    public int hCost; // Biaya heuristik (ke tujuan)
    public int fCost; // gCost + hCost (total estimasi)

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }
}