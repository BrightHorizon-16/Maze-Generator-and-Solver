import java.util.ArrayList;
import java.util.Random;

    public class MazeGenerator {
    private final Maze maze;
    private final Random random = new Random();
    private final StackInterface stack = new StackReferenceBased();

    public MazeGenerator(Maze maze) {
        this.maze = maze;
        Cell start = maze.getCell(0, 0);
        start.setVisited(true);
        start.setState(Cell.State.ACTIVE);
        stack.push(start);
    }

    public boolean step() {
        if (stack.isEmpty()) {
            return false;
        }
        try {
            Cell current = (Cell) stack.peek();
            ArrayList<Cell> candidates = maze.getUnvisitedNeighbours(current);
            if (!candidates.isEmpty()) {
                Cell next = candidates.get(random.nextInt(candidates.size()));
                maze.removeWallBetween(current, next);
                next.setVisited(true);
                next.setState(Cell.State.ACTIVE);
                stack.push(next);
            } else {
                Cell finished = (Cell) stack.pop();
                finished.setState(Cell.State.NORMAL);
            }
        } catch (StackException e) {
            throw new IllegalStateException("Generator stack error: " + e.getMessage(), e);
        }
        return !stack.isEmpty();
    }
}
