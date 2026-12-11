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
	static long score = 0;
	static int[] holecount = new int[3000];
	static int[] sparecount = new int[3000];
	static int[] dx = {-1, 0, 1, 0};
	static int[] dy = {0, 1, 0, -1};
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
				Puzzle p = new Puzzle(u, r, d, l);
				map[x][y] = p;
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
				sparecount[type]++;
				score += holecount[type];
			}
			else {
				System.out.println(score);
			}
		}
	}
	
	static void holeCheck(int x, int y, int v) {
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= n) continue;
			
			if (v == -1 && map[nx][ny] == null && hole[nx][ny] == 4) removeHole(nx, ny);
			hole[nx][ny] += v;
			if (v == 1 && map[nx][ny] == null && hole[nx][ny] == 4) addHole(nx, ny);
		}
	}
	
	static void addHole(int x, int y) {
		int type = getHoleType(x, y);
		holecount[type] += 1;
		score += sparecount[type];
	}
	
	static void removeHole(int x, int y) {
		int type = getHoleType(x, y);
		holecount[type] -= 1;
		score -= sparecount[type];
	}
	
	static int getHoleType(int x, int y) {
		int[] tmp = new int[4];
		
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= n) tmp[i] = 1;
			else {
				Puzzle p = map[nx][ny];
				
				if (i == 0) tmp[i] = p.d;
				else if (i == 1) tmp[i] = p.l;
				else if (i == 2) tmp[i] = p.u;
				else tmp[i] = p.r;
			}
			
			if (tmp[i] == 0) tmp[i] = 2;
			else if (tmp[i] == 2) tmp[i] = 0;
		}
		return getType(tmp);
	}
	
	static int getType(int[] p) {
		int type = 0;
		
		for (int i = 0; i < 4; i++) {
			int cur = 0;
			cur += p[i % 4] * 1000;
			cur += p[(i + 1) % 4] * 100;
			cur += p[(i + 2) % 4] * 10;
			cur += p[(i + 3) % 4];
			
			type = Math.max(type, cur);
		}
		return type;
	}
}
