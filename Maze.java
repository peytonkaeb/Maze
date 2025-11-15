import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class Maze {

    // DFS to find path from start to end
    public static ArrayList<Pos> dfs(int sRow, int sCol, int eRow, int eCol, int[][] maze) {
        Stack<Pos> stack = new Stack<>();
        Stack<ArrayList<Pos>> paths = new Stack<>();
        boolean[][] visited = new boolean[maze.length][maze[0].length];

        Pos start = new Pos(sRow, sCol);
        stack.push(start);

        ArrayList<Pos> initPath = new ArrayList<>();
        initPath.add(start);
        paths.push(initPath);

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!stack.isEmpty()) {
            Pos cur = stack.pop();
            ArrayList<Pos> curPath = paths.pop();

            visited[cur.row][cur.col] = true;

            if (cur.row == eRow && cur.col == eCol) {
                return curPath; // found the path
            }

            for (int i = 0; i < 4; i++) {
                int nr = cur.row + dr[i];
                int nc = cur.col + dc[i];

                if (nr >= 0 && nr < maze.length && nc >= 0 && nc < maze[0].length) {
                    if (maze[nr][nc] == 1 && !visited[nr][nc]) {
                        Pos next = new Pos(nr, nc);
                        stack.push(next);

                        ArrayList<Pos> newPath = new ArrayList<>(curPath);
                        newPath.add(next);
                        paths.push(newPath);
                    }
                }
            }
        }

        return new ArrayList<>(); // if no path found
    }
    //position
    static class Pos {
        int row;
        int col;
        Pos(int r, int c) {
            this.row = r;
            this.col = c;
        }
    }

    public static void main(String[] args) {
        int[] startEnd = new int[4]; // format startRow, startCol, endRow, endCol
        int[][] maze = loadMaze(startEnd);

        if (maze == null) {
            System.out.println("maze file missing?");
            return;
        }

        int sr = startEnd[0];
        int sc = startEnd[1];
        int er = startEnd[2];
        int ec = startEnd[3];

        ArrayList<Pos> path = dfs(sr, sc, er, ec, maze);

        if (path.size() == 0) {
            System.out.println("No path found");
        } else {
            for (Pos p : path) {
                System.out.println("(" + p.row + ", " + p.col + ")");
            }
        }
    }

    public static int[][] loadMaze(int[] startEnd) {
        int[][] maze = null;
        try {
            Scanner sc = new Scanner(new File("C:\\Users\\peyto\\OneDrive\\Documentos\\maze.txt"));
            int rows = sc.nextInt();
            int cols = sc.nextInt();

            startEnd[0] = sc.nextInt(); // start row
            startEnd[1] = sc.nextInt(); // start col
            startEnd[2] = sc.nextInt(); // end row
            startEnd[3] = sc.nextInt(); // end col

            maze = new int[rows][cols];

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    maze[i][j] = sc.nextInt();
                }
            }

            sc.close();
        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        }

        return maze;
    }
}
