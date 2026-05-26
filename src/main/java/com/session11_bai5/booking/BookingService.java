package com.session11_bai5.booking;

import com.session11_bai5.notification.NotificationService;
import com.session11_bai5.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public BookingService(BookingRepository bookingRepository,
                          UserService userService,
                          NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    public Booking createBooking(Booking booking) {
        // Kiem tra user ton tai khong (nem loi 404 neu khong co)
        userService.getUserById(booking.getUserId());

        // Kiem tra thoi gian dat lich phai trong tuong lai
        if (booking.getBookingTime().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Thoi gian dat lich phai trong tuong lai");
        }

        booking.setStatus("PENDING");
        Booking saved = bookingRepository.save(booking);

        // Gui thong bao xac nhan
        notificationService.sendBookingConfirmation(
                booking.getUserId(), "Dat lich thanh cong: " + booking.getDescription());

        return saved;
    }

    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Khong tim thay booking voi id: " + bookingId));

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }
}
