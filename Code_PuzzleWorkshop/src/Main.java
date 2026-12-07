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
	static int[] dx = {-1, 0, 1, 0};
	static int[] dy = {0, 1, 0, -1};
	static int[] sparecnt = new int[3000];
	static int[] holecnt = new int[3000];
	static long result = 0;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());
		
		int Q = Integer.parseInt(st.nextToken());
		for (int q = 0; q < Q; q++) {
			st = new StringTokenizer(br.readLine());
			int comm = Integer.parseInt(st.nextToken());
			
			if (comm == 100) {
				n = Integer.parseInt(st.nextToken());
				hole = new int[n][n];
				map = new Puzzle[n][n];
				for (int i = 0; i < n; i++) {
					for (int j = 0; j < n; j++) {
						if (i == 0) hole[i][j]++;
						if (j == 0) hole[i][j]++;
						if (i == n - 1) hole[i][j]++;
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
                result += holecnt[type];
                sparecnt[type]++;
			}
			else {
				System.out.println(result);
			}
		}
	}
	
	static int getType(int[] s) {
		int max = 3000;
		
		for (int i = 0; i < 4; i++) {
			int num = 0;
			for (int j = 0; j < 4; j++) {
				num = num * 10 + s[(i + j) % 4];
			}
			max = Math.min(num, max);
		}
		return max;
	}
	
	static int getHoleType(int x, int y) {
		int[] tmp = new int[4];
		
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= n) tmp[i] = 1;
			else tmp[i] = shape(nx, ny, (i + 2) % 4);
		}
		return getType(tmp);
	}
	
	static void removeHole(int x, int y) {
		int type = getHoleType(x, y);
		holecnt[type]--;
		result -= sparecnt[type];
	}
	
	static void addHole(int x, int y) {
		int type = getHoleType(x, y);
		holecnt[type]++;
		result += sparecnt[type];
	}
	
	static void holeCheck(int x, int y, int idx) {
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= n) continue;
			if (hole[nx][ny] == 4 && idx == -1 && map[nx][ny] == null) removeHole(nx, ny); 
			hole[nx][ny] += idx;
			if (hole[nx][ny] == 4 && idx == 1 && map[nx][ny] == null) addHole(nx, ny); 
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
