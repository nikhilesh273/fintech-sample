package com.fintech.app.security;

import com.fintech.app.exception.ApiException;
import com.fintech.app.model.User;
import com.fintech.app.repository.UserRepository;
import com.fintech.app.model.enums.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {

        User user = userRepository.findByEmailOrMobile(identifier, identifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UsernameNotFoundException("User not activated");
        }


        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("USER")
                .build();
    }

    public User getUserByIdentifier(String identifier) {
        return userRepository.findByEmailOrMobile(identifier, identifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}