import java.io.*;
import java.util.*;

public class Main {
	static class Puzzle {
		int u, r, d, l;
	
		public Puzzle(int u, int r, int d, int l) {
			this.u = u;
			this.r = r;
			this.d = d;
			this.l = l;
		}
	}
	static int n;
	static Puzzle[][] map;
	static int[][] hole;
	static List<Puzzle> spare;
	static int[] dx = {-1, 0, 1, 0};
	static int[] dy = {0, 1, 0, -1};
	static int[] holeCount = new int[81];
	static int[] spareCount = new int[81];
	static long result = 0;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());
		
		int Q = Integer.parseInt(st.nextToken());
		spare = new LinkedList<>();
		for (int q = 0; q < Q; q++) {
			st = new StringTokenizer(br.readLine());
			int comm = Integer.parseInt(st.nextToken());
			
			if (comm == 100) {
				n = Integer.parseInt(st.nextToken());
				map = new Puzzle[n][n];
				hole = new int[n][n];
				for (int i = 0; i < n; i++) {
					for (int j = 0; j < n; j++) {
						if (i == 0) hole[i][j]++;
						if (i == n - 1) hole[i][j]++;
						if (j == 0) hole[i][j]++;
						if (j == n - 1) hole[i][j]++;
					}
				}
			}
			else if (comm == 200) {
				int x = Integer.parseInt(st.nextToken()) - 1;
				int y = Integer.parseInt(st.nextToken()) - 1;
				int u = Integer.parseInt(st.nextToken());
				int r = Integer.parseInt(st.nextToken());
				int d = Integer.parseInt(st.nextToken());
				int l = Integer.parseInt(st.nextToken());
				if (hole[x][y] == 4) removeHole(x, y);
				map[x][y] = new Puzzle(u, r, d, l);
				holeCheck(x, y, 1);
			}
			else if (comm == 300) {
				int x = Integer.parseInt(st.nextToken()) - 1;
				int y = Integer.parseInt(st.nextToken()) - 1;
				holeCheck(x, y, -1);
				map[x][y] = null;
				if (hole[x][y] == 4) addHole(x, y);
			}
			else if (comm == 400) {
				int u = Integer.parseInt(st.nextToken());
				int r = Integer.parseInt(st.nextToken());
				int d = Integer.parseInt(st.nextToken());
				int l = Integer.parseInt(st.nextToken());
				int type = getType(new int[] {u, r, d, l});
				result += holeCount[type];
				spareCount[type]++;
			}
			else {
				System.out.println(result);
			}
		}
	}
	
	static int getType(int[] sides) {
	    int best = 81;

	    for (int shift = 0; shift < 4; shift++) {
	        int code = 0;
	        for (int d = 0; d < 4; d++) {
	            code = code * 3 + sides[(d + shift) % 4];
	        }
	        best = Math.min(best, code);
	    }
	    return best;
	}

	static int getHoleType(int x, int y) {
	    int[] needed = new int[4];

	    for (int d = 0; d < 4; d++) {
	        int nx = x + dx[d];
	        int ny = y + dy[d];

	        if (nx < 0 || ny < 0 || nx >= n || ny >= n) {
	            needed[d] = 1; 
	        } 
	        else {
	            needed[d] = shape(nx, ny, (d + 2) % 4);
	        }
	    }
	    return getType(needed);
	}

	static void addHole(int x, int y) {
	    int type = getHoleType(x, y);
	    holeCount[type]++;
	    result += spareCount[type];
	}

	static void removeHole(int x, int y) {
	    int type = getHoleType(x, y);
	    holeCount[type]--;
	    result -= spareCount[type];
	}
	
	static void sparecal(int i, int j) {
		for (Puzzle p : spare) {
			if (map[i][j] != null) continue;
			if (hole[i][j] != 4) continue;
			
			int[] hole = new int[4];
			Arrays.fill(hole, -1);
			
			int ux = i + dx[0];
			int uy = j + dy[0];
			if (ux < 0) hole[0] = 1;
			else hole[0] = shape(ux, uy, 2);
			
			int rx = i + dx[1];
			int ry = j + dy[1];
			if (ry >= n) hole[1] = 1;
			else hole[1] = shape(rx, ry, 3);
			
			int dr = i + dx[2];
			int dc = j + dy[2];
			if (dr >= n) hole[2] = 1;
			else hole[2] = shape(dr, dc, 0);
			
			int lx = i + dx[3];
			int ly = j + dy[3];
			if (ly < 0) hole[3] = 1;
			else hole[3] = shape(lx, ly, 1);
			
			if (possible(p, hole) == 1) {
				result += 1;
			}
		}
	}
	
	static int possible(Puzzle p, int[] hole) {
		int[] cur = new int[4];
		cur[0] = p.u;
		cur[1] = p.r;
		cur[2] = p.d;
		cur[3] = p.l;
		
		for (int t = 0; t < 4; t++) {
			int u = cur[(0 + t) % 4];
			int r = cur[(1 + t) % 4];
			int d = cur[(2 + t) % 4];
			int l = cur[(3 + t) % 4];
			
			if (u == hole[0] && r == hole[1] && d == hole[2] && l == hole[3]) return 1;
		}
		
		return 0;
	}
	
	static void holeCheck(int x, int y, int v) {
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= n) continue;
			
			if (v == -1 && map[nx][ny] == null && hole[nx][ny] == 4) removeHole(nx, ny);
	        hole[nx][ny] += v;
	        if (v == 1 && map[nx][ny] == null && hole[nx][ny] == 4)  addHole(nx, ny);
		}
	}
	
	static int shape(int x, int y, int idx) {
		Puzzle p = map[x][y];
		
		int cur = -1;
		if (idx == 0) cur = p.u;
		else if (idx == 1) cur = p.r;
		else if (idx == 2) cur = p.d;
		else cur = p.l;
		
		if (cur == 0) cur = 2;
		else if (cur == 2) cur = 0;
		
		return cur;
	}
}
