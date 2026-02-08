package project.customer_support_hub.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.customer_support_hub.dto.request.CreateTicketRequest;
import project.customer_support_hub.dto.response.TicketResponse;
import project.customer_support_hub.model.Ticket;
import project.customer_support_hub.model.User;
import project.customer_support_hub.repository.TicketRepository;
import project.customer_support_hub.repository.UserRepository;
import project.customer_support_hub.utils.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketManagementService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request, Long customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .customer(customer)
                .createdAt(LocalDateTime.now())
                .build();

        Ticket saved = ticketRepository.save(ticket);
        return toTicketResponse(saved);
    }

    public List<TicketResponse> getTicketsByCustomer(Long customerId) {
        return ticketRepository.findByCustomerId(customerId).stream()
                .map(this::toTicketResponse)
                .toList();
    }

    public List<TicketResponse> getTicketsByAgent(Long agentId) {
        return userRepository.findByAgentId(agentId).stream()
                .flatMap(customer -> ticketRepository.findByCustomerId(customer.getId()).stream())
                .map(this::toTicketResponse)
                .toList();
    }

    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::toTicketResponse)
                .toList();
    }

    private TicketResponse toTicketResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .customerId(ticket.getCustomer().getId())
                .customerUsername(ticket.getCustomer().getUsername())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }

}
