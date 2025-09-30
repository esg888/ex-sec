package example.ex_sec.Service;

import example.ex_sec.DTO.BookingRequest;
import example.ex_sec.DTO.BookingResponse;
import example.ex_sec.Entity.Booking;
import example.ex_sec.Entity.Room;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Mapper.BookingMapper;
import example.ex_sec.Repo.BookingRepository;
import example.ex_sec.Repo.RoomRepository;
import example.ex_sec.Repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;

    public BookingResponse createBooking(BookingRequest request) {
        validateDates(request.getCheckIn(), request.getCheckOut());

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + request.getRoomId()));

        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id " + request.getUserId()));

        // Проверка наложений бронирований
        checkBookingOverlap(null, room.getIdRoom(), request.getCheckIn(), request.getCheckOut());

        Booking booking = bookingMapper.toEntity(request, room, user);
        Booking saved = bookingRepository.save(booking);
        return bookingMapper.toResponse(saved);
    }
    public BookingResponse updateBooking(Long idBooking, BookingRequest request) {
        validateDates(request.getCheckIn(), request.getCheckOut());
        Booking existingBooking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + request.getRoomId()));

        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id " + request.getUserId()));
        checkBookingOverlap(idBooking, room.getIdRoom(), request.getCheckIn(), request.getCheckOut());
        existingBooking.setCheckIn(request.getCheckIn());
        existingBooking.setCheckOut(request.getCheckOut());
        existingBooking.setRoomBooking(room);
        existingBooking.setUserEntity(user);
        Booking updated = bookingRepository.save(existingBooking);
        return bookingMapper.toResponse(updated);
    }
    public BookingResponse getBookingById(Long idBooking) {
        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));
        return bookingMapper.toResponse(booking);    }
    public void deleteBooking(Long idBooking) {
        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));
        bookingRepository.delete(booking);
    }
    public List<BookingResponse> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        return bookingMapper.toResponseList(bookings);
    }
    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut)) {
            throw new IllegalArgumentException("Check-in date must be before or equal to check-out date");
        }
    }
    private void checkBookingOverlap(Long bookingIdToExclude, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(roomId, checkIn, checkOut, bookingIdToExclude);
        if (!overlappingBookings.isEmpty()) {
            throw new IllegalStateException("Booking dates overlap with existing bookings for this room");
        }
    }
}