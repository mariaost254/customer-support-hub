package project.customer_support_hub.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import project.customer_support_hub.dto.request.CreateTicketRequest;
import project.customer_support_hub.dto.response.TicketResponse;
import project.customer_support_hub.dto.response.UserResponse;
import project.customer_support_hub.service.TicketManagementService;
import project.customer_support_hub.service.UserManagementService;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketManagementController {

    private final TicketManagementService ticketManagementService;
    private final UserManagementService userManagementService;

    // CUSTOMER creates a ticket
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse customer = userManagementService.getUserByUsername(userDetails.getUsername());
        TicketResponse ticket = ticketManagementService.createTicket(request, customer.getId());
        return new ResponseEntity<>(ticket, HttpStatus.CREATED);
    }

    // CUSTOMER gets their own tickets
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<List<TicketResponse>> getMyTickets(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse customer = userManagementService.getUserByUsername(userDetails.getUsername());
        List<TicketResponse> tickets = ticketManagementService.getTicketsByCustomer(customer.getId());
        return ResponseEntity.ok(tickets);
    }

    // AGENT gets tickets from their customers
    @GetMapping("/customers")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<List<TicketResponse>> getCustomerTickets(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse agent = userManagementService.getUserByUsername(userDetails.getUsername());
        List<TicketResponse> tickets = ticketManagementService.getTicketsByAgent(agent.getId());
        return ResponseEntity.ok(tickets);
    }

    // Admin gets all the tickets in the system
    @GetMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TicketResponse>> getAllSystemTickets(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<TicketResponse> tickets = ticketManagementService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }
}
