import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.Scanner;

public class MazeApp extends JFrame {
    private static final int MAX_SIZE = 200;

    private static int readSize(Scanner input, String name) {
        while (true) {
            System.out.print(name + " (1-" + MAX_SIZE + "): ");
            String text = input.nextLine().trim();
            try {
                int value = Integer.parseInt(text);
                if (value >= 1 && value <= MAX_SIZE) {
                    return value;
                }
            } catch (NumberFormatException e) {

            }
            System.out.println("Please enter a whole number from 1 to " + MAX_SIZE + ".");
        }
    }

    public MazeApp(int rows, int cols) {
        super("Maze Generator and Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Maze maze = new Maze(rows, cols);

        MazeGenerator generator = new MazeGenerator(maze);
        while (generator.step()) {
        }

        MazeSolver solver = new MazeSolver(maze, maze.getCell(0, 0), maze.getCell(rows - 1, cols - 1));
        while (solver.step()) {
        }
        for (Cell cell : solver.getPath()) {
            cell.setState(Cell.State.PATH);
        }

        add(new MazeCanvas(maze));
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int rows = readSize(input, "Number of rows");
        int cols = readSize(input, "Number of columns");
        SwingUtilities.invokeLater(() -> new MazeApp(rows, cols).setVisible(true));
    }
}