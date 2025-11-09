import java.util.Scanner;

public class worstfit {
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

        System.out.println("Enter block sizes: ");
        for (int i = 0; i < b; i++) {
            block[i] = sc.nextInt();
            tbs += block[i];
        }

        System.out.println("Enter process sizes: ");
        for (int i = 0; i < p; i++) {
            process[i] = sc.nextInt();
        }

        // Allocation using Worst Fit
        for (int i = 0; i < p; i++) {
            int worstIndex = -1;
            for (int j = 0; j < b; j++) {
                if (!alloc[j] && block[j] >= process[i]) {
                    if (worstIndex == -1 || block[j] > block[worstIndex]) {
                        worstIndex = j;
                    }
                }
            }
            if (worstIndex != -1) {
                alloc[worstIndex] = true;
                tps += process[i];
                System.out.println("Process " + (i + 1) + " of size " + process[i] +
                                   " allocated to Block " + (worstIndex + 1) +
                                   " of size " + block[worstIndex]);
            } else {
                System.out.println("Process " + (i + 1) + " of size " + process[i] + " not allocated");
            }
        }

        float f = (float) tps / tbs;
        System.out.println("Average memory utilization in Worst Fit: " + f);
    }
}
