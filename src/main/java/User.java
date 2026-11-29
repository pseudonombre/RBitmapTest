import org.roaringbitmap.RoaringBitmap;

import java.util.HashMap;
import java.util.HashSet;

public record User(boolean isRoaring,
        int numMovies, float density,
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
            HashSet watchedMoviesHS = new HashSet<Integer>();
            for (int i = 0; i < numMovies * density; i++) {
                if (!watchedMoviesHS.add((int) (Math.random() * numMovies))){i--;}
            }
            watchedMovies = watchedMoviesHS;
        }
    }

    public boolean isSimilarUser(User other) {
        if (numMovies != other.numMovies) { return false; }
        int totalSimilar;
        if (isRoaring){
            // TODO: CALCULATE ROARING
        } else {
            // TODO: CALCULATE HASHMAP
        }
        return true;
    }

}
