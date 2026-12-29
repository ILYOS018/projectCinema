package uz.pdp.entity.tickets;



import lombok.*;




@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Chipta {
    private Integer id;
    private Integer seanceId;
    private String customerName;
    private String phone;
    private Integer quantity;
}