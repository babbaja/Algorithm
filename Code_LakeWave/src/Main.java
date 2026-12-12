import java.io.*;
import java.util.*;

public class Main {
	static class Rock {
		int c, s, d, a, h, p;
		
		public Rock(int c, int s, int d, int a, int h, int p) {
			this.c = c;
			this.s = s;
			this.d = d;
			this.a = a;
			this.h = h;
			this.p = p;
		}
	}
	static int n, m, k;
	static int[][] map;
	static int[][] wave;
	static int[][] mud;
	static Rock[] rocks;
	static List<List<int[]>> fly;
	static int[] dx = {-1, 0, 1, 0};
	static int[] dy = {0, -1, 0, 1};
	static boolean isDrop;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());
		
		int T = Integer.parseInt(st.nextToken());
		
		StringBuilder sb = new StringBuilder();
		for (int t = 0; t < T; t++) {
			st = new StringTokenizer(br.readLine());
			n = Integer.parseInt(st.nextToken());
			m = Integer.parseInt(st.nextToken());
			k = Integer.parseInt(st.nextToken());
			
			rocks = new Rock[k];
			int last = 0;
			for (int i = 0; i < k; i++) {
				st = new StringTokenizer(br.readLine());
				int c = Integer.parseInt(st.nextToken());
				int s = Integer.parseInt(st.nextToken());
				int d = Integer.parseInt(st.nextToken());
				int a = Integer.parseInt(st.nextToken());
				int h = Integer.parseInt(st.nextToken());
				int p = Integer.parseInt(st.nextToken());
				
				Rock r = new Rock(c, s, d, a, h, p);;
				rocks[i] = r;
				int turn = s + (p - 1) * d + h - 1;
				last = Math.max(last, turn);
			}
			last = Math.min(50, last);
			fly = new ArrayList<>();
			for (int i = 0; i <= last; i++) fly.add(new ArrayList<>());
			
			for (Rock r : rocks) {
				for (int i = 0; i < r.p; i++) {
					int turn = r.s + i * r.d + r.h - 1;
					if (turn <= last) {
					    fly.get(turn).add(new int[] {n - r.h, r.c, r.a});
					}
				}
			}

			mud = new int[n][m];
			sb.append('#').append(t + 1).append(' ');
			for (int turn = 1; turn <= last; turn++) {
				wave = new int[n][m];
				map = new int[n][m];
				isDrop = false;
				dropRock(turn);
				if (!isDrop) sb.append(0).append(' ');
				else sb.append(calcul()).append(' ');
				mudDown();
				clear();
				dirt();
			}
			sb.append('\n');
		}
		System.out.println(sb);
	}
	
	static void dirt() {
		int g = 1;
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (wave[i][j] == 0 || map[i][j] != 0) continue;
				group(i, j, g++);
			}
		}
		
		int[] gcount = new int[g];
		int[] gsum = new int[g];
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (map[i][j] == 0) continue;
				
				gcount[map[i][j]]++;
				gsum[map[i][j]] += wave[i][j];
			}
		}
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (map[i][j] == 0) continue;
				
				mud[i][j] += gsum[map[i][j]] / gcount[map[i][j]];
			}
		}
	}
	
	static void group(int x, int y, int g) {
		map[x][y] = g;
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
			if (wave[nx][ny] == 0 || map[nx][ny] != 0) continue;
			
			group(nx, ny, g);
		}
	}
	
	static void clear() {
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m - 1; j++) {
				mud[i][j] = mud[i][j + 1];
			}
			mud[i][m - 1] = 0;
		}
	}
	
	static void mudDown() {
		int[][] mudmap = new int[n][m];
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mud[i][j] == 0) continue;
				
				for (int s = 0; s < 4; s++) {
					int nx = i + dx[s];
					int ny = j + dy[s];
					
					if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
					mudmap[nx][ny]++;
				}
			}
		}
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mudmap[i][j] == 4) mud[i][j] -= 1;
				else mud[i][j] -= 2;
			
				if (mud[i][j] < 0) mud[i][j] = 0;
			}
		}
	}
	
	static int calcul() {
		int score = 0;
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				score += Math.max(0, wave[i][j] - mud[i][j]);
			}
		}
		return score;
	}
	
	static void dropRock(int turn) {
		for (int[] s : fly.get(turn)) {
			spread(s[0], s[1], s[2]);
			isDrop = true;
		}
	}
	
	static void spread(int x, int y, int v) {
		Queue<int[]> q = new LinkedList<>();
		boolean[][] visited = new boolean[n][m];
		q.offer(new int[] {x, y, v * 3 - 5});
		visited[x][y] = true;
		wave[x][y] += v * 3;
		
		while (!q.isEmpty()) {
			int[] cur = q.poll();
			if (cur[2] <= 0) continue;
			
			for (int i = 0; i < 4; i++)  {
				int nx = cur[0] + dx[i];
				int ny = cur[1] + dy[i];
				
				if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
				if (visited[nx][ny]) continue;
				
				visited[nx][ny] = true;
				wave[nx][ny] += cur[2];
				q.offer(new int[] {nx, ny, cur[2] - 5});
			}
		}
	}
}
