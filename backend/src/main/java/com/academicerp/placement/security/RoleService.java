package com.academicerp.placement.security;

import com.academicerp.placement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Decides the role of a logged-in Google account from the employees table:
 * employee of the admin (Outreach) department -> ADMIN, any other employee -> USER,
 * email not registered -> no role (login is rejected).
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private final EmployeeRepository employeeRepository;

    @Value("${app.admin-department}")
    private String adminDepartment;

    @Transactional(readOnly = true)
    public Optional<Role> resolveRole(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return employeeRepository.findByEmailIgnoreCase(email.trim())
                .map(e -> adminDepartment.equalsIgnoreCase(e.getDepartment().getName()) ? Role.ADMIN : Role.USER);
    }
}
