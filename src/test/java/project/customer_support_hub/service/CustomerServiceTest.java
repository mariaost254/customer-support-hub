package project.customer_support_hub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import project.customer_support_hub.dto.request.CreateCustomerRequest;
import project.customer_support_hub.dto.response.UserResponse;
import project.customer_support_hub.model.Role;
import project.customer_support_hub.model.User;
import project.customer_support_hub.repository.UserRepository;
import project.customer_support_hub.utils.exception.ConflictException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserManagementService userManagementService;

    private User agent;
    private CreateCustomerRequest createCustomerRequest;

    @BeforeEach
    void setUp() {
        agent = User.builder()
                .id(1L)
                .username("agent1")
                .email("agent@test.com")
                .role(Role.AGENT)
                .build();

        createCustomerRequest = new CreateCustomerRequest();
        createCustomerRequest.setUsername("customer1");
        createCustomerRequest.setPassword("password123");
        createCustomerRequest.setEmail("customer@test.com");
        createCustomerRequest.setFullName("Test Customer");
    }

    @Test
    void createCustomer_Success() {
        // Arrange
        when(userRepository.existsByUsername("customer1")).thenReturn(false);
        when(userRepository.existsByEmail("customer@test.com")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        // Act
        UserResponse response = userManagementService.createCustomer(createCustomerRequest, 1L);

        // Assert
        assertNotNull(response);
        assertEquals("customer1", response.getUsername());
        assertEquals("customer@test.com", response.getEmail());
        assertEquals(Role.CUSTOMER, response.getRole());
        assertEquals(1L, response.getAgentId());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createCustomer_UsernameExists_ThrowsConflictException() {
        // Arrange
        when(userRepository.existsByUsername("customer1")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictException.class, () ->
                userManagementService.createCustomer(createCustomerRequest, 1L));
        verify(userRepository, never()).save(any(User.class));
    }
}
