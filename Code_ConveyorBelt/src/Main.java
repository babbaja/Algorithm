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
    static int n;
    static int b;
    static int cnt;
    static int[][] map;
    static int[] board;
    static Box[] boxes;
    static int[] target;
    static int[] winner;
    static int[] memo;
    static boolean[] moved;
    static int[] dx = {0, 1, 0, -1, 0};
    static int[] dy = {0, 0, -1, 0, 1};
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
            unloadAndBreak(T);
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
        Arrays.fill(winner, 0);
        Arrays.fill(memo, -1);
        Arrays.fill(moved, false);

        for (int id = 1; id <= b; id++) {
            Box box = boxes[id];

            if (!box.onBelt) continue;

            int x = box.pos / n;
            int y = box.pos % n;

            int direction = map[x][y];
            int nx = x + dx[direction];
            int ny = y + dy[direction];
            int next = nx * n + ny;

            target[id] = next;

            int previous = winner[next];

            if (previous == 0 || box.weight > boxes[previous].weight
                    || (box.weight == boxes[previous].weight && id < previous)) {
                winner[next] = id;
            }
        }

        for (int id = 1; id <= b; id++) {
            if (boxes[id].onBelt) {
                moved[id] = canMove(id);
            }
        }

        for (int id = 1; id <= b; id++) {
            Box box = boxes[id];

            if (box.onBelt && moved[id]) {
                board[box.pos] = 0;
            }
        }

        for (int id = 1; id <= b; id++) {
            Box box = boxes[id];

            if (!box.onBelt) continue;

            if (moved[id]) {
                box.pos = target[id];
                box.stopCount = 0;

                board[box.pos] = id;
            } 
            else {
                box.stopCount++;
            }
        }
    }

    static boolean canMove(int id) {
        if (memo[id] != -1) return memo[id] == 1;

        int next = target[id];

        if (winner[next] != id) {
            memo[id] = 0;
            return false;
        }

        int front = board[next];

        if (front == 0) {
            memo[id] = 1;
            return true;
        }

        memo[id] = canMove(front) ? 1 : 0;

        return memo[id] == 1;
    }

    static void unloadAndBreak(int turn) {
        for (int id = 1; id <= b; id++) {
            Box box = boxes[id];

            if (!box.onBelt) continue;

            int x = box.pos / n;
            int y = box.pos % n;

            if (map[x][y] == 9) {
                board[box.pos] = 0;
                box.onBelt = false;

                if (box.broken) box.result = -turn;
                else box.result = turn;

                cnt++;
            }
        }

        for (int id = 1; id <= b; id++) {
            Box box = boxes[id];

            if (box.onBelt && box.stopCount >= 3) box.broken = true;
        }
    }

    static void insert(int turn) {
        int[] selected = new int[n * n];

        for (int id = 1; id <= b; id++) {
            Box box = boxes[id];

            if (box.onBelt) continue;
            if (box.result != 0) continue;
            if (box.inputTurn > turn) continue;

            int cell = box.start;
            if (board[cell] != 0) continue;

            int previous = selected[cell];
            if (previous == 0 || box.inputTurn < boxes[previous].inputTurn 
            		|| (box.inputTurn == boxes[previous].inputTurn && id < previous)) {
                selected[cell] = id;
            }
        }

        for (int cell = 0; cell < n * n; cell++) {
            int id = selected[cell];

            if (id == 0) continue;
            Box box = boxes[id];

            box.onBelt = true;
            box.pos = cell;
            box.stopCount = 0;

            board[cell] = id;
        }
    }
}