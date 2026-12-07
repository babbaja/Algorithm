import java.io.*;
import java.util.*;

public class Main {
	static class Rock {
		int c, s, d, a, h, p;
		int x, y, cnt = 0;
		
		public Rock(int c, int s, int d, int a, int h, int p) {
			this.c = c;
			this.s = s;
			this.d = d;
			this.a = a;
			this.h = h;
			this.p = p;
			this.y = c;
		}
	}
	static int n, m, k;
	static Rock[] rocks;
	static int[][] wave;
	static int[][] mude;
	static int[][] mudemap;
	static List<List<int[]>> fly;
	static int[] dx = {-1, 0, 1, 0};
	static int[] dy = {0, -1, 0, 1};
	static boolean isDrop = false;
	static boolean[][] visited;
	static int[][] group;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());

		StringBuilder sb = new StringBuilder();
		int T = Integer.parseInt(st.nextToken());
		for (int t = 0; t < T; t++) {
			st = new StringTokenizer(br.readLine());
			n = Integer.parseInt(st.nextToken());
			m = Integer.parseInt(st.nextToken());
			k = Integer.parseInt(st.nextToken());
			rocks = new Rock[k];
			mude = new int[n][m];
			fly = new LinkedList<>();
			
			int last = 0;
			for (int i = 0; i < k; i++) {
				st = new StringTokenizer(br.readLine());
				int c = Integer.parseInt(st.nextToken());
				int s = Integer.parseInt(st.nextToken());
				int d = Integer.parseInt(st.nextToken());
				int a = Integer.parseInt(st.nextToken());
				int h = Integer.parseInt(st.nextToken());
				int p = Integer.parseInt(st.nextToken());
				
				Rock r = new Rock(c, s, d, a, h, p);
				rocks[i] = r;
				last = Math.max(last, s + (p - 1) * d + h - 1);
			}
			last = Math.min(last, 50);
			fly = new LinkedList<>();
			for (int i = 0; i <= last; i++) fly.add(new LinkedList<>());
			for (Rock r : rocks) {
			    for (int j = 0; j < r.p; j++) {
			        int time = r.s + j * r.d + r.h - 1;
			        if (time <= last) {
			            fly.get(time).add(new int[] {n - r.h, r.c, r.a});
			        }
			    }
			}
			
			sb.append("#" + (t + 1) + " ");
			for (int turn = 1; turn <= last; turn++) {
				wave = new int[n][m];
				mudemap = new int[n][m];
				
				drop(turn);
				if (isDrop) sb.append(calcul() + " ");
				else sb.append(0 + " ");
				mudedown();
				clean();
				mudeset();
				isDrop = false;
			}
			if (t + 1 != T) sb.append('\n');
		}
		System.out.println(sb.toString());
	}
	
	static void drop(int turn) {
		for (int[] r : fly.get(turn)) {
			spread(r[0], r[1], r[2] * 3);
			isDrop = true;
		}
	}
	
	static void spread(int x, int y, int v) {
		Queue<int[]> q = new LinkedList<>();
		visited = new boolean[n][m];
		visited[x][y] = true; 
		q.offer(new int[] {x, y, 0});
		
		while (!q.isEmpty()) {
			int[] cur = q.poll();
			if (v - cur[2] * 5 <= 0) continue;
			wave[cur[0]][cur[1]] += v - (cur[2] * 5);
			
			for (int i = 0; i < 4; i++) {
				int nx = cur[0] + dx[i];
				int ny = cur[1] + dy[i];

				if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
				if (visited[nx][ny]) continue;
				visited[nx][ny] = true;
				q.offer(new int[] {nx, ny, cur[2] + 1});
			}
		}
	}
	
	static int calcul() {
		int score = 0;
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				score += Math.max(0, wave[i][j] - mude[i][j]);
			}
		}
		return score;
	}
	
	static void mudedown() {
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mude[i][j] <= 0) continue;
				for (int s = 0; s < 4; s++) {
					int nx = i + dx[s];
					int ny = j + dy[s];

					if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
					mudemap[nx][ny] += 1;
				}
			}
			
			
		}
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mude[i][j] == 0) continue;
				
				if (mudemap[i][j] == 4) mude[i][j] -= 1;
				else mude[i][j] -= 2;
				
				if (mude[i][j] < 0) mude[i][j] = 0;
			}
		}
	}
	
	static void clean() {
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m - 1; j++) {
				mude[i][j] = mude[i][j + 1];
			}
			mude[i][m - 1] = 0;
		}
	}
	
	static void mudeset() {
		visited = new boolean[n][m];
		group = new int[n][m];
		
		int cnt = 1;
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (wave[i][j] > 0 && group[i][j] == 0 && !visited[i][j]) dfs(i, j, cnt++);
			}
		}
		
		int[] sum = new int[cnt];
		int[] count = new int[cnt];
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (group[i][j] == 0) continue;
				
				sum[group[i][j]] += wave[i][j];
				count[group[i][j]] += 1;
			}
		}
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (group[i][j] == 0) continue;
				
				mude[i][j] += sum[group[i][j]] / count[group[i][j]];
			}
		}
	}
	
	static void dfs(int x, int y, int g) {
		visited[x][y] = true;
		group[x][y] = g;
		
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
			if (visited[nx][ny] || wave[nx][ny] == 0) continue;
			dfs(nx, ny, g);
		}
		
	}
}
