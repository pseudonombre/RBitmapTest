import org.roaringbitmap.RoaringBitmap;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLOutput;
import java.util.Arrays;
import java.util.HashSet;

public class Test {

    private static final int STD_NUM_USERS = 100;
    private static final int NUM_COMPARISONS = 1;
    private static final int[] NUM_MOVIES = {1_000, 10_000, 100_000, 1_000_000};//, 10_000_000};
    private static final double[] DENSITIES = {0.01, 0.03, 0.07, 0.1, 0.15, 0.2};


    public static void main(String[] args) {
        String densityLabels = "";
        for (double d: DENSITIES) { densityLabels += "," + d; }

        try (PrintWriter writer = new PrintWriter("RoaringMemory.csv")) {
            writer.println("Memory usage (MB)" + densityLabels);
            System.out.println("Roaring Memory usage (MB)" + densityLabels);
            for (int movie_num : NUM_MOVIES) {
                String currentLine = movie_num + " movies";
                for (double density : DENSITIES) {
                    currentLine += "," + testMemory(true, movie_num, density);
                }
                writer.println(currentLine);
                System.out.println(currentLine);
            }
        } catch (Exception e) { System.out.println(e); }

        try (PrintWriter writer = new PrintWriter("HashsetMemory.csv")) {
            writer.println("Memory usage (MB)" + densityLabels);
            System.out.println("Hashset Memory usage (MB)" + densityLabels);
            for (int movie_num : NUM_MOVIES) {
                String currentLine = movie_num + " movies";
                for (double density : DENSITIES) {
                    currentLine += "," + testMemory(false, movie_num, density);
                }
                writer.println(currentLine);
                System.out.println(currentLine);
            }
        } catch (Exception e) { System.out.println(e); }

        try (PrintWriter writer = new PrintWriter("RoaringRuntime.csv")) {
            writer.println("Runtime (microseconds)" + densityLabels);
            System.out.println("Roaring Runtime (microseconds)" + densityLabels);
            for (int movie_num : NUM_MOVIES) {
                String currentLine = movie_num + " movies";
                for (double density : DENSITIES) {
                    currentLine += "," + testRuntime(true, movie_num, density);
                }
                writer.println(currentLine);
                System.out.println(currentLine);
            }
        } catch (IOException e) { System.out.println(e); }

        try (PrintWriter writer = new PrintWriter("HashsetRuntime.csv")) {
            writer.println("Runtime (microseconds)" + densityLabels);
            System.out.println("Hashset Runtime (microseconds)" + densityLabels);
            for (int movie_num : NUM_MOVIES) {
                String currentLine = movie_num + " movies";
                for (double density : DENSITIES) {
                    currentLine += "," + testRuntime(false, movie_num, density);
                }
                writer.println(currentLine);
                System.out.println(currentLine);
            }
        } catch (IOException e) { System.out.println(e); }
    }

    static private long testRuntime(boolean isRoaring, int numMovies, double density){
        // time finding users who have watched similar movies to another user.

        // set up tests
        // TODO: TEST
        User[] users = new User[STD_NUM_USERS];
        for (int i = 0; i < STD_NUM_USERS; i++) {
            users[i] = new User(isRoaring, numMovies, density, null);
        }

        long startTime = System.nanoTime();
        // run tests
        // TODO: TEST
        findSimilarUsers(users);

        long elapsedMicros = (System.nanoTime() - startTime) / 1_000;
        //System.out.println(elapsedMicros);
        return elapsedMicros;
    }

    // memory monitoring code taken from HW 8/9 starter code
    static private long testMemory(boolean isRoaring, int numMovies, double density) throws InterruptedException{
        // record memory for finding users who have watched similar movies to another user.

        // set up tests
        // TODO: TEST
        User[] users = new User[STD_NUM_USERS];
        for (int i = 0; i < STD_NUM_USERS; i++) {
            users[i] = new User(isRoaring, numMovies, density, null);
        }

        // should make memory measurements less dependent on surrounding environment
        // STILL NOT DETERMINISTIC
        Thread.sleep(100);
        System.gc();
        Thread.sleep(100);

        MemoryMonitor memoryMonitor = new MemoryMonitor(100);
        Thread monitorThread = new Thread(memoryMonitor, "memory-monitor");
        monitorThread.setDaemon(true);
        monitorThread.start();

        // run tests
        // TODO: TEST
        findSimilarUsers(users);

        Thread.sleep(100);
        memoryMonitor.stop();
        monitorThread.join();

        long maxMemory = (memoryMonitor.getMaxMemoryUsed() / 1024 / 1024); // in MB
        //System.out.printf("For data set %s, data structure %s:\n", dataSet, structure);
        //System.out.println(maxMemory);
        return maxMemory;
    }

    static private void findSimilarUsers(User[] users){
        for (int i = 0; i < NUM_COMPARISONS; i++) {
            users[(int) (Math.random() * STD_NUM_USERS)].isSimilarUser(users[(int) (Math.random() * STD_NUM_USERS)]);
        }
    }

    // MemoryMonitor Class taken from HW 8/9 starter code
    private static class MemoryMonitor implements Runnable {
        private final long intervalMillis;
        private volatile boolean running = true;
        private volatile long maxMemoryUsed = 0;

        MemoryMonitor(long intervalMillis) {
            this.intervalMillis = intervalMillis;
        }

        void stop() {
            running = false;
        }

        long getMaxMemoryUsed() {
            return maxMemoryUsed;
        }

        @Override
        public void run() {
            Runtime runtime = Runtime.getRuntime();
            while (running) {
                long usedMemory = runtime.totalMemory() - runtime.freeMemory();
                if (usedMemory > maxMemoryUsed) {
                    maxMemoryUsed = usedMemory;
                }
                //System.out.println("Current memory usage: " + (usedMemory / 1024 / 1024) + " MB");
                try {
                    Thread.sleep(intervalMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}