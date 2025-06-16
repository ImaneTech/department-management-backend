package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.CreateUserRequest;
import com.university.deptmgmt.department_management_backend.dto.UserDto;
import com.university.deptmgmt.department_management_backend.dto.UserResponse;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import com.university.deptmgmt.department_management_backend.repository.UserRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final DepartementRepository departementRepository;
    public final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, DepartementRepository departementRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departementRepository = departementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> allUsers() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<Departement> findDepartementById(Long id) {
        return departementRepository.findById(id);
    }

    public User createUser(CreateUserRequest dto) {
        Departement departement = departementRepository.findById(dto.getDepartementId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        // Debug output to check if departement is found
        System.out.println("Departement found: " + departement.getName() + " (ID: " + departement.getId() + ")");

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());

        // Hash the password before saving
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        user.setDepartement(departement);

        return userRepository.save(user);
    }


    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public UserResponse getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new UserResponse(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getDepartement().getId()
        );
    }

    public UserDto convertUserToUserDto(User user) {
        if (user == null) return null;

        String fullName = ((user.getFirstName() != null) ? user.getFirstName() : "") + " " +
                ((user.getLastName() != null) ? user.getLastName() : "");

        Long departementId = (user.getDepartement() != null) ? user.getDepartement().getId() : null;

        UserDto userDto = new UserDto();
        userDto.setFullName(fullName.trim());
        userDto.setEmail(user.getEmail());
        userDto.setDepartement(departementId); // <- ici maintenant c’est Long, pas String

        return userDto;
    }


    @Transactional
    public User getUserWithDepartementByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        // ⚠️ Ceci force le chargement du proxy
        Hibernate.initialize(user.getDepartement());

        return user;
    }

}

