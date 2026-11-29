import org.roaringbitmap.RoaringBitmap;

import java.util.HashSet;
import java.util.Iterator;

public record User(boolean isRoaring,
        int numMovies, double density,
        Object watchedMovies) {

    public static final double SIMILARITY_THRESHOLD = 0.5;

    public User {
        // generates random data for each user.
        // retries adding if it adds a movie which already existed, which guarantees exact density but will
        // run very long at high densities. This is not deemed to be an issue currently given the nature
        // of the real-world analogue to the generated data.
        if (isRoaring){
            // TODO: TEST
            RoaringBitmap watchedMoviesRB = RoaringBitmap.bitmapOf(numMovies);
            for (int i = 0; i < numMovies * density; i++) {
                int movie = (int) (Math.random() * numMovies);
                if (watchedMoviesRB.contains(movie)){ i--; continue;}
                watchedMoviesRB.add(movie);
            }
            watchedMovies = watchedMoviesRB;
        } else {
            // TODO: TEST
            HashSet<Integer> watchedMoviesHS = new HashSet<Integer>();
            for (int i = 0; i < numMovies * density; i++) {
                if (!watchedMoviesHS.add((int) (Math.random() * numMovies))){i--;}
            }
            watchedMovies = watchedMoviesHS;
        }
    }

    // calculates similarity via:
    // numSameMovies / avgNumMoviesWatched
    // because the vast majority of movies wil be unwatched by either party, this is a more useful metric than
    // one that takes mutually unwatched movies into account
    public boolean isSimilarUser(User other) {
        if (numMovies != other.numMovies) { return false; }
        int totalSimilar;
        if (isRoaring){
            // TODO: TEST
            RoaringBitmap watchedMoviesRB = (RoaringBitmap) watchedMovies;
            watchedMoviesRB = watchedMoviesRB.clone();
            RoaringBitmap otherWatchedMoviesRB = (RoaringBitmap) other.watchedMovies;
            int avgSize = watchedMoviesRB.getCardinality() + otherWatchedMoviesRB.getCardinality();
            avgSize /= 2;
            watchedMoviesRB.and(otherWatchedMoviesRB);
            double similarity = watchedMoviesRB.getCardinality() / avgSize;
            return similarity > SIMILARITY_THRESHOLD;
        } else {
            // TODO: TEST
            HashSet<Integer> watchedMoviesHS = ((HashSet<Integer>) watchedMovies);
            HashSet<Integer> otherWatchedMoviesHS = (HashSet<Integer>) other.watchedMovies;
            int similaritySum = 0;
            for (Integer movie : watchedMoviesHS) {
                if (otherWatchedMoviesHS.contains(movie)) {
                    similaritySum += 1;
                }
            }
            double similarity = similaritySum * 2 / (watchedMoviesHS.size() + otherWatchedMoviesHS.size());
            return similarity > SIMILARITY_THRESHOLD;
        }
    }

}
