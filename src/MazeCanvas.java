import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

public class MazeCanvas extends JPanel {
    private static final int MARGIN = 10;
    private static final Color NORMAL_COLOUR = new Color(250, 250, 250); 
    private static final Color ACTIVE_COLOUR = new Color(255, 183, 77);
    private static final Color PATH_COLOUR = new Color(102, 187, 106);
    private static final Color WALL_COLOUR = new Color(20, 20, 20);

    private final Maze maze;

    public MazeCanvas(Maze maze) {
        this.maze = maze;
        setPreferredSize(new Dimension(640, 640));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int rows = maze.getRows();
        int cols = maze.getCols();

        
        int cellSize = Math.max(1, Math.min((getWidth() - 2 * MARGIN) / cols, (getHeight() - 2 * MARGIN) / rows));
        int offsetX = (getWidth() - cellSize * cols) / 2;
        int offsetY = (getHeight() - cellSize * rows) / 2;

        
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                switch (maze.getCell(r, c).getState()) {
                    case ACTIVE: g.setColor(ACTIVE_COLOUR); break;
                    case PATH:   g.setColor(PATH_COLOUR); break;
                    default:     g.setColor(NORMAL_COLOUR); break;
                }
                g.fillRect(offsetX + c * cellSize, offsetY + r * cellSize, cellSize, cellSize);
            }
        }

        g.setColor(WALL_COLOUR);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = maze.getCell(r, c);
                int x = offsetX + c * cellSize;
                int y = offsetY + r * cellSize;
                if (cell.hasTopWall()) g.drawLine(x, y, x + cellSize, y);
                if (cell.hasLeftWall()) g.drawLine(x, y, x, y + cellSize);
                if (c == cols - 1 && cell.hasRightWall()) g.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
                if (r == rows - 1 && cell.hasBottomWall()) g.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
            }
        }
    }
}