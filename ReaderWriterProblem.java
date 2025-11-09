 import java.util.concurrent.Semaphore;
 public class ReaderWriterProblem {
    static Semaphore mutex = new Semaphore(1);
    static Semaphore wrt = new Semaphore(1);
    static int readCount = 0;
    static class Reader implements Runnable {
        private int readerId;
        Reader(int id) {
            this.readerId = id;
        }
        public void run() {
            try {
                mutex.acquire();
                readCount++;
                if (readCount == 1) {
                    wrt.acquire();
                }
                mutex.release();
                System.out.println("reader " + readerId + " : reading");
                Thread.sleep(1000);
                System.out.println("reader " + readerId + " : finished reading");
                mutex.acquire();
                readCount--;
                if (readCount == 0) {
                    wrt.release();
                }
                mutex.release();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    static class Writer implements Runnable {
        private int writerId;
        Writer(int id) {
            this.writerId = id;
        }
        public void run() {
            try {
                wrt.acquire();
                System.out.println("writer " + writerId + " : writing");
                Thread.sleep(1500);
                System.out.println("Writer " + writerId + " : finished writing");
                wrt.release();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    public static void main(String[] args) {
        Thread r1 = new Thread(new Reader(1));
        Thread r2 = new Thread(new Reader(2));
        Thread r3 = new Thread(new Reader(3));
        Thread w1 = new Thread(new Writer(1));
        Thread w2 = new Thread(new Writer(2));
        r1.start();
        w1.start();
        r2.start();
        w2.start();
        r3.start();
    }
}
