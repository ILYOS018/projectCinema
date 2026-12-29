package uz.pdp.seancesDao;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.seances.Hall;
import uz.pdp.entity.seances.Seans;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Repository
public class SeanceDao {

    private final NamedParameterJdbcTemplate jdbc;

    public SeanceDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Seans> findByMovieId(Integer movieId) {
        String sql = """
                SELECT id, movie_id, start_time, hall, price, total_seats
                FROM seances
                WHERE movie_id = :movieId
                ORDER BY start_time, id
                """;
        return jdbc.query(sql, Map.of("movieId", movieId), (rs, i) -> {
            Timestamp ts = rs.getTimestamp("start_time");
            String hallStr = rs.getString("hall");
            return Seans.builder()
                    .id(rs.getInt("id"))
                    .movieId(rs.getInt("movie_id"))
                    .startTime(ts != null ? ts.toLocalDateTime() : null)
                    .hall(hallStr != null ? Hall.valueOf(hallStr) : null)
                    .price(rs.getInt("price"))
                    .totalSeats(rs.getInt("total_seats"))
                    .build();
        });
    }

    public Seans findById(Integer id) {
        String sql = """
                SELECT id, movie_id, start_time, hall, price, total_seats
                FROM seances
                WHERE id = :id
                """;
        return jdbc.queryForObject(sql, Map.of("id", id), (rs, i) -> {
            Timestamp ts = rs.getTimestamp("start_time");
            String hallStr = rs.getString("hall");
            return Seans.builder()
                    .id(rs.getInt("id"))
                    .movieId(rs.getInt("movie_id"))
                    .startTime(ts != null ? ts.toLocalDateTime() : null)
                    .hall(hallStr != null ? Hall.valueOf(hallStr) : null)
                    .price(rs.getInt("price"))
                    .totalSeats(rs.getInt("total_seats"))
                    .build();
        });
    }

    public int soldSeats(Integer seanceId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM tickets WHERE seance_id = :seanceId";
        Integer count = jdbc.queryForObject(sql, Map.of("seanceId", seanceId), Integer.class);
        return count == null ? 0 : count;
    }

    public void save(Seans seans) {
        String sql = """
                INSERT INTO seances (movie_id, start_time, hall, price, total_seats)
                VALUES (:movieId, :startTime, :hall, :price, :totalSeats)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("movieId", seans.getMovieId())
                .addValue("startTime", seans.getStartTime() != null ? Timestamp.valueOf(seans.getStartTime()) : null)
                .addValue("hall", seans.getHall() != null ? seans.getHall().name() : null)
                .addValue("price", seans.getPrice() != null ? seans.getPrice() : 0)
                .addValue("totalSeats", seans.getTotalSeats());
        jdbc.update(sql, params);
    }
}