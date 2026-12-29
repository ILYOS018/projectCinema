package uz.pdp.moviesDao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.movies.Film;
import uz.pdp.entity.movies.Genre;

import java.util.List;
import java.util.Map;

@Repository
public class MovieDao {

    private final NamedParameterJdbcTemplate jdbc;

    private final RowMapper<Film> mapper = (rs, i) -> new Film(
            rs.getInt("id"),
            rs.getString("title"),
            Genre.valueOf(rs.getString("genre")),
            rs.getInt("duration_minutes"),
            rs.getInt("age_limit"),
            rs.getString("poster"));

    public MovieDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(Film f) {
        jdbc.update("""
                INSERT INTO movies (title, genre, duration_minutes, age_limit, poster)
                VALUES (:title, :genre, :duration, :age, :poster)""",
                new MapSqlParameterSource()
                        .addValue("title", f.getTitle())
                        .addValue("genre", f.getGenre().name())
                        .addValue("duration", f.getDurationMinutes())
                        .addValue("age", f.getAgeLimit())
                        .addValue("poster", f.getPoster()));
    }

    public void delete(Integer id) {
        jdbc.update("DELETE FROM movies WHERE id = :id", Map.of("id", id));
    }

    public List<Film> findAll() {
        return jdbc.query("SELECT * FROM movies ORDER BY id", mapper);
    }

    public Film findById(Integer id) {
        return jdbc.queryForObject("SELECT * FROM movies WHERE id = :id",
                Map.of("id", id), mapper);
    }
}