package uz.pdp.movieController;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import uz.pdp.entity.movies.Film;
import uz.pdp.entity.movies.Genre;
import uz.pdp.entity.seances.Seans;
import uz.pdp.moviesDao.MovieDao;
import uz.pdp.seancesDao.SeanceDao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class MovieController {

    private final MovieDao movieDao;
    private final SeanceDao seanceDao;
    private final RecentMovies recentMovies;
    private final Path location = Path.of("C:/pdp_g64/cinema/file").toAbsolutePath().normalize();

    public MovieController(MovieDao movieDao, SeanceDao seanceDao, RecentMovies recentMovies) {
        this.movieDao = movieDao;
        this.seanceDao = seanceDao;
        this.recentMovies = recentMovies;
    }

    @GetMapping("/movies")
    public String list(@RequestParam(name = "genre", required = false) Genre genre, Model model) {
        model.addAttribute("movies", movieDao.findAll().stream()
                .filter(f -> genre == null || f.getGenre() == genre)
                .toList());
        model.addAttribute("genre", genre);
        model.addAttribute("recent", recentMovies.getFilms());
        return "movies/list";
    }

    @GetMapping("/movies/add")
    public String addForm(Model model) {
        model.addAttribute("genres", Genre.values());
        return "movies/add";
    }

    @PostMapping("/movies/add")
    public String add(@RequestParam("title") String title,
                      @RequestParam("genre") Genre genre,
                      @RequestParam("durationMinutes") Integer durationMinutes,
                      @RequestParam("ageLimit") Integer ageLimit,
                      @RequestParam(name = "file", required = false) MultipartFile file) throws IOException {
        String posterName = null;
        if (file != null && !file.isEmpty()) {
            Files.createDirectories(location);
            String originalName = file.getOriginalFilename();
            String original = (originalName == null || originalName.isBlank())
                    ? "poster"
                    : Path.of(originalName).getFileName().toString();
            posterName = UUID.randomUUID() + "_" + original;
            Path target = location.resolve(posterName).normalize();
            if (!target.startsWith(location)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Noto'g'ri fayl nomi");
            }
            file.transferTo(target);
        }

        Film film = Film.builder()
                .title(title)
                .genre(genre)
                .durationMinutes(durationMinutes)
                .ageLimit(ageLimit)
                .poster(posterName)
                .build();

        movieDao.save(film);
        return "redirect:/movies";
    }

    @GetMapping("/movies/{id}")
    public String details(@PathVariable("id") Integer id, Model model,
                          HttpServletResponse response) {
        Film movie;
        try {
            movie = movieDao.findById(id);
        } catch (EmptyResultDataAccessException e) {
            response.setStatus(404);
            model.addAttribute("message", "Movie not found by id '" + id + "'");
            return "error/404";
        }

        List<Seans> seances = seanceDao.findByMovieId(id);
        Map<Integer, Integer> free = new LinkedHashMap<>();
        if (seances != null) {
            for (Seans s : seances) {
                if (s == null || s.getId() == null) {
                    continue;
                }
                int totalSeats = s.getTotalSeats() != null ? s.getTotalSeats() : 0;
                int sold = seanceDao.soldSeats(s.getId());
                free.put(s.getId(), Math.max(0, totalSeats - sold));
            }
        }

        recentMovies.add(movie);
        model.addAttribute("movie", movie);
        model.addAttribute("seances", seances);
        model.addAttribute("free", free);
        return "movies/details";
    }
    @GetMapping("/movies/poster/{name:.+}")
    @ResponseBody
    public Resource poster(@PathVariable("name") String name) {
        Path normalized = location.resolve(name).normalize();
        if (!normalized.startsWith(location)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Noto'g'ri fayl nomi");
        }
        return new FileSystemResource(normalized);
    }
}