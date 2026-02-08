package project.customer_support_hub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import project.customer_support_hub.dto.request.CreateTicketRequest;
import project.customer_support_hub.dto.response.TicketResponse;
import project.customer_support_hub.model.Role;
import project.customer_support_hub.model.Ticket;
import project.customer_support_hub.model.User;
import project.customer_support_hub.repository.TicketRepository;
import project.customer_support_hub.repository.UserRepository;
import project.customer_support_hub.utils.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TicketManagementService ticketManagementService;

    private User customer;
    private CreateTicketRequest createTicketRequest;

    @BeforeEach
    void setUp() {
        customer = User.builder()
                .id(1L)
                .username("customer1")
                .email("customer@test.com")
                .role(Role.CUSTOMER)
                .build();

        createTicketRequest = new CreateTicketRequest();
        createTicketRequest.setTitle("Test Ticket");
        createTicketRequest.setDescription("Test Description");
    }

    @Test
    void createTicket_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket ticket = invocation.getArgument(0);
            ticket.setId(1L);
            ticket.setCreatedAt(LocalDateTime.now());
            return ticket;
        });

        // Act
        TicketResponse response = ticketManagementService.createTicket(createTicketRequest, 1L);

        // Assert
        assertNotNull(response);
        assertEquals("Test Ticket", response.getTitle());
        assertEquals("Test Description", response.getDescription());
        assertEquals(1L, response.getCustomerId());
        assertEquals("customer1", response.getCustomerUsername());
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void createTicket_CustomerNotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                ticketManagementService.createTicket(createTicketRequest, 99L));
        verify(ticketRepository, never()).save(any(Ticket.class));
    }
}
