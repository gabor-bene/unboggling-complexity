package com.unboggling;

import com.unboggling.model.User;
import com.unboggling.model.Room;
import com.unboggling.repositories.UserRepository;
import com.unboggling.repositories.RoomRepository;
import java.math.BigDecimal;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class UnbogglingComplexityApplication {
    public static void main(String[] args) {
        SpringApplication.run(UnbogglingComplexityApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, RoomRepository roomRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User(null, "Alice"));
                userRepository.save(new User(null, "Bob"));
            }
            if (roomRepository.count() == 0) {
                roomRepository.save(new Room(null, "Room A", BigDecimal.TEN));
                roomRepository.save(new Room(null, "Room B", BigDecimal.TEN));
            }
        };
    }
}
