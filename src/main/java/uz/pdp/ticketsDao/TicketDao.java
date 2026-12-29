package uz.pdp.ticketsDao;

import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.tickets.Chipta;

@Repository
public class TicketDao {

    private final NamedParameterJdbcTemplate jdbc;

    public TicketDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(Chipta c) {
        jdbc.update("""
                INSERT INTO tickets (seance_id, customer_name, phone, quantity)
                VALUES (:seanceId, :customerName, :phone, :quantity)""",
                new BeanPropertySqlParameterSource(c));
    }
}