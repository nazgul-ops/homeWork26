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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Scanner;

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

        Map<String, List<Movie>> actorMap = buildActorMoviesMap(movies);
        Map<String, List<Movie>> directorMap = buildDirectorMoviesMap(movies);
        Map<Integer, List<Movie>> yearMap = buildYearMoviesMap(movies);

        List<Movie> actorSelection = findMoviesByActor(actorMap, "martin freeman");
        List<Movie> sortedSelection = sortMovies(actorSelection, "year", true);
        System.out.println("\nMovies with Martin Freeman (sorted by year asc):");
        for (Movie m : sortedSelection) {
            System.out.println(m.getYear() + " - " + m.getName());
        }

        printActorRolesInMovies(movies, "martin freeman");
        printAllActorsWithRolesSorted(movies);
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

    public static Map<String, List<Movie>> buildActorMoviesMap(List<Movie> movies) {
        Map<String, List<Movie>> map = new HashMap<>();
        for (Movie movie : movies) {
            if (movie.getCast() == null) {
                continue;
            }
            for (Actor actor : movie.getCast()) {
                if (actor.getFullName() == null) {
                    continue;
                }
                String key = actor.getFullName().toLowerCase();
                if (!map.containsKey(key)) {
                    map.put(key, new ArrayList<>());
                }
                map.get(key).add(movie);
            }
        }
        return map;
    }

    public static Map<String, List<Movie>> buildDirectorMoviesMap(List<Movie> movies) {
        Map<String, List<Movie>> map = new HashMap<>();
        for (Movie movie : movies) {
            if (movie.getDirector() == null || movie.getDirector().getFullName() == null) {
                continue;
            }
            String key = movie.getDirector().getFullName().toLowerCase();
            if (!map.containsKey(key)) {
                map.put(key, new ArrayList<>());
            }
            map.get(key).add(movie);
        }
        return map;
    }

    public static Map<Integer, List<Movie>> buildYearMoviesMap(List<Movie> movies) {
        Map<Integer, List<Movie>> map = new HashMap<>();
        for (Movie movie : movies) {
            int year = movie.getYear();
            if (!map.containsKey(year)) {
                map.put(year, new ArrayList<>());
            }
            map.get(year).add(movie);
        }
        return map;
    }

    public static List<Movie> findMoviesByActor(Map<String, List<Movie>> actorMap, String actorName) {
        if (actorName == null) {
            return new ArrayList<>();
        }
        List<Movie> found = actorMap.get(actorName.trim().toLowerCase());
        return found != null ? found : new ArrayList<>();
    }

    public static List<Movie> findMoviesByDirector(Map<String, List<Movie>> directorMap, String directorName) {
        if (directorName == null) {
            return new ArrayList<>();
        }
        List<Movie> found = directorMap.get(directorName.trim().toLowerCase());
        return found != null ? found : new ArrayList<>();
    }

    public static List<Movie> findMoviesByYear(Map<Integer, List<Movie>> yearMap, int year) {
        List<Movie> found = yearMap.get(year);
        return found != null ? found : new ArrayList<>();
    }

    public static void printActorRolesInMovies(List<Movie> movies, String actorName) {
        if (actorName == null || actorName.trim().isEmpty()) {
            return;
        }
        String target = actorName.trim().toLowerCase();
        System.out.println("\nRoles for '" + actorName + "':");
        for (Movie movie : movies) {
            if (movie.getCast() == null) {
                continue;
            }
            for (Actor actor : movie.getCast()) {
                if (actor.getFullName() != null && actor.getFullName().toLowerCase().equals(target)) {
                    System.out.println("- " + movie.getName() + " (" + movie.getYear() + "): role = " + actor.getRole());
                }
            }
        }
    }

    public static void printAllActorsWithRolesSorted(List<Movie> movies) {
        Map<String, Set<String>> actorToRoles = new HashMap<>();

        for (Movie movie : movies) {
            if (movie.getCast() == null) {
                continue;
            }
            for (Actor actor : movie.getCast()) {
                if (actor.getFullName() == null) {
                    continue;
                }
                String name = actor.getFullName();
                if (!actorToRoles.containsKey(name)) {
                    actorToRoles.put(name, new HashSet<>());
                }
                if (actor.getRole() != null) {
                    actorToRoles.get(name).add(actor.getRole());
                }
            }
        }

        List<String> sortedNames = new ArrayList<>(actorToRoles.keySet());
        Collections.sort(sortedNames, String.CASE_INSENSITIVE_ORDER);

        System.out.println("\nAll actors and their roles (sorted by name, no duplicates):");
        for (String name : sortedNames) {
            System.out.println("- " + name + ": " + actorToRoles.get(name));
        }
    }

    public static void runMenu(List<Movie> initialMovies, String defaultPath) {
        Scanner scanner = new Scanner(System.in);
        List<Movie> movies = new ArrayList<>(initialMovies);

        while (true) {
            System.out.println("\n=== MOVIE CATALOG MENU ===");
            System.out.println("1. Load / reload movies from JSON file");
            System.out.println("2. Show all movies");
            System.out.println("3. Search movies by title");
            System.out.println("4. Sort all movies");
            System.out.println("5. Search movies by actor");
            System.out.println("6. Search movies by director");
            System.out.println("7. Search movies by year");
            System.out.println("8. Show movie roles for an actor");
            System.out.println("9. Show all actors and roles (sorted, no duplicates)");
            System.out.println("10. Search by actor and sort found selection");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            if ("0".equals(choice)) {
                System.out.println("Bye!");
                break;
            }

            switch (choice) {
                case "1":
                    System.out.print("Enter JSON path (or press Enter for '" + defaultPath + "'): ");
                    String inputPath = scanner.nextLine().trim();
                    String targetPath = inputPath.isEmpty() ? defaultPath : inputPath;
                    List<Movie> loaded = loadMovies(targetPath);
                    if (!loaded.isEmpty()) {
                        movies = loaded;
                        System.out.println("Loaded movies: " + movies.size());
                    } else {
                        System.out.println("No movies loaded or file not found.");
                    }
                    break;

                case "2":
                    printMovies(movies, "All movies:");
                    break;

                case "3":
                    System.out.print("Enter title query: ");
                    String titleQuery = scanner.nextLine();
                    List<Movie> byTitle = searchByTitle(movies, titleQuery);
                    printMovies(byTitle, "Search result by title:");
                    break;

                case "4":
                    System.out.print("Sort by (year / title / director): ");
                    String field = scanner.nextLine().trim();
                    System.out.print("Order (asc / desc): ");
                    boolean asc = !"desc".equalsIgnoreCase(scanner.nextLine().trim());
                    List<Movie> sortedAll = sortMovies(movies, field, asc);
                    printMovies(sortedAll, "Sorted all movies (" + field + ", " + (asc ? "asc" : "desc") + "):");
                    break;

                case "5":
                    System.out.print("Enter actor name: ");
                    String actorName = scanner.nextLine();
                    Map<String, List<Movie>> actorMap = buildActorMoviesMap(movies);
                    printMovies(findMoviesByActor(actorMap, actorName), "Movies with actor '" + actorName + "':");
                    break;

                case "6":
                    System.out.print("Enter director name: ");
                    String directorName = scanner.nextLine();
                    Map<String, List<Movie>> directorMap = buildDirectorMoviesMap(movies);
                    printMovies(findMoviesByDirector(directorMap, directorName), "Movies by director '" + directorName + "':");
                    break;

                case "7":
                    System.out.print("Enter year: ");
                    try {
                        int year = Integer.parseInt(scanner.nextLine().trim());
                        Map<Integer, List<Movie>> yearMap = buildYearMoviesMap(movies);
                        printMovies(findMoviesByYear(yearMap, year), "Movies from year " + year + ":");
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number for year.");
                    }
                    break;

                case "8":
                    System.out.print("Enter actor name: ");
                    String roleActor = scanner.nextLine();
                    printActorRolesInMovies(movies, roleActor);
                    break;

                case "9":
                    printAllActorsWithRolesSorted(movies);
                    break;

                case "10":
                    System.out.print("Enter actor name: ");
                    String selActor = scanner.nextLine();
                    Map<String, List<Movie>> selMap = buildActorMoviesMap(movies);
                    List<Movie> selection = findMoviesByActor(selMap, selActor);
                    System.out.print("Sort selection by (year / title / director): ");
                    String selField = scanner.nextLine().trim();
                    System.out.print("Order (asc / desc): ");
                    boolean selAsc = !"desc".equalsIgnoreCase(scanner.nextLine().trim());
                    List<Movie> sortedSel = sortMovies(selection, selField, selAsc);
                    printMovies(sortedSel, "Sorted selection for '" + selActor + "':");
                    break;

                default:
                    System.out.println("Unknown option, try again.");
                    break;
            }
        }
    }

    public static List<Movie> loadMovies(String filePath) {
        Gson gson = new Gson();
        Path path = Paths.get(filePath);
        List<Movie> result = new ArrayList<>();
        try {
            String read = Files.readString(path);
            MovieList wrapper = gson.fromJson(read, MovieList.class);
            if (wrapper != null && wrapper.getMovies() != null) {
                result = wrapper.getMovies();
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return result;
    }

    public static void printMovies(List<Movie> list, String header) {
        System.out.println("\n" + header);
        if (list == null || list.isEmpty()) {
            System.out.println("Nothing found.");
            return;
        }
        for (Movie movie : list) {
            String directorName = (movie.getDirector() != null && movie.getDirector().getFullName() != null)
                    ? movie.getDirector().getFullName()
                    : "Unknown";
            System.out.println("- " + movie.getName() + " (" + movie.getYear() + ") - " + directorName);
        }
    }

}