import org.roaringbitmap.RoaringBitmap;

import java.util.HashSet;

public class Test {

    private static final int STD_NUM_USERS = 100;
    private static final int NUM_COMPARISONS = 100;

    public static void main(String[] args) {
        RoaringBitmap rr = RoaringBitmap.bitmapOf(1,2,3,1000);
        RoaringBitmap rr2 = new RoaringBitmap();
        rr2.add(4000L,4255L);
        rr.select(3); // would return the third value or 1000
        rr.rank(2); // would return the rank of 2, which is index 1
        rr.contains(1000); // will return true
        rr.contains(7); // will return false

        RoaringBitmap rror = RoaringBitmap.or(rr, rr2);// new bitmap
        rr.or(rr2); //in-place computation
        boolean equals = rror.equals(rr);// true
        if(!equals) throw new RuntimeException("bug");
        // number of values stored?
        long cardinality = rr.getLongCardinality();
        System.out.println(cardinality);
        // a "forEach" is faster than this loop, but a loop is possible:
        for(int i : rr) {
            System.out.println(i);
        }
    }

    private long testRuntime(boolean isRoaring, int numMovies, float density){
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
        return elapsedMicros;
    }

    // memory monitoring code taken from HW 8/9 starter code
    private long testMemory(boolean isRoaring, int numMovies, float density) throws InterruptedException{
        // record memory for finding users who have watched similar movies to another user.

        // set up tests
        // TODO: TEST
        User[] users = new User[STD_NUM_USERS];
        for (int i = 0; i < STD_NUM_USERS; i++) {
            users[i] = new User(isRoaring, numMovies, density, null);
        }
        MemoryMonitor memoryMonitor = new MemoryMonitor(100);
        Thread monitorThread = new Thread(memoryMonitor, "memory-monitor");
        monitorThread.setDaemon(true);
        monitorThread.start();

        // run tests
        // TODO: TEST
        findSimilarUsers(users);

        Thread.sleep(1000);
        memoryMonitor.stop();
        monitorThread.join();

        long maxMemory = (memoryMonitor.getMaxMemoryUsed() / 1024 / 1024); // in MB
        //System.out.printf("For data set %s, data structure %s:\n", dataSet, structure);
        System.out.println(maxMemory);
        return maxMemory;
    }

    private void findSimilarUsers(User[] users){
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