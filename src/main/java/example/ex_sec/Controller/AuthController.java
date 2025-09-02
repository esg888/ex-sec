package example.ex_sec.Controller;

import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class AuthController {

    private final UserService userService;

    @Autowired
    private final PasswordEncoder passwordEncoder;


    @PostMapping("/api/reg")

    public ResponseEntity<?> registerUser(@RequestBody UserEntity userEntity) {
        System.out.println("Controller go!");
        try {
            userService.save(userEntity);
            return ResponseEntity.ok().body("user registered");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    //Для теста потом убрать
    @GetMapping("/api/users")
    @PreAuthorize("hasAnyRole('ROLE_USER')")
    public List<UserEntity> getAllUsers() {
        return userService.getAllUsers();
    }
}
