package example.ex_sec.Repo;

import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

}
