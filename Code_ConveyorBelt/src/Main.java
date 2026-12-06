import java.io.*;
import java.util.*;

public class Main {
	static class Box {
        int id;
        int inputTurn;
        int start;
        int weight;
        int pos;
        int stopCount;
        boolean onBelt;
        boolean broken;
        int result;

        public Box(int id, int inputTurn, int start, int weight) {
            this.id = id;
            this.inputTurn = inputTurn;
            this.start = start;
            this.weight = weight;
            this.pos = start;
        }
    }
	static int n, b;
	static int cnt = 0;
	static int[] dx = {0, 1, 0, -1, 0};
	static int[] dy = {0, 0, -1, 0, 1};
	static int[][] map;
	static Box[] boxes;
	static int[] board;
	static int[] target;
	static int[] memo;
	static int[] winner;
	static boolean[] moved;
	public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        n = Integer.parseInt(br.readLine());

        map = new int[n][n];
        board = new int[n * n];

        for (int i = 0; i < n; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            for (int j = 0; j < n; j++) {
                map[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        b = Integer.parseInt(br.readLine());
        boxes = new Box[b + 1];

        for (int id = 1; id <= b; id++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            int t = Integer.parseInt(st.nextToken());
            int r = Integer.parseInt(st.nextToken()) - 1;
            int c = Integer.parseInt(st.nextToken()) - 1;
            int w = Integer.parseInt(st.nextToken());

            int start = r * n + c;
            boxes[id] = new Box(id, t, start, w);
        }

        target = new int[b + 1];
        winner = new int[n * n];
        memo = new int[b + 1];
        moved = new boolean[b + 1];

        for (int T = 1; T <= 200 && cnt < b; T++) {
            move();
            loadAndBreak(T);
            insert(T);
        }

        StringBuilder sb = new StringBuilder(); 
        for (int id = 1; id <= b; id++) {
            if (id > 1) sb.append(' ');

            sb.append(boxes[id].result);
        }

        System.out.println(sb);
    }
	
	static void move() {
		Arrays.fill(target, -1);
		Arrays.fill(winner, -1);
		Arrays.fill(memo, -1);
		Arrays.fill(moved, false);
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (!b.onBelt) continue;
			
			int x = b.pos / n;
			int y = b.pos % n;
			int d = map[x][y];
			
			int nx = x + dx[d];
			int ny = y + dy[d];
			int num = nx * n + ny;
			
			target[b.id] = num;
			
			if (winner[num] != -1) {
				if (b.weight > boxes[winner[num]].weight) winner[num] = b.id;
				else if (b.weight == boxes[winner[num]].weight && b.id < winner[num]) winner[num] = b.id;
			}
			else winner[num] = b.id;
		}
		
		for (int i = 1; i <= b; i++) {
			if (boxes[i].onBelt) {
				moved[i] = canMove(i);
			}
		}
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (b.onBelt && moved[i]) board[b.pos] = 0;
		}
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (!b.onBelt) continue;
			
			if (moved[i]) {
				b.pos = target[i];
				b.stopCount = 0;
				board[b.pos] = b.id;
			}
			else b.stopCount++;
		}
	}
	
	static boolean canMove(int num) {
		if (memo[num] != -1) return memo[num] == 1;
		
		int next = target[num];
		
		if (winner[next] != num) {
			memo[num] = 0;
			return false;
		}
		
		int front = board[next];
		if (front == 0) {
			memo[num] = 1;
			return true;
		} 
		
		memo[num] = canMove(front) ? 1 : 0;
		return memo[num] == 1;
	}
	
	static void loadAndBreak(int t) {
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			
			if (!b.onBelt) continue;
			
			int x = b.pos / n;
			int y = b.pos % n;
			if (map[x][y] == 9) {
				board[b.pos] = 0;
				b.onBelt = false;
				
				if (b.broken) b.result = t * -1;
				else b.result = t;
			
				cnt++;
			}
		}
		
		for (int i = 1; i <= b; i++) {
			if (boxes[i].onBelt && boxes[i].stopCount >= 3) boxes[i].broken = true;
		}
	}
	
	static void insert(int t) {
		int[] tmp = new int[n * n];
		
		for (int i = 1; i <= b; i++) {
			Box b = boxes[i];
			if (b.onBelt || b.result != 0) continue;
			if (b.inputTurn > t) continue;
			
			int cur = b.start;
			if (board[cur] != 0) continue;
			
			int num = tmp[cur];
			if (num == 0 || b.inputTurn < boxes[num].inputTurn) tmp[cur] = i;
		}
		
		for (int cell = 0; cell < n * n; cell++) {
            int id = tmp[cell];

            if (id == 0) continue;
            Box box = boxes[id];

            box.onBelt = true;
            box.pos = cell;
            box.stopCount = 0;

            board[cell] = id;
        }
	}
}
