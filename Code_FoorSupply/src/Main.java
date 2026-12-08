import java.io.*;
import java.util.*;

public class Main {
	static int n;
	static long[] arr;
	static long[] prefix;
	static long v = 0;
	public static void main(String[] args) throws IOException{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = new StringTokenizer(br.readLine());
		
		StringBuilder sb = new StringBuilder();
		int Q = Integer.parseInt(st.nextToken());
		for (int q = 0; q < Q; q++) {
			st = new StringTokenizer(br.readLine());
			int comm = Integer.parseInt(st.nextToken());
			
			if (comm == 100) {
				n = Integer.parseInt(st.nextToken());
				arr = new long[n + 1000];
				prefix = new long[n + 1001];
				
				for (int i = 0; i < n; i++) arr[i] = Long.parseLong(st.nextToken());
				Arrays.sort(arr, 0, n);
				sumPrefix();
			}
			else if (comm == 200) {
				long num = Long.parseLong(st.nextToken());
				for (int i = 0; i < n; i++) arr[i] += v;
				v = 0;
				
				int pos = 0;
				while (pos < n && arr[pos] < num) {
				    pos++;
				}

				long[] tmp = new long[n + 1];

				for (int i = 0; i < pos; i++) tmp[i] = arr[i];
				tmp[pos] = num;
				for (int i = pos; i < n; i++) tmp[i + 1] = arr[i];

				arr = tmp;
				n++;
				sumPrefix();
			}
			else if (comm == 300) {
				int p = Integer.parseInt(st.nextToken());
				v += p;
			}
			else {
				long p = Long.parseLong(st.nextToken());
                sb.append(winter(p)).append('\n');
			}
		}
		System.out.println(sb.toString());
	}
	
	static void sumPrefix() {
		prefix[0] = 0;
		for (int i = 0; i < n; i++) {
			prefix[i + 1] = arr[i] + prefix[i];
		}
	}
	
	static long winter(long p) {
		int left = 1;
		int right = n;
		int k = 1;
		
		while (left <= right) {
			int mid = (left + right) / 2;
			
			long cost = (long) mid * arr[mid - 1] - prefix[mid];
			
			if (cost <= p) {
				k = mid;
				left = mid + 1;
			}
			else {
				right = mid - 1;
			}
		}
		
		return (p + prefix[k]) / k + v;
	}
}
