import java.io.*;
import java.util.*;

public class Main {
	static class Box {
		int num, t, cur, w;
		boolean onBelt = false;
		boolean isBroken = false;
		int turn = 0;
		int result;
		
		public Box(int num, int t, int cur, int w) {
			this.num = num;
			this.t = t;
			this.cur = cur;
			this.w = w;
		}
	}
	static int n, b;
	static int[][] map;
	static Box[] boxes;
	static int[] dx = {0, 1, 0, -1, 0};
	static int[] dy = {0, 0, -1, 0, 1};
	static int[] board;
	static int[] target, winner, memo;
	static boolean[] moved;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());
		
		n = Integer.parseInt(st.nextToken());
		map = new int[n][n];
		board = new int[n * n];
		for (int i = 0; i < n; i++) {
			st = new StringTokenizer(br.readLine());
			for (int j = 0; j < n; j++) {
				map[i][j] = Integer.parseInt(st.nextToken());
			}
		}
		
		st = new StringTokenizer(br.readLine());
		b = Integer.parseInt(st.nextToken());
		boxes = new Box[b + 1];
		for (int i = 1; i <= b; i++) {
			st = new StringTokenizer(br.readLine());
			int t = Integer.parseInt(st.nextToken());
			int r = Integer.parseInt(st.nextToken()) - 1;
			int c = Integer.parseInt(st.nextToken()) - 1;
			int w = Integer.parseInt(st.nextToken());
			int num = r * n + c;
			Box box = new Box(i, t, num, w);
			boxes[i] = box;
		}
		
		int T = 1;
		while (T <= 200) {
			move();
			updown(T);
			start(T);
			
			T++;
		}
		
		for (int i = 1; i <= b; i++) {
			System.out.print(boxes[i].result + " ");
		}
	}
	
	static void start(int T) {
		int[] tmp = new int[n * n];
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (b.onBelt) continue;
			if (b.result != 0) continue;
			if (b.t > T) continue;
			
			int s = b.cur;
			if (board[s] != 0) continue;
			
			if (tmp[s] == 0) tmp[s] = b.num;
			else {
				Box prev = boxes[tmp[s]];
				if (prev.t > b.t) tmp[s] = b.num;
			}
			
		}
		
		for (int i = 0; i < n * n; i++) {
			if (tmp[i] == 0) continue;
			
			Box b = boxes[tmp[i]];
			
			b.onBelt = true;
			b.turn = 0;
			board[i] = b.num;
		}
		
	}
	
	static void updown(int T) {
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (!b.onBelt) continue;
			int r = b.cur / n;
			int c = b.cur % n;
			
			if (map[r][c] == 9) {
				if (b.isBroken) b.result = -T;
				else b.result = T;
				
				board[b.cur] = 0;
				b.onBelt = false;
			}
			else {
				if (b.turn >= 3) b.isBroken = true;
			}
		}
	}
	
	static void move() {
		target = new int[b + 1];
		winner = new int[n * n];
		memo = new int[b + 1];
		moved = new boolean[b + 1];
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (!b.onBelt) continue;
			
			int r = b.cur / n;
			int c = b.cur % n;
			int d = map[r][c];
			
			int nx = r + dx[d];
			int ny = c + dy[d];
			
			int next = nx * n + ny;
			
			target[i] = next;
			
			if (winner[next] != 0) {
				Box tmp = boxes[winner[next]];
				if (b.w > tmp.w) winner[next] = b.num;
				else if (b.w == tmp.w && b.num < tmp.num) winner[next] = b.num;
			}
			else winner[next] = b.num;
 		}

		 for (int i = 1; i <= b; i++) {
            if (boxes[i].onBelt) {
                moved[i] = canMove(i);
            }
        }
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (!b.onBelt) continue;
			
			int next = target[i];
			if (winner[next] == b.num && moved[i]) {
				board[b.cur] = 0;
			}
		}
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (!b.onBelt) continue;
			
			int next = target[i];
			if (winner[next] == b.num && moved[i]) {
				board[next] = b.num;
				b.cur = next;
				b.turn = 0;
			}
			else b.turn++;
		}		
	}

	
	static boolean canMove(int num) {
	    int next = target[num];

	    if (winner[next] != num) return false;

	    int front = board[next];
	    if (front == 0) return true;

	    return canMove(front);
	}
}
