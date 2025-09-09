package com.example._250909_sprsecu_practice_refreshtoken.config;

import com.example._250909_sprsecu_practice_refreshtoken.dto.UserDto;
import com.example._250909_sprsecu_practice_refreshtoken.entity.User;
import com.example._250909_sprsecu_practice_refreshtoken.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("user").isEmpty()) {
            UserDto userDto = UserDto.builder()
                    .username("user")
                    .password(passwordEncoder.encode("password"))
                    .role("USER")
                    .build();
            User user = new User();
            user.setUsername(userDto.getUsername());
            user.setPassword(userDto.getPassword());
            user.setRole(userDto.getRole());
            userRepository.save(user);
        }
        if (userRepository.findByUsername("admin").isEmpty()) {
            UserDto adminDto = UserDto.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("password"))
                    .role("ADMIN")
                    .build();
            User admin = new User();
            admin.setUsername(adminDto.getUsername());
            admin.setPassword(adminDto.getPassword());
            admin.setRole(adminDto.getRole());
            userRepository.save(admin);
        }
    }
}
