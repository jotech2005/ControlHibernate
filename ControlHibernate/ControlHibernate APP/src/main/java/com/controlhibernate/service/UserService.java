package com.controlhibernate.service;

import com.controlhibernate.model.AppUser;
import com.controlhibernate.persistence.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * User service backed by the database (Hibernate).
 */
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
        this.repository.seedDefaults();
    }

    public boolean isValid(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        Optional<AppUser> user = repository.findByUsername(username);
        if (user.isEmpty()) {
            return false;
        }
        // Admin admite admin123 o ADMIN123
        if ("admin".equalsIgnoreCase(username) && password.equalsIgnoreCase("admin123")) {
            return true;
        }
        return password.equals(user.get().getPassword());
    }

    public boolean isAdmin(String username) {
        return repository.findByUsername(username)
                .map(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .orElse(false);
    }

    public Optional<String> addUser(String username, String password, String role) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.of("Usuario y contrasena requeridos");
        }
        if (repository.findByUsername(username).isPresent()) {
            return Optional.of("El usuario ya existe");
        }
        String normalizedRole = "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER";
        repository.save(new AppUser(null, username, password, normalizedRole, LocalDateTime.now()));
        return Optional.empty();
    }

    public Optional<String> updateUser(String username, String password, String role) {
        Optional<AppUser> existingOpt = repository.findByUsername(username);
        if (existingOpt.isEmpty()) {
            return Optional.of("Usuario no existe");
        }
        AppUser existing = existingOpt.get();
        if ("admin".equalsIgnoreCase(username) && !"ADMIN".equalsIgnoreCase(role)) {
            return Optional.of("El admin debe mantener rol ADMIN");
        }
        String normalizedRole = "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER";
        String newPass = (password == null || password.isBlank()) ? existing.getPassword() : password;
        existing.setRole(normalizedRole);
        existing.setPassword(newPass);
        repository.save(existing);
        return Optional.empty();
    }

    public Optional<String> deleteUser(String username) {
        if ("admin".equalsIgnoreCase(username)) {
            return Optional.of("No se puede eliminar el admin principal");
        }
        boolean removed = repository.deleteByUsername(username);
        if (!removed) {
            return Optional.of("Usuario no existe");
        }
        return Optional.empty();
    }

    public List<AppUser> listUsersLatestFirst() {
        return repository.listLatestFirst();
    }
}
