import java.io.*;
import java.util.*;

public class Main {
	static int n;
	static int[] weight;
	static int[] value;
	static int[] prefix;
	static int[] sale;
	static boolean[] sold;
	static int cnt = 0;
	static int[] count;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());
		
		weight = new int[1100];
		value = new int[1100];
		value = new int[1101];
		sold = new boolean[1100];
		count = new int[3001];
		prefix = new int[3001];
		int Q = Integer.parseInt(st.nextToken());
		for (int q = 0; q < Q; q++) {
			st = new StringTokenizer(br.readLine());
			int comm = Integer.parseInt(st.nextToken());
			
			if (comm == 1) {
				n = Integer.parseInt(st.nextToken());
				
				for (int i = 0; i < n; i++) {
					weight[i] = Integer.parseInt(st.nextToken());
					value[i] = Integer.parseInt(st.nextToken());
					count[weight[i]]++;
				}
			}
			else if (comm == 2) {
				weight[n] = Integer.parseInt(st.nextToken());
				value[n] = Integer.parseInt(st.nextToken());
				count[weight[n]]++;
				n++;
			}
			else if (comm == 3) {
				int idx = Integer.parseInt(st.nextToken()) - 1;
				if (idx < 0 || idx >= n || sold[idx]) System.out.println(-1);
				else {
					sold[idx] = true;
				    count[weight[idx]]--;
					System.out.println(value[idx]);
				}
				cnt++;
			}
			else if (comm == 4) {
				int W = Integer.parseInt(st.nextToken());
				
				int[][] dp = new int[n + 1][W + 1];
				for (int i = 0; i < n; i++) {
					int w = weight[i];
					
					for (int j = 0; j <= W; j++) {
						if (sold[i] || w > j) {
				            dp[i + 1][j] = dp[i][j];
				            continue;
				        }

				        dp[i + 1][j] = Math.max(dp[i][j], dp[i][j - w] + value[i]);
					}
				}
				System.out.println(dp[n][W]);
			}
			else {
				int D = Integer.parseInt(st.nextToken());
				prefix[0] = 0;
				for (int w = 1; w <= 3000; w++) {
				    prefix[w] = prefix[w - 1] + count[w];
				}

				long answer = 0;
				for (int w = 1; w <= 3000; w++) {
				    int lower = prefix[w - 1] - prefix[Math.max(0, w - D - 1)];

				    answer += (long) count[w] * lower;
				    answer += (long) count[w] * (count[w] - 1) / 2;
				}

				System.out.println(answer);
			}
		}
	}
}
