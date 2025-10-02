package example.ex_sec.Repo;

import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Page<Room> findAll(Specification<Room> spec, Pageable pageable);
}
