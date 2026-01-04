package com.prueba.msvc.oauth.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.prueba.msvc.oauth.models.User;

@Service
public class UsersService implements UserDetailsService {

    @Autowired
    private WebClient webClient;

    private final Logger logger = LoggerFactory.getLogger(UsersService.class);

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("Loading user by username: {}", username);
        Map<String, String> params = new HashMap<>();
        params.put("username", username);
        try {
            User user = webClient.get()
                    .uri("/username/{username}", params)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(User.class)
                    .block();
            List<GrantedAuthority> roles = user.getRoles().stream()
                    .map(role ->  new SimpleGrantedAuthority(role.getName()))
                    .collect(Collectors.toList());
            org.springframework.security.core.userdetails.User userDetails = new org.springframework.security.core.userdetails.User(
                    user.getUsername(),
                    user.getPassword(),
                    user.getEnabled(),
                    true,
                    true,
                    true,
                    roles);
                    logger.info("User found: {}", userDetails.getUsername());
            return userDetails;
        } catch (WebClientResponseException e) {
            logger.error("Error fetching user: {}", username);
            throw new UsernameNotFoundException("User not found"+ username + " en la bd" );
        }
    }

}
