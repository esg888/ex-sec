package example.ex_sec.Entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RoomFilter {
    private Long idRoom;
    private String nameRoom;
    private String description;
    private Integer roomNumber;
    private BigDecimal price;
    private Integer maxGuests;
    private Long hotelId;
}
