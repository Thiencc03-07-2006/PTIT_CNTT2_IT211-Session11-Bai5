package com.session11_bai5.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void taoUser_ThanhCong() {
        User user = new User(null, "Nguyen Van A", "a@test.com");
        User saved = new User(1L, "Nguyen Van A", "a@test.com");
        when(userRepository.save(user)).thenReturn(saved);

        User result = userService.createUser(user);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Nguyen Van A");
    }

    @Test
    void layUserTheoId_KhiUserTonTai_TraVeUser() {
        User user = new User(1L, "Nguyen Van A", "a@test.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertThat(result.getName()).isEqualTo("Nguyen Van A");
        assertThat(result.getEmail()).isEqualTo("a@test.com");
    }

    @Test
    void layUserTheoId_KhiUserKhongTonTai_NemException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void layTatCaUser_TraVeDanhSach() {
        List<User> users = List.of(
                new User(1L, "Nguyen Van A", "a@test.com"),
                new User(2L, "Tran Van B", "b@test.com")
        );
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertThat(result).hasSize(2);
    }
}
