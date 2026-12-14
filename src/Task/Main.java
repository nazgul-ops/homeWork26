package Task;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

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
    }
}