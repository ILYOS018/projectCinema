package uz.pdp.ticketController;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uz.pdp.entity.seances.Seans;
import uz.pdp.entity.tickets.Chipta;
import uz.pdp.seancesDao.SeanceDao;
import uz.pdp.ticketsDao.TicketDao;

@Controller
public class TicketController {

    private final TicketDao ticketDao;
    private final SeanceDao seanceDao;

    public TicketController(TicketDao ticketDao, SeanceDao seanceDao) {
        this.ticketDao = ticketDao;
        this.seanceDao = seanceDao;
    }

    @PostMapping("/seances/{id}/buy")
    public String buy(@PathVariable("id") Integer id,
                      @ModelAttribute Chipta chipta,
                      RedirectAttributes ra) {
        Seans seans;
        try {
            seans = seanceDao.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Seans topilmadi");
        }

        int totalSeats = seans.getTotalSeats() != null ? seans.getTotalSeats() : 0;
        int free = Math.max(0, totalSeats - seanceDao.soldSeats(id));

        if (chipta.getQuantity() == null || chipta.getQuantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Soni noto'g'ri");
        }
        if (chipta.getQuantity() > free) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Joy yetarli emas");
        }

        chipta.setId(null);
        chipta.setSeanceId(id);
        ticketDao.save(chipta);
        ra.addFlashAttribute("success", "Chipta sotildi");
        return "redirect:/seances/" + id;
    }
}