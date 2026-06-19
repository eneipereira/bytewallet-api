package com.bytewallet.api.services;

import com.bytewallet.api.dtos.UserRequestDTO;
import com.bytewallet.api.exceptions.BusinessException;
import com.bytewallet.api.exceptions.ResourceNotFoundException;
import com.bytewallet.api.models.User;
import com.bytewallet.api.models.Wallet;
import com.bytewallet.api.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(UserRequestDTO dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BusinessException("Email is already in use");
        }
        if (userRepository.findByDocument(dto.getDocument()).isPresent()) {
            throw new BusinessException("Document is already in use");
        }

        User user = new User(
                dto.getFullName(),
                dto.getDocument(),
                dto.getEmail(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getUserType());

        Wallet wallet = new Wallet(BigDecimal.ZERO, user);
        user.setWallet(wallet);

        return userRepository.save(user);
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }
}
