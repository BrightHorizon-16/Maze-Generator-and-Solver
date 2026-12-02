Maze Generator and Solver

A Java Swing desktop application that generates a random maze, finds the shortest path from the top-left corner to the bottom-right corner, and draws the result in a window.

##How it works 

: randomised depth-first search with backtracking, using a stack.
Solving: breadth-first search, using a queue and parent pointers to rebuild the path.
Display: a custom JPanel that draws the cells, walls and the solution path.
How to compile and run

All source files are in src, with no packages.

From the project folder:

javac -d out src/*.java
java -cp out MazeApp



The program will first asks for the size

Number of rows (1-200): 30
Number of columns (1-200): 30

Any whole number from 1 to 200 is accepted. Anything else (letters, 0, negative numbers, numbers over 200, etc) show an error message and asks again.When you put a whole number between 1- 200 then a window opens showing the finished maze with the route drawn on it.

##What the colours mean:

Green:	The shortest path from the start (top left) to the exit (bottom right)
Orange:	Cells the solver explored that are not on the path
Near-white:	Cells the solver never needed to reach
Black lines: Walls


##Design choices

Class structure


MazeApp: the entry point. Reads the size, builds the maze, runs the generator then the solver, marks the path and opens the window.

MazeCanvas: draws the maze. It only reads from Maze; it never changes it.

MazeGenerator: carves the maze using randomised DFS and a stack.

MazeSolver: finds the shortest path using BFS and a queue.

Maze: the grid. Stores the cells, answers questions about them (neighbours, bounds) and removes walls.

Cell: one square. Its position, four walls, a visited flag and a display state.

StackInterface, StackReferenceBased, Node and StackException are from the linked-list stack from Lab 3 and not changed.

QueueInterface, QueueArrayBased and QueueException: these are from circular-array queue in Lab 4, with a constructor that takes the capacity.

Maze is kept as a plain data model with no knowledge of stacks, queues or drawing. That means the generator, the solver and the canvas can all work on the same maze object without depending on each other.

The generator and solver are declared using the interfaces (StackInterface, QueueInterface) rather than the concrete classes, so a different stack or queue implementation could be swapped in by changing one line.

#Grid coordinates
The grid is a 2D array, Cell[rows][cols], accessed as grid[row][col].
row counts downwards and col counts across, both starting at 0. Cell (0, 0) is the top-left corner.
The start is (0, 0) and the exit is (rows − 1, cols − 1).
Every neighbour lookup goes through inBounds(r, c) first, so cells on the edge of the grid wont try to read outside the array. getCell throws a IllegalArgumentException for coordinates outside the grid.

The Maze constructor rejects sizes below 1 × 1.

#Walls
Each Cell stores four booleans (topWall, bottomWall, leftWall, rightWall). They all start as true, so the maze begins as a solid grid and the generator carves passages by removing walls.
Two neighbouring cells share a wall, but each cell stores its own copy. Maze.removeWallBetween(a, b) works out the direction from a to b and always removes both copies ( example is a's bottom wall and b's top wall), so the two cells never disagree.
Walls can only be removed, never added back, because it is never needed.

#Generator: randomised depth-first search
Start at (0, 0): mark it visited and push it onto the stack.
Each step, look at the top of the stack (peek).
If it has unvisited neighbours, pick one at random, remove the wall between them, mark it visited and push it.
If not, it is a dead end: pop it to backtrack.
Stop when the stack is empty.

Because a wall is only removed when moving into an unvisited cell, there are no loops. And because the algorithm only stops after backtracking all the way to the start, every cell gets visited. The result is a perfect maze: exactly one route between any two cells.

#Solver: breadth-first search
Reset every cell's visited flag (the generator left them all visited), then enqueue the start.
Each step, dequeue a cell. If it is the exit, stop. Otherwise enqueue each open neighbour (no wall in between) that has not been visited, and record where it came from in a parent array.
getPath() follows the parent array back from the exit to the start, then reverses the list.

A queue explores cells in order of distance from the start, so the first time the exit is reached is by the shortest path. Cells are marked visited when they are added to the queue, so each cell is added at most once. That is why the queue is created with room for rows × cols cells, and why it can never overflow.


#Drawing
The cell size is chosen so the whole maze fits in the 640 × 640 panel with a margin, and the maze is centred.
The canvas draws in two passes: first it fills every cell with its colour, then it draws the walls on top, so no fill covers a wall line.
Each cell draws only its top and left walls. The right and bottom walls are drawn only for the last column and last row. Every inside wall is shared by two cells, so this draws each line exactly once.
Colours come from each cell's State (an enum nested in Cell): ACTIVE is orange, PATH is green and everything else is near-white.

Testing

I checked the program with a bunch of sizes ranging from 1 × 1, 1 × 10, to 50 × 20, 100 × 100 and 200 × 200. For every maze I checked that:

every cell was visited by the generator,
nothing is cut off, both copies of every removed wall matched, and the outer border stayed intact,
the solver's path started at (0, 0), ended at the exit and never went through a wall

All tests passed. I also checked that invalid input (abc, 0, 201) is rejected and asked for again, and that new Maze(0, 5) throws an IllegalArgumentException.

Edge cases:

1 × 1: the start is the exit, so the path is that single cell.
A single row or column: the maze is one straight corridor.
200 × 200: cells are only like 3 pixels wide, which is why i choose 200 as the cap.