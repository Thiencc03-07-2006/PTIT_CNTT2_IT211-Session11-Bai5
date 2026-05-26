package com.session11_bai5.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void guiThongBao_ThanhCong_LuuVaTraVeThongBao() {
        Notification saved = new Notification(1L, 1L, "Dat lich thanh cong", "EMAIL", LocalDateTime.now());
        when(notificationRepository.save(any())).thenReturn(saved);

        Notification result = notificationService.sendBookingConfirmation(1L, "Dat lich thanh cong");

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo("EMAIL");
    }

    @Test
    void layDanhSachThongBaoTheoUser_TraVeDanhSach() {
        List<Notification> notifications = List.of(
                new Notification(1L, 1L, "Dat lich thanh cong", "EMAIL", LocalDateTime.now()),
                new Notification(2L, 1L, "Nhac nho lich hen", "SMS", LocalDateTime.now())
        );
        when(notificationRepository.findByUserId(1L)).thenReturn(notifications);

        List<Notification> result = notificationService.getNotificationsByUserId(1L);

        assertThat(result).hasSize(2);
    }

    @Test
    void layDanhSachThongBaoTheoUser_KhiChuaCo_TraVeDanhSachRong() {
        when(notificationRepository.findByUserId(99L)).thenReturn(List.of());

        List<Notification> result = notificationService.getNotificationsByUserId(99L);

        assertThat(result).isEmpty();
    }
}
