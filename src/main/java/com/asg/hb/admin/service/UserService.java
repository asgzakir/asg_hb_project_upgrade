package com.asg.hb.admin.service;

import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // 📹 Get all users (non-paginated - for dropdown/selection)
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "username"));
    }

    // 📹 Get all users with pagination
    @Transactional(readOnly = true)
    public Page<User> getAllUsersPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "username"));
        return userRepository.findAll(pageable);
    }

    // 📹 Get user by ID
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    // 📹 Create new user
    @Transactional
    public User createUser(User user, String rawPassword) {
        // Check if username already exists
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(rawPassword));

        return userRepository.save(user);
    }

    // 📹 Update user without changing password
    @Transactional
    public User updateUser(User user) {
        User existing = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + user.getId()));

        existing.setFullname(user.getFullname());
        existing.setEmail(user.getEmail());
        existing.setEnabled(user.isEnabled());
        existing.setRoles(user.getRoles());
        existing.setCanApprove(user.isCanApprove());
        existing.setCanReject(user.isCanReject());

        return userRepository.save(existing);
    }

    // 📹 Update user with password change
    @Transactional
    public User updateUserWithPassword(User user, String rawPassword) {
        User existing = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + user.getId()));

        existing.setFullname(user.getFullname());
        existing.setEmail(user.getEmail());
        existing.setEnabled(user.isEnabled());
        existing.setRoles(user.getRoles());
        existing.setCanApprove(user.isCanApprove());
        existing.setCanReject(user.isCanReject());
        existing.setPassword(passwordEncoder.encode(rawPassword));

        return userRepository.save(existing);
    }

    // 📹 Delete user
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // Register new user (by admin or public)
    @Transactional
    public User registerUser(String username, String fullname, String password, String email, Set<String> roleNames) {

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setFullname(fullname);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setEnabled(true);
        user.setCanApprove(false);  // Default: no approve permission
        user.setCanReject(false);   // Default: no reject permission

        // Map string role names → Role entities
        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            // Try to find the role first
            Role role = roleRepository.findByName(roleName)
                    .orElseGet(() -> {
                        // Optional: auto-create missing role
                        Role newRole = new Role();
                        newRole.setName(roleName);
                        newRole.setDescription("Auto-created role");
                        return roleRepository.save(newRole);
                    });
            roles.add(role);
        }
        user.setRoles(roles);

        return userRepository.save(user);
    }

    // Find by username
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Check for email existence
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    // Change password
    @Transactional
    public void changePassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // Check if user has approve permission
    @Transactional(readOnly = true)
    public boolean canUserApprove(String username) {
        return userRepository.findByUsername(username)
                .map(User::isCanApprove)
                .orElse(false);
    }

    // Check if user has reject permission
    @Transactional(readOnly = true)
    public boolean canUserReject(String username) {
        return userRepository.findByUsername(username)
                .map(User::isCanReject)
                .orElse(false);
    }

    // Check if user has approve permission by user object
    public boolean canUserApprove(User user) {
        return user != null && user.isCanApprove();
    }

    // Check if user has reject permission by user object
    public boolean canUserReject(User user) {
        return user != null && user.isCanReject();
    }

    public int countUsers() {
        return (int) userRepository.count();
    };
}