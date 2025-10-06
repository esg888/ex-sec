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
import example.ex_sec.Utils.DateUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

        checkBookingOverlap(null, room.getIdRoom(), request.getCheckIn(), request.getCheckOut());

        // Генерируем список дат между checkIn и checkOut
        List<LocalDate> bookingDates = DateUtils.getDatesBetween(request.getCheckIn(), request.getCheckOut());

        // Проверяем, нет ли конфликтующих дат
        checkDateAvailability(room, bookingDates);

        Booking booking = bookingMapper.toEntity(request, room, user);
        Booking saved = bookingRepository.save(booking);

        // Обновляем список недоступных дат комнаты
        updateRoomUnavailableDates(room, bookingDates, true);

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

        // Удаляем старые даты бронирования
        List<LocalDate> oldBookingDates = DateUtils.getDatesBetween(
                existingBooking.getCheckIn(), existingBooking.getCheckOut());
        updateRoomUnavailableDates(existingBooking.getRoomBooking(), oldBookingDates, false);

        // Генерируем новые даты бронирования
        List<LocalDate> newBookingDates = DateUtils.getDatesBetween(request.getCheckIn(), request.getCheckOut());

        // Проверяем доступность новых дат
        checkDateAvailability(room, newBookingDates);

        existingBooking.setCheckIn(request.getCheckIn());
        existingBooking.setCheckOut(request.getCheckOut());
        existingBooking.setRoomBooking(room);
        existingBooking.setUserEntity(user);

        Booking updated = bookingRepository.save(existingBooking);

        // Добавляем новые даты бронирования
        updateRoomUnavailableDates(room, newBookingDates, true);

        return bookingMapper.toResponse(updated);
    }

    public void deleteBooking(Long idBooking) {
        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));

        // Удаляем даты бронирования из списка недоступных дат комнаты
        List<LocalDate> bookingDates = DateUtils.getDatesBetween(
                booking.getCheckIn(), booking.getCheckOut());
        updateRoomUnavailableDates(booking.getRoomBooking(), bookingDates, false);

        bookingRepository.delete(booking);
    }

    private void updateRoomUnavailableDates(Room room, List<LocalDate> dates, boolean addDates) {
        if (addDates) {
            // Добавляем даты, избегая дубликатов
            Set<LocalDate> currentDates = new HashSet<>(room.getUnavailableDates());
            currentDates.addAll(dates);
            room.setUnavailableDates(new ArrayList<>(currentDates));
        } else {
            // Удаляем даты
            List<LocalDate> updatedDates = new ArrayList<>(room.getUnavailableDates());
            updatedDates.removeAll(dates);
            room.setUnavailableDates(updatedDates);
        }
        roomRepository.save(room);
    }

    private void checkDateAvailability(Room room, List<LocalDate> requestedDates) {
        Set<LocalDate> unavailableDates = new HashSet<>(room.getUnavailableDates());

        for (LocalDate date : requestedDates) {
            if (unavailableDates.contains(date)) {
                throw new IllegalStateException("Room is not available on date: " + date);
            }
        }
    }

    // Остальные методы остаются без изменений
    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date must be before or equal to check-out date and not in the past");
        }
    }

    private void checkBookingOverlap(Long bookingIdToExclude, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(roomId, checkIn, checkOut, bookingIdToExclude);
        if (!overlappingBookings.isEmpty()) {
            throw new IllegalStateException("Booking dates overlap with existing bookings for this room");
        }
    }

    public BookingResponse getBookingById(Long idBooking) {
        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));
        return bookingMapper.toResponse(booking);    }

    public List<BookingResponse> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        return bookingMapper.toResponseList(bookings);
    }
}