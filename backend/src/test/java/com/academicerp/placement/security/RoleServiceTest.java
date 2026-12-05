package com.academicerp.placement.security;

import com.academicerp.placement.entity.Department;
import com.academicerp.placement.entity.Employee;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/** Email -> role mapping. Test employees are inserted inside the (rolled back) transaction. */
@SpringBootTest
@Transactional
class RoleServiceTest {

    @Autowired
    private RoleService roleService;

    @Autowired
    private EntityManager em;

    @BeforeEach
    void setUp() {
        em.persist(employee("outreach.test@test.com", "Outreach"));
        em.persist(employee("accounts.test@test.com", "Accounts"));
        em.flush();
    }

    private Employee employee(String email, String departmentName) {
        Department department = em.createQuery("select d from Department d where d.name = :n", Department.class)
                .setParameter("n", departmentName).getSingleResult();
        return Employee.builder().firstName("Test").email(email).department(department).build();
    }

    @Test
    void outreachEmployee_isAdmin() {
        assertThat(roleService.resolveRole("outreach.test@test.com")).contains(Role.ADMIN);
    }

    @Test
    void otherEmployee_isUser() {
        assertThat(roleService.resolveRole("accounts.test@test.com")).contains(Role.USER);
    }

    @Test
    void emailMatch_isCaseInsensitive() {
        assertThat(roleService.resolveRole("  Outreach.Test@TEST.com ")).contains(Role.ADMIN);
    }

    @Test
    void unknownOrBlankEmail_hasNoRole() {
        assertThat(roleService.resolveRole("stranger@test.com")).isEmpty();
        assertThat(roleService.resolveRole("")).isEmpty();
        assertThat(roleService.resolveRole(null)).isEmpty();
    }
}
