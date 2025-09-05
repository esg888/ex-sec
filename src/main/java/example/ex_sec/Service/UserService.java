package example.ex_sec.Service;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Repo.UserJPA;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserJPA userJPA;
    private final PasswordEncoder passwordEncoder;

    public UserEntity save(UserEntity userEntity) {
        // null
        if (userEntity.getPassword() == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        // Кодируем
        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        return userJPA.save(userEntity);
    }

    public List<UserEntity> getAllUsers() {
        return userJPA.findAll();
    }
}