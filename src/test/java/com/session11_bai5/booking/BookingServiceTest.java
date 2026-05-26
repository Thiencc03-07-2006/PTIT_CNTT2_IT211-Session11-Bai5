package com.session11_bai5.booking;

import com.session11_bai5.notification.NotificationService;
import com.session11_bai5.user.User;
import com.session11_bai5.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void datLich_ThanhCong_TraVeBookingDaLuu() {
        User user = new User(1L, "Nguyen Van A", "a@test.com");
        Booking booking = new Booking(null, 1L, "Kham benh", LocalDateTime.now().plusDays(1), null);
        Booking saved = new Booking(1L, 1L, "Kham benh", LocalDateTime.now().plusDays(1), "PENDING");

        when(userService.getUserById(1L)).thenReturn(user);
        when(bookingRepository.save(any())).thenReturn(saved);

        Booking result = bookingService.createBooking(booking);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo("PENDING");
        // Kiem tra NotificationService duoc goi
        verify(notificationService).sendBookingConfirmation(any(), any());
    }

    @Test
    void datLich_KhiUserKhongTonTai_NemException() {
        Booking booking = new Booking(null, 999L, "Kham benh", LocalDateTime.now().plusDays(1), null);

        when(userService.getUserById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> bookingService.createBooking(booking))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void datLich_KhiThoiGianTrongQuaKhu_NemException() {
        User user = new User(1L, "Nguyen Van A", "a@test.com");
        Booking booking = new Booking(null, 1L, "Kham benh", LocalDateTime.now().minusDays(1), null);

        when(userService.getUserById(1L)).thenReturn(user);

        assertThatThrownBy(() -> bookingService.createBooking(booking))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void huyLich_ThanhCong_CapNhatTrangThaiCANCELLED() {
        Booking booking = new Booking(1L, 1L, "Kham benh", LocalDateTime.now().plusDays(1), "PENDING");
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);

        bookingService.cancelBooking(1L);

        verify(bookingRepository).save(any());
        assertThat(booking.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    void huyLich_KhiKhongTimThayBooking_NemException() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.cancelBooking(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void layDanhSachLichTheoUser_TraVeDanhSach() {
        List<Booking> bookings = List.of(
                new Booking(1L, 1L, "Kham benh", LocalDateTime.now().plusDays(1), "PENDING"),
                new Booking(2L, 1L, "Kham rang", LocalDateTime.now().plusDays(2), "PENDING")
        );
        when(bookingRepository.findByUserId(1L)).thenReturn(bookings);

        List<Booking> result = bookingService.getBookingsByUserId(1L);

        assertThat(result).hasSize(2);
    }
}
