package com.normal_authotication.auth.repo;

import com.normal_authotication.auth.entity.Employee;
import com.normal_authotication.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface Reposetry extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Employee> findByRole(Role role);
}