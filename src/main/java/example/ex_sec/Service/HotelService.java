package example.ex_sec.Service;
import example.ex_sec.DTO.HotelRequest;
import example.ex_sec.Entity.Hotel;
import example.ex_sec.DTO.HotelResponse;
import example.ex_sec.Mapper.HotelMapper;
import example.ex_sec.Repo.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HotelService {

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
}