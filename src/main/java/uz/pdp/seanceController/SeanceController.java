package uz.pdp.seanceController;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import uz.pdp.entity.movies.Film;
import uz.pdp.entity.seances.Hall;
import uz.pdp.entity.seances.Seans;
import uz.pdp.moviesDao.MovieDao;
import uz.pdp.seancesDao.SeanceDao;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/seances")
public class SeanceController {

    private final SeanceDao seanceDao;
    private final MovieDao movieDao;

    public SeanceController(SeanceDao seanceDao, MovieDao movieDao) {
        this.seanceDao = seanceDao;
        this.movieDao = movieDao;
    }

    @GetMapping("/add")
    public String addForm(@RequestParam(required = false) Integer movieId, Model model) {
        model.addAttribute("movies", movieDao.findAll());
        model.addAttribute("halls", Hall.values());
        model.addAttribute("selectedMovieId", movieId);
        return "seances/add";
    }

    @PostMapping("/add")
    public String create(@RequestParam Integer movieId,
                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
                         @RequestParam Hall hall,
                         @RequestParam Integer price,
                         @RequestParam Integer totalSeats) {
        Seans seans = Seans.builder()
                .movieId(movieId)
                .startTime(startTime)
                .hall(hall)
                .price(price)
                .totalSeats(totalSeats)
                .build();
        seanceDao.save(seans);
        return "redirect:/movies/" + movieId;
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Seans seans;
        try {
            seans = seanceDao.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Film film;
        try {
            film = movieDao.findById(seans.getMovieId());
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        int total = seans.getTotalSeats() != null ? seans.getTotalSeats() : 0;
        int free = Math.max(0, total - seanceDao.soldSeats(id));
        model.addAttribute("seans", seans);
        model.addAttribute("movie", film);
        model.addAttribute("free", free);
        return "seances/view";
    }
}