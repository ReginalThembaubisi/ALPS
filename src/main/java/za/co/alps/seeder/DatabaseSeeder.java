package za.co.alps.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import za.co.alps.entity.User;
import za.co.alps.entity.enums.Role;
import za.co.alps.repository.UserRepository;

import java.util.Optional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
    }

    private void seedUsers() {
        Optional<User> adminOpt = userRepository.findByEmail("admin@alps.co.za");
        if (adminOpt.isEmpty()) {
            User admin = User.builder()
                    .firstName("Default")
                    .lastName("Admin")
                    .email("admin@alps.co.za")
                    .password(passwordEncoder.encode("admin123")) // encoded password
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin user seeded.");
        } else {
            System.out.println("Default admin user already exists.");
        }
    }
}
