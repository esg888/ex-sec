package example.ex_sec;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reg")
public class AuthController {

     private final UserService userService;

    @Autowired
    private final PasswordEncoder passwordEncoder;


    @PostMapping
    public ResponseEntity<?> registerUser(@RequestBody UserEntity userEntity) {
      System.out.println("Controller go!");
        try {
            userService.save(userEntity);
            return ResponseEntity.ok().body("user registered");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
