package com.session11_bai5.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void datLich_ThanhCong_TraVe201() throws Exception {
        Booking booking = new Booking(null, 1L, "Kham benh", LocalDateTime.now().plusDays(1), null);
        Booking saved = new Booking(1L, 1L, "Kham benh", LocalDateTime.now().plusDays(1), "PENDING");
        when(bookingService.createBooking(any())).thenReturn(saved);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(booking)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void datLich_KhiUserKhongTonTai_TraVe404() throws Exception {
        Booking booking = new Booking(null, 999L, "Kham benh", LocalDateTime.now().plusDays(1), null);
        when(bookingService.createBooking(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(booking)))
                .andExpect(status().isNotFound());
    }

    @Test
    void datLich_KhiThoiGianSai_TraVe400() throws Exception {
        Booking booking = new Booking(null, 1L, "Kham benh", LocalDateTime.now().minusDays(1), null);
        when(bookingService.createBooking(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(booking)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void layDanhSachLichTheoUser_TraVe200() throws Exception {
        List<Booking> bookings = List.of(
                new Booking(1L, 1L, "Kham benh", LocalDateTime.now().plusDays(1), "PENDING")
        );
        when(bookingService.getBookingsByUserId(1L)).thenReturn(bookings);

        mockMvc.perform(get("/bookings/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void huyLich_ThanhCong_TraVe204() throws Exception {
        mockMvc.perform(delete("/bookings/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void huyLich_KhiKhongTimThay_TraVe404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
                .when(bookingService).cancelBooking(999L);

        mockMvc.perform(delete("/bookings/999"))
                .andExpect(status().isNotFound());
    }
}
