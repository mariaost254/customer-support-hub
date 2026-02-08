package project.customer_support_hub.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import project.customer_support_hub.dto.request.CreateCustomerRequest;
import project.customer_support_hub.dto.request.UpdateProfileRequest;
import project.customer_support_hub.dto.response.UserResponse;
import project.customer_support_hub.service.UserManagementService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserManagementController {

    private final UserManagementService userManagementService;

    // AGENT creates a customer under themselves
    @PostMapping("/customers")
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse agent = userManagementService.getUserByUsername(userDetails.getUsername());
        UserResponse customer = userManagementService.createCustomer(request, agent.getId());
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    // AGENT gets all their customers
    @GetMapping("/customers")
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getMyCustomers(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse agent = userManagementService.getUserByUsername(userDetails.getUsername());
        List<UserResponse> customers = userManagementService.getCustomersByAgent(agent.getId());
        return ResponseEntity.ok(customers);
    }

    // ANY gets their own profile
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse user = userManagementService.getUserByUsername(userDetails.getUsername());
        return ResponseEntity.ok(user);
    }

    // ANY updates their own profile
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse currentUser = userManagementService.getUserByUsername(userDetails.getUsername());
        UserResponse updated = userManagementService.updateProfile(currentUser.getId(), request);
        return ResponseEntity.ok(updated);
    }

    // ADMIN gets all agents
    @GetMapping("/agents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllAgents() {
        List<UserResponse> agents = userManagementService.getAllAgents();
        return ResponseEntity.ok(agents);
    }

    // ADMIN gets customers of a specific agent
    @GetMapping("/agents/{agentId}/customers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getCustomersByAgentId(@PathVariable Long agentId) {
        List<UserResponse> customers = userManagementService.getCustomersByAgent(agentId);
        return ResponseEntity.ok(customers);
    }

    // ADMIN gets all users - customers and agents
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userManagementService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // ADMIN gets any user by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userManagementService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // ADMIN updates any user profile
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserResponse updated = userManagementService.updateProfile(id, request);
        return ResponseEntity.ok(updated);
    }
}
