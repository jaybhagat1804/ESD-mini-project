package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Employee;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByEmailIgnoreCase(String email);
}
