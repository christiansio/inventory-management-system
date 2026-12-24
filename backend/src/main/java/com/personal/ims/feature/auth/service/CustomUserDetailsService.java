package com.personal.ims.feature.auth.service;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.personal.ims.feature.auth.entity.User;
import com.personal.ims.feature.auth.repository.RolePermissionRepository;
import com.personal.ims.feature.auth.repository.UserRepository;
import com.personal.ims.feature.auth.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RolePermissionRepository rolePermissionRepository;

    // Adapt the User entity to Spring Security's UserDetails principal using email
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return buildUserDetails(user);

    }

    // Adapt the User entity to Spring Security's UserDetails principal using userId
    public CustomUserDetails loadByUserId(Long userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId).orElseThrow(() -> new UsernameNotFoundException("User not found."));

        return buildUserDetails(user);
    }

    private CustomUserDetails buildUserDetails(User user) {

        // get the permissions from the role of the current user
        // get the permission code name of each role permission and
        // convert into Spring security authority
        // by using .map
        Collection<? extends GrantedAuthority> authorities = rolePermissionRepository.findByRole(user.getRole())
                .stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission().name()))
                .toList();

        return new CustomUserDetails(user, authorities);

    }
}
