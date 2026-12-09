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
	static List<List<int[]>> fly;
	static Rock[] rocks;
	static int[][] wave;
	static int[][] mud;
	static int[] dx = {-1, 0, 1, 0};
	static int[] dy = {0, -1, 0, 1};
	static boolean[][] visited;
	static boolean isDrop;
	static int[][] mudmap;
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
			fly = new ArrayList<>();
			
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
				last = Math.max(last, s + (d * (p - 1)) + h - 1);
			}
			last = Math.min(last, 50);
			for (int i = 0; i <= last; i++) fly.add(new ArrayList<>());
			
			for (Rock r : rocks) {
				for (int i = 0; i < r.p; i++) {
					int time = r.s + (i * r.d) + r.h - 1;
					if (time <= last) fly.get(time).add(new int[] {n - r.h, r.c, r.a});
				}
			}

			mud = new int[n][m];
			sb.append('#').append(t + 1).append(' ');
			for (int turn = 1; turn <= last; turn++) {
				wave = new int[n][m];
				isDrop = false;
				
				visited = new boolean[n][m];
				drop(turn);
				if (!isDrop) sb.append(0).append(' ');
				else sb.append(calcul()).append(' ');
				mudDown();
				clean();
				dirt();
			}
			sb.append('\n');
		}
		System.out.println(sb);
	}
	
	static void dirt() {
		mudmap = new int[n][m];
		visited = new boolean[n][m];
		int cnt = 1;
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (wave[i][j] > 0 && mudmap[i][j] == 0 && !visited[i][j]) group(i, j, cnt++);
			}
		}
		
		int[] gcnt = new int[cnt];
		int[] gsum = new int[cnt];
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mudmap[i][j] == 0) continue;
				
				gcnt[mudmap[i][j]] += 1;
				gsum[mudmap[i][j]] += wave[i][j];
			}
		}
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mudmap[i][j] == 0) continue;
				
				mud[i][j] += gsum[mudmap[i][j]] / gcnt[mudmap[i][j]];
			}
		}
	}
	
	static void group(int x, int y, int g) {
		visited[x][y] = true;
		mudmap[x][y] = g;
		
		for (int i = 0; i < 4; i++) {
			int nx = x + dx[i];
			int ny = y + dy[i];
			
			if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
			if (visited[nx][ny] || wave[nx][ny] == 0) continue;
			group(nx, ny, g);
		}
	}
	
	static void clean() {
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m - 1; j++) {
				mud[i][j] = mud[i][j + 1];
			}
			mud[i][m - 1] = 0;
		}
	}
	
	static void mudDown() {
		mudmap = new int[n][m];
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < m; j++) {
				if (mud[i][j] <= 0) continue;
				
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
				if (mud[i][j] <= 0) continue;
				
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
				score += Math.max(0,  wave[i][j] - mud[i][j]);
			}
		}
		return score;
	}
	
	static void drop(int turn) {
		for (int[] cur : fly.get(turn)) {
			spread(cur[0], cur[1], cur[2] * 3);
			isDrop = true;
		}
	}
	
	static void spread(int x, int y, int v) {
	    for (int i = 0; i < n; i++) {
	        for (int j = 0; j < m; j++) {
	            int distance = Math.abs(i - x) + Math.abs(j - y);
	            wave[i][j] += Math.max(0, v - 5 * distance);
	        }
	    }
	}
}
