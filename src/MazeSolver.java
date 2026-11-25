import java.util.ArrayList;
import java.util.Collections;

public class MazeSolver {
    private final Maze maze;
    private final Cell exit;
    private final QueueInterface queue;
    private final Cell[][] parent;
    private boolean found = false;

    public MazeSolver(Maze maze, Cell start, Cell exit) {
        this.maze = maze;
        this.exit = exit;
        parent = new Cell[maze.getRows()][maze.getCols()];
        queue = new QueueArrayBased(maze.getRows() * maze.getCols());
        maze.resetVisited();
        start.setVisited(true);
        start.setState(Cell.State.ACTIVE);
        queue.enqueue(start);
    }

    public boolean step() {
        if (found || queue.isEmpty()) {
            return false;
        }
        Cell current = (Cell) queue.dequeue();
        if (current == exit) {
            found = true;
            return false;
        }
        for (Cell next : maze.getOpenNeighbours(current)) {
            if (!next.isVisited()) {
                next.setVisited(true);
                parent[next.getRow()][next.getCol()] = current;
                next.setState(Cell.State.ACTIVE);
                queue.enqueue(next);
            }
        }
        return true;
    }

    public ArrayList<Cell> getPath() {
        ArrayList<Cell> path = new ArrayList<>();
        if (found) {
            for (Cell cell = exit; cell != null; cell = parent[cell.getRow()][cell.getCol()]) {
                path.add(cell);
            }
            Collections.reverse(path);
        }
        return path;
    }
}