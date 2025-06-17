package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.dto.CreateUserRequest;
import com.university.deptmgmt.department_management_backend.dto.PasswordChangeRequest;
import com.university.deptmgmt.department_management_backend.dto.UserDto;
import com.university.deptmgmt.department_management_backend.dto.UserResponse;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.UserRepository;
import com.university.deptmgmt.department_management_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserController(UserService userService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // GET /users -> list all users
    @GetMapping
    public ResponseEntity<List<User>> allUsers() {
        List<User> users = userService.allUsers();
        return ResponseEntity.ok(users);
    }

    // GET /users/{id} -> get user by id
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userService.findById(id);
        return userOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /users/register -> create a new user
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody CreateUserRequest request) {
        User user = userService.createUser(request);
        UserResponse response = new UserResponse(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getDepartement() != null ? user.getDepartement().getId() : null
        );
        return ResponseEntity.ok(response);
    }

    // PUT /users/{id} -> update an existing user
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody CreateUserRequest dto) {
        Optional<User> existingUserOpt = userService.findById(id);
        if (existingUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        User existingUser = existingUserOpt.get();

        existingUser.setFirstName(dto.getFirstName());
        existingUser.setLastName(dto.getLastName());
        existingUser.setEmail(dto.getEmail());
        existingUser.setPassword(passwordEncoder.encode(dto.getPassword()));  // Hash password on update too

        userService.findDepartementById(dto.getDepartementId())
                .ifPresent(existingUser::setDepartement);

        userService.saveUser(existingUser);

        return ResponseEntity.ok(existingUser);
    }


    // DELETE /users/{id} -> delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!userService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }



    // GET /users/profile -> get current user profile
    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getCurrentUserProfile(Principal principal) {
        UserResponse profile = userService.getUserProfile(principal.getName());
        return ResponseEntity.ok(profile);
    }

    // PUT /users/profile -> update current user profile
    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            Principal principal,
            @RequestBody CreateUserRequest request) {
        User user = userService.getUserByUsername(principal.getName());

        // Update user information
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        // Update department if provided
        if (request.getDepartementId() != null) {
            userService.findDepartementById(request.getDepartementId())
                    .ifPresent(user::setDepartement);
        }

        User updatedUser = userService.saveUser(user);

        UserResponse response = new UserResponse(
                updatedUser.getEmail(),
                updatedUser.getFirstName(),
                updatedUser.getLastName(),
                updatedUser.getDepartement() != null ? updatedUser.getDepartement().getId() : null
        );

        return ResponseEntity.ok(response);
    }


    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            Principal principal,
            @RequestBody PasswordChangeRequest request) {

        System.out.println("Changement de mot de passe demandé par : " + principal.getName());
        System.out.println("CurrentPassword: " + request.getCurrentPassword());
        System.out.println("NewPassword: " + request.getNewPassword());

        User user = userService.getUserByUsername(principal.getName());

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Current password is incorrect");
        }

        userService.updatePassword(user, request.getNewPassword());

        return ResponseEntity.ok().build();
    }



}
