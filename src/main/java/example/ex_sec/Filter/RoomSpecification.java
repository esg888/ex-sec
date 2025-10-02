package example.ex_sec.Filter;
import example.ex_sec.Entity.Room;
import example.ex_sec.Entity.RoomFilter;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class RoomSpecification {

    public static Specification<Room> byFilter(RoomFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getIdRoom() != null) {
                predicates.add(cb.equal(root.get("idRoom"), filter.getIdRoom()));
            }
            if (filter.getNameRoom() != null && !filter.getNameRoom().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("nameRoom")),
                        "%" + filter.getNameRoom().toLowerCase() + "%"));
            }
            if (filter.getDescription() != null && !filter.getDescription().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("description")),
                        "%" + filter.getDescription().toLowerCase() + "%"));
            }
            if (filter.getRoomNumber() != null) {
                predicates.add(cb.equal(root.get("roomNumber"), filter.getRoomNumber()));
            }
            if (filter.getPrice() != null) {
                predicates.add(cb.equal(root.get("price"), filter.getPrice()));
            }
            if (filter.getMaxGuests() != null) {
                predicates.add(cb.equal(root.get("maxGuests"), filter.getMaxGuests()));
            }
            if (filter.getHotelId() != null) {
                // путь к idHotel через связанный отель
                predicates.add(cb.equal(root.get("hotelByRoom").get("idHotel"), filter.getHotelId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
