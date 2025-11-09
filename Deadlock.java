import java.util.*;

public class Deadlock {
    int no_of_process;
    int no_of_resources;
    int[] available_resc;
    int[][] max;
    int[][] allocation;
    int[][] need;

    Deadlock(int process, int resources) {
        this.no_of_process = process;
        this.no_of_resources = resources;
        allocation = new int[process][resources];
        max = new int[process][resources];
        need = new int[process][resources];
        available_resc = new int[resources];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter number of processes:");
        int p = sc.nextInt();
        System.out.println("Enter number of resources:");
        int r = sc.nextInt();
        Deadlock obj = new Deadlock(p, r);

        System.out.println("Enter allocation matrix:");
        for (int i = 0; i < obj.no_of_process; i++)
            for (int j = 0; j < obj.no_of_resources; j++)
                obj.allocation[i][j] = sc.nextInt();

        System.out.println("Enter max matrix:");
        for (int i = 0; i < obj.no_of_process; i++)
            for (int j = 0; j < obj.no_of_resources; j++)
                obj.max[i][j] = sc.nextInt();

        System.out.println("Enter available resources:");
        for (int j = 0; j < obj.no_of_resources; j++)
            obj.available_resc[j] = sc.nextInt();

        // Calculate need matrix
        for (int i = 0; i < obj.no_of_process; i++)
            for (int j = 0; j < obj.no_of_resources; j++)
                obj.need[i][j] = obj.max[i][j] - obj.allocation[i][j];

        System.out.println("Need matrix:");
        for (int i = 0; i < obj.no_of_process; i++) {
            for (int j = 0; j < obj.no_of_resources; j++)
                System.out.print(obj.need[i][j] + " ");
            System.out.println();
        }

        int[] curr_avail = Arrays.copyOf(obj.available_resc, obj.no_of_resources);
        boolean[] finished = new boolean[obj.no_of_process];
        int count = 0;

        System.out.println("Initial available resources:");
        for (int j = 0; j < obj.no_of_resources; j++)
            System.out.print(curr_avail[j] + " ");
        System.out.println();

        boolean deadlock = false;
        while (count < obj.no_of_process) {
            boolean progress = false;
            for (int i = 0; i < obj.no_of_process; i++) {
                if (!finished[i]) {
                    int j;
                    for (j = 0; j < obj.no_of_resources; j++)
                        if (obj.need[i][j] > curr_avail[j])
                            break;
                    if (j == obj.no_of_resources) {
                        System.out.println("Process " + i + " is executed");
                        finished[i] = true;
                        for (int k = 0; k < obj.no_of_resources; k++)
                            curr_avail[k] += obj.allocation[i][k];
                        System.out.print("Available after executing P" + i + ": ");
                        for (int k = 0; k < obj.no_of_resources; k++)
                            System.out.print(curr_avail[k] + " ");
                        System.out.println();
                        count++;
                        progress = true;
                    }
                }
            }
            if (!progress) {
                deadlock = true;
                break;
            }
        }

        if (deadlock)
            System.out.println("Deadlock detected! Some processes could not execute.");
        else
            System.out.println("No deadlock. All processes executed safely.");
    }
}
