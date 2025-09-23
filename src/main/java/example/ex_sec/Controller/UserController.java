package example.ex_sec.Controller;
import example.ex_sec.DTO.UserRequest;
import example.ex_sec.DTO.UserResponse;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Mapper.UserMapper;
import example.ex_sec.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    // Получить всех пользователей
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Получить пользователя по idBookingResponse
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(@PathVariable("id") Long id) {
        return userMapper.toResponse(userService.findById(id));
    }

    // Обновить пользователя по idBookingResponse
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateUser(@PathVariable("id") Long id, @RequestBody @Valid UserRequest userRequest) {
        UserEntity updated = userService.updateUser(id, userRequest, userMapper);
        return userMapper.toResponse(updated);
    }

    // Удалить пользователя по idBookingResponse
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(@PathVariable("id") Long id) {
        userService.deleteUser(id);
    }
}