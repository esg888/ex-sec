package example.ex_sec.Service;
import example.ex_sec.DTO.HotelRequest;
import example.ex_sec.Entity.Hotel;
import example.ex_sec.DTO.HotelResponse;
import example.ex_sec.Entity.HotelFilter;
import example.ex_sec.Filter.HotelSpecification;
import example.ex_sec.Mapper.HotelMapper;
import example.ex_sec.Repo.HotelRepoSpec;
import example.ex_sec.Repo.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class HotelService implements HotelRepoSpec {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private HotelMapper hotelMapper;

    public HotelResponse createHotel(HotelRequest hotelRequest) {
        Hotel hotel = hotelMapper.toEntity(hotelRequest);
        Hotel savedHotel = hotelRepository.save(hotel);
        return hotelMapper.toResponse(savedHotel);
    }

    public HotelResponse getHotelById(Long id) {
        Optional<Hotel> hotel = hotelRepository.findById(id);
        return hotel.map(hotelMapper::toResponse).orElse(null);
    }

    public List<HotelResponse> getAllHotels() {
        List<Hotel> hotels = hotelRepository.findAll();
        return hotelMapper.toResponseList(hotels);
    }

    public HotelResponse updateHotel(Long id, HotelRequest hotelRequest) {
        Optional<Hotel> optionalHotel = hotelRepository.findById(id);
        if (optionalHotel.isPresent()) {
            Hotel existingHotel = optionalHotel.get();
            // Update the fields of existingHotel with the values from hotelRequest
            existingHotel.setNameHotel(hotelRequest.getNameHotel());
            existingHotel.setTitle(hotelRequest.getTitle());
            existingHotel.setCity(hotelRequest.getCity());
            existingHotel.setAddress(hotelRequest.getAddress());
            existingHotel.setDistanceFromCenter(hotelRequest.getDistanceFromCenter());
            existingHotel.setRating(hotelRequest.getRating());
            existingHotel.setNumberOfRatings(hotelRequest.getNumberOfRatings());

            Hotel updatedHotel = hotelRepository.save(existingHotel);
            return hotelMapper.toResponse(updatedHotel);
        } else {
            return null;
        }
    }

    public void deleteHotel(Long id) {
        hotelRepository.deleteById(id);
    }

       @Transactional
    public Hotel updateRating(Long hotelId, Double newMark) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found with id: " + hotelId));

        Double currentRating = hotel.getRating();
        Integer numberOfRatings = hotel.getNumberOfRatings();
        double totalRating = currentRating * numberOfRatings;
                totalRating = totalRating - currentRating + newMark;
        double newRatingRaw = totalRating / numberOfRatings;
        BigDecimal rounded = new BigDecimal(newRatingRaw).setScale(1, RoundingMode.HALF_UP);
        Double newRating = rounded.doubleValue();
        hotel.setRating(newRating);
        hotel.setNumberOfRatings(numberOfRatings + 1);
        return hotelRepository.save(hotel);
    }

    @Override
    public Page<HotelResponse> findHotels(HotelFilter filter, Pageable pageable) {
        Specification<Hotel> spec = HotelSpecification.byFilter(filter);
        Page<Hotel> page = hotelRepository.findAll(spec, pageable);
        return page.map(hotelMapper::toResponse);
    }
}
