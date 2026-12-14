package Task;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class Main {
    public static void main(String[] args) {
        Gson gson = new Gson();
        Path path = Paths.get("src/Task/movies.json");
        List<Movie> movies = new ArrayList<>();

        try {
            String read = Files.readString(path);
            MovieList wrapper = gson.fromJson(read, MovieList.class);
            if (wrapper != null && wrapper.getMovies() != null) {
                movies = wrapper.getMovies();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        for (Movie movie : movies) {
            String directorName = movie.getDirector() != null ? movie.getDirector().getFullName() : "";
            System.out.println(movie.getName() + " (" + movie.getYear() + ") - " + directorName);
        }

        List<Movie> foundByTitle = searchByTitle(movies, "hobbit");
        System.out.println("\nSearch result for 'hobbit':");
        for (Movie movie : foundByTitle) {
            System.out.println(movie.getName() + " (" + movie.getYear() + ")");
        }

        System.out.println("\nOriginal list order check:");
        for (Movie movie : movies) {
            System.out.println(movie.getName());
        }

        List<Movie> byYearAsc = sortMovies(movies, "year", true);
        System.out.println("\nSorted by year (ascending):");
        for (Movie movie : byYearAsc) {
            System.out.println(movie.getYear() + " - " + movie.getName());
        }

        List<Movie> byTitleDesc = sortMovies(movies, "title", false);
        System.out.println("\nSorted by title (descending):");
        for (Movie movie : byTitleDesc) {
            System.out.println(movie.getName());
        }
    }

    public static List<Movie> searchByTitle(List<Movie> movies, String query) {
        List<Movie> found = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return found;
        }

        String lowerQuery = query.trim().toLowerCase();
        for (Movie movie : movies) {
            if (movie.getName() != null) {
                String lowerTitle = movie.getName().toLowerCase();
                if (lowerTitle.contains(lowerQuery)) {
                    found.add(movie);
                }
            }
        }
        return found;
    }

    public static List<Movie> sortMovies(List<Movie> movies, String field, boolean ascending) {
        List<Movie> sorted = new ArrayList<>(movies);
        Comparator<Movie> comparator;

        if ("year".equalsIgnoreCase(field)) {
            comparator = Comparator.comparingInt(Movie::getYear);
        } else if ("director".equalsIgnoreCase(field)) {
            comparator = Comparator.comparing(
                    m -> m.getDirector() != null && m.getDirector().getFullName() != null
                            ? m.getDirector().getFullName().toLowerCase()
                            : ""
            );
        } else {
            comparator = Comparator.comparing(
                    m -> m.getName() != null ? m.getName().toLowerCase() : ""
            );
        }

        if (!ascending) {
            comparator = comparator.reversed();
        }

        Collections.sort(sorted, comparator);
        return sorted;
    }

}