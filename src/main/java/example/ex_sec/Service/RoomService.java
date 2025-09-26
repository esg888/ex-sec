package example.ex_sec.Service;

import example.ex_sec.DTO.RoomRequest;
import example.ex_sec.DTO.RoomResponse;
import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.Room;
import example.ex_sec.Mapper.RoomMapper;
import example.ex_sec.Repo.HotelRepository;
import example.ex_sec.Repo.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;

    public RoomResponse createRoom(RoomRequest request) {
        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id " + request.getHotelId()));

        Room room = roomMapper.toEntity(request, hotel);
        Room savedRoom = roomRepository.save(room);
        return roomMapper.toResponse(savedRoom);
    }

    public RoomResponse getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + id));
        return roomMapper.toResponse(room);
    }

    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room existingRoom = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + id));

        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id " + request.getHotelId()));

        // Обновляем поля
        existingRoom.setNameRoom(request.getNameRoom());
        existingRoom.setDescription(request.getDescription());
        existingRoom.setRoomNumber(request.getRoomNumber());
        existingRoom.setPrice(request.getPrice());
        existingRoom.setMaxGuests(request.getMaxGuests());
        existingRoom.setUnavailableDates(new ArrayList<>(request.getUnavailableDates()));
        existingRoom.setHotelByRoom(hotel);

        Room updatedRoom = roomRepository.save(existingRoom);
        return roomMapper.toResponse(updatedRoom);
    }

    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + id));
        roomRepository.delete(room);
    }

    public List<RoomResponse> getAllRooms() {
        List<Room> rooms = roomRepository.findAll();
        return roomMapper.toResponseList(rooms);
    }
}
