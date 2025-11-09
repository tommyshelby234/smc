 import java.util.Scanner;
 public class nextfit {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter total number of processes: ");
        int p = sc.nextInt();
        System.out.print("Enter total number of blocks: ");
        int b = sc.nextInt();
        int[] process = new int[p];
        int[] block = new int[b];
        boolean[] alloc = new boolean[b];
        int tbs = 0, tps = 0;
        int ptr = 0;
        System.out.println("Enter block sizes: ");
        for (int i = 0; i < b; i++) {
            block[i] = sc.nextInt();
            tbs += block[i];
        }
        System.out.println("Enter process sizes: ");
        for (int i = 0; i < p; i++) {
            process[i] = sc.nextInt();
        }
        for (int j = 0; j < b; j++) {
            if (process[0] <= block[j]) {
                System.out.println("Start pointer is at Block " + (j + 1));
                break;
            }
        }
        for (int i = 0; i < p; i++) {
            int count = 0;
            boolean allocated = false;
            for (int j = ptr; count < b; j = (j + 1) % b, count++) {
                if (process[i] <= block[j] && !alloc[j]) {
                    alloc[j] = true;
                    tps += process[i];
                    ptr = (j + 1) % b;
                    System.out.println("Process " + (i + 1) + " of size " + process[i] +
                                       " allocated to Block " + (j + 1) +
                                       " of size " + block[j]);
                    allocated = true;
                    break;
                }
            }
            if (!allocated) {
                System.out.println("Process " + (i + 1) + " of size " + process[i] +
                                   " not allocated");
            }
        }
 
 float f = (float) tps / tbs;
        System.out.println("Average memory utilization in Next Fit: " + f);
    }
}