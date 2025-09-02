package example.ex_sec.Service;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Repo.UserJPA;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private UserJPA userJPA;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserEntity save(UserEntity userEntity) {
        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        UserEntity savedUserEntity = userJPA.save(userEntity);
        return savedUserEntity;
    }


    public List<UserEntity> getAllUsers() {return userJPA.findAll();}
}
