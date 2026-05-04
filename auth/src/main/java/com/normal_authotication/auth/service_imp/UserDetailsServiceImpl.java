package com.normal_authotication.auth.service_imp;

import com.normal_authotication.auth.entity.Employee;
import com.normal_authotication.auth.repo.Reposetry;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;

// @Service removed — registered as a bean via ApplicationConfig
public class UserDetailsServiceImpl implements UserDetailsService {

    private final Reposetry reposetry;

    public UserDetailsServiceImpl(Reposetry reposetry) {
        this.reposetry = reposetry;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Employee employee = reposetry.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new User(
                employee.getEmail(),
                employee.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + employee.getRole().name()))
        );
    }
}