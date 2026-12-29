package uz.pdp.entity.seances;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Seans {
    private Integer id;
    private Integer movieId;
    private LocalDateTime startTime;
    private Hall hall;
    private Integer price;
    private Integer totalSeats;
}