package project.customer_support_hub.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import project.customer_support_hub.model.Role;
import project.customer_support_hub.model.User;
import project.customer_support_hub.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create or update Admin
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@system.com")
                    .fullName("System Administrator")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        // Create or update Agent
        User agent = userRepository.findByUsername("agent1").orElse(null);
        if (agent == null) {
            agent = User.builder()
                    .username("agent1")
                    .password(passwordEncoder.encode("agent123"))
                    .email("agent1@system.com")
                    .fullName("Support Agent")
                    .role(Role.AGENT)
                    .build();
            agent = userRepository.save(agent);
        } else {
            agent.setPassword(passwordEncoder.encode("agent123"));
            agent = userRepository.save(agent);
        }

        // Create or update Customer
        User customer = userRepository.findByUsername("customer1").orElse(null);
        if (customer == null) {
            customer = User.builder()
                    .username("customer1")
                    .password(passwordEncoder.encode("customer123"))
                    .email("customer1@system.com")
                    .fullName("Test Customer")
                    .role(Role.CUSTOMER)
                    .agent(agent)
                    .build();
            userRepository.save(customer);
        } else {
            customer.setPassword(passwordEncoder.encode("customer123"));
            userRepository.save(customer);
        }
    }
}
