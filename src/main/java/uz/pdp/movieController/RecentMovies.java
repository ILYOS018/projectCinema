package uz.pdp.movieController;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import uz.pdp.entity.movies.Film;

import java.util.LinkedList;
import java.util.List;

@Component
@SessionScope
public class RecentMovies {

    private final LinkedList<Film> films = new LinkedList<>();

    public void add(Film film) {
        films.removeIf(f -> f.getId().equals(film.getId()));
        films.addFirst(film);
        if (films.size() > 3) {
            films.removeLast();
        }
    }

    public List<Film> getFilms() {
        return films;
    }
}