package uz.pdp.entity.movies;



import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Film {
    private Integer id;
    private String title;
    private Genre genre;
    private Integer durationMinutes;
    private Integer ageLimit;
    private String poster;
}
