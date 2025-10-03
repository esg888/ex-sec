package example.ex_sec.Filter;
import example.ex_sec.Entity.Room;
import example.ex_sec.Entity.RoomFilter;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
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
                predicates.add(cb.like(cb.lower(root.get("nameRoom")), "%" + filter.getNameRoom().toLowerCase() + "%"));
            }
            if (filter.getDescription() != null && !filter.getDescription().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + filter.getDescription().toLowerCase() + "%"));
            }
            if (filter.getRoomNumber() != null) {
                predicates.add(cb.equal(root.get("roomNumber"), filter.getRoomNumber()));
            }

            Path<BigDecimal> pricePath = root.get("price");
            if (filter.getPriceFrom() != null && filter.getPriceTo() != null) {

                predicates.add(cb.between(pricePath, filter.getPriceFrom(), filter.getPriceTo()));
            } else {
                if (filter.getPriceFrom() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(pricePath, filter.getPriceFrom()));
                }
                if (filter.getPriceTo() != null) {
                    predicates.add(cb.lessThanOrEqualTo(pricePath, filter.getPriceTo()));
                }
                if (filter.getPrice() != null) {
                    predicates.add(cb.equal(pricePath, filter.getPrice()));
                }
            }

            if (filter.getMaxGuests() != null) {
                predicates.add(cb.equal(root.get("maxGuests"), filter.getMaxGuests()));
            }

            if (filter.getHotelId() != null) {
                predicates.add(cb.equal(root.get("hotelByRoom").get("idHotel"), filter.getHotelId()));
            }


            if (filter.getUnavailableDates() != null && !filter.getUnavailableDates().isEmpty()) {
                                Subquery<Long> sub = query.subquery(Long.class);
                Root<Room> subRoot = sub.from(Room.class);
                Join<Room, LocalDate> ud = subRoot.join("unavailableDates", JoinType.INNER);
                sub.select(subRoot.get("idRoom"))
                        .where(cb.equal(subRoot, root), ud.in(filter.getUnavailableDates()));
                predicates.add(cb.not(cb.exists(sub)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
