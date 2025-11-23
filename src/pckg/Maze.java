package pckg;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Stack;
import java.util.concurrent.TimeUnit;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

public class Maze {
	
	private static File[] filesArray = new File("mazes").listFiles();
	static int currMaze = 0;
	static JPanel mazePanel;
	static JPanel[][] cells;
	static Timer timer = null;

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
        
        showGUI(maze, sr, sc, er, ec, path);
    }

    public static int[][] loadMaze(int[] startEnd) {
        int[][] maze = null;
        try {
       
            Scanner sc = new Scanner(filesArray[currMaze]);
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
    
	public static void showGUI(int[][] maze, int sr, int sc, int er, int ec, ArrayList<Pos> path) {
		
		int mazeRows = maze.length;
		int mazeCols = maze[0].length;
		
		JFrame frame = new JFrame("Maze Solver");
		frame.setLayout(new FlowLayout(FlowLayout.CENTER));
		frame.setIconImage(new ImageIcon("maze.png").getImage());

		JPanel centerLock = new JPanel();
		centerLock.setPreferredSize(new Dimension(500, 500));
		centerLock.setLayout(new GridBagLayout());
		
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 0;
		
		mazePanel = new JPanel();
		if (mazeRows == mazeCols) {
			mazePanel.setPreferredSize(new Dimension(300, 300));
		}
		else {
			mazePanel.setPreferredSize(new Dimension(mazeCols * 25, mazeRows * 25));
		}
		mazePanel.setLayout(new GridLayout(mazeRows, mazeCols));

		cells = new JPanel[mazeRows][mazeCols];

		for (int i = 0; i < mazeRows; ++i) {
			for (int j = 0; j < mazeCols; ++j) {
				cells[i][j] = new JPanel();
				if (maze[i][j] == 0) {
					cells[i][j].setBackground(Color.BLACK);
				} else {
					cells[i][j].setBackground(Color.WHITE);
				}
				mazePanel.add(cells[i][j]);
			}
		}
		
		cells[sr][sc].add(new JLabel("Start"));
		cells[er][ec].add(new JLabel("End"));
		
		JPanel navigationPanel = new JPanel();
		navigationPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
		
		JLabel fileName = new JLabel(filesArray[0].getName());
		
		JButton backButton = new JButton("<-");
		backButton.setFocusable(false);
		backButton.addActionListener(_ -> {
			
			
			if (timer != null && timer.isRunning()) {
				timer.stop();
			}
			if (currMaze != 0) {
				currMaze -= 1; 
			}
			else {
				currMaze = filesArray.length - 1;
			}
			
			fileName.setText(filesArray[currMaze].getName());
			
			
			int[] startEnd = new int[4]; // format startRow, startCol, endRow, endCol
	        int[][] newMaze = loadMaze(startEnd);

	        int nsr = startEnd[0];
	        int nsc = startEnd[1];
	        int ner = startEnd[2];
	        int nec = startEnd[3];

	        ArrayList<Pos> newPath = dfs(nsr, nsc, ner, nec, newMaze);
	        
	        centerLock.remove(mazePanel);
	        mazePanel = generateMazeGUI(newMaze, nsr, nsc, ner, nec);
	        GridBagConstraints gbc2 = new GridBagConstraints();
	        gbc2.gridx = 0;
	        gbc2.gridy = 0;
	        centerLock.add(mazePanel, gbc2);
	        
			centerLock.revalidate();
			centerLock.repaint();
			
			int[] idx = {0};  // array hack for mutability
			timer = new Timer(300, e -> {
			    if (idx[0] < newPath.size()) {
			        Pos p = newPath.get(idx[0]);
			        cells[p.row][p.col].setBackground(Color.GREEN);
			        idx[0]++;
			    } else {
			        ((Timer)e.getSource()).stop();
			    }
			});
			timer.start();
			

		});
		
		JButton forwardButton = new JButton("->");
		forwardButton.setFocusable(false);
		forwardButton.addActionListener(_ -> {
			
			if (timer != null && timer.isRunning()) {
				timer.stop();
			}
			if (currMaze != filesArray.length - 1) {
				currMaze += 1; 
			}
			else {
				currMaze = 0;
			}
			fileName.setText(filesArray[currMaze].getName());
			
			int[] startEnd = new int[4]; // format startRow, startCol, endRow, endCol
	        int[][] newMaze = loadMaze(startEnd);

	        int nsr = startEnd[0];
	        int nsc = startEnd[1];
	        int ner = startEnd[2];
	        int nec = startEnd[3];

	        ArrayList<Pos> newPath = dfs(nsr, nsc, ner, nec, newMaze);
	        
	        centerLock.remove(mazePanel);
	        mazePanel = generateMazeGUI(newMaze, nsr, nsc, ner, nec);
	        GridBagConstraints gbc2 = new GridBagConstraints();
	        gbc2.gridx = 0;
	        gbc2.gridy = 0;
	        centerLock.add(mazePanel, gbc2);
	        
			centerLock.revalidate();
			centerLock.repaint();
			
			int[] idx = { 0 }; // array hack for mutability
			timer = new Timer(300, e -> {
				if (idx[0] < newPath.size()) {
					Pos p = newPath.get(idx[0]);
					cells[p.row][p.col].setBackground(Color.GREEN);
					idx[0]++;
				} else {
					((Timer) e.getSource()).stop();
				}
			});
			timer.start();
		});
		
		navigationPanel.add(backButton);
		navigationPanel.add(fileName);
		navigationPanel.add(forwardButton);
		

		centerLock.add(mazePanel, gbc);
		gbc.gridy = 1;
		centerLock.add(navigationPanel, gbc);
		frame.add(centerLock);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);

		int[] idx = { 0 };
		timer = new Timer(300, e -> {
			if (idx[0] < path.size()) {
				Pos p = path.get(idx[0]);
				cells[p.row][p.col].setBackground(Color.GREEN);
				idx[0]++;
			} else {
				((Timer) e.getSource()).stop();
			}
		});
		timer.start();
	}
	
	public static JPanel generateMazeGUI(int[][] maze, int sr, int sc, int er, int ec) {
		
		int mazeRows = maze.length;
		int mazeCols = maze[0].length;
		
		JPanel mazePanel = new JPanel();
		if (mazeRows == mazeCols) {
			mazePanel.setPreferredSize(new Dimension(300, 300));
		}
		else {
			mazePanel.setPreferredSize(new Dimension(mazeCols * 50, mazeRows * 50));
		}
		mazePanel.setLayout(new GridLayout(mazeRows, mazeCols));

		cells = new JPanel[mazeRows][mazeCols];

		for (int i = 0; i < mazeRows; ++i) {
			for (int j = 0; j < mazeCols; ++j) {
				cells[i][j] = new JPanel();
				if (maze[i][j] == 0) {
					cells[i][j].setBackground(Color.BLACK);
				} else {
					cells[i][j].setBackground(Color.WHITE);
				}
				mazePanel.add(cells[i][j]);
			}
		}
		
		cells[sr][sc].add(new JLabel("Start"));
		cells[er][ec].add(new JLabel("End"));
		
		return mazePanel;
	}
}
