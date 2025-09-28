package com.food.delivery.user.repository;

import com.food.delivery.user.model.Role;
import com.food.delivery.user.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@Tag("integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserRepositoryIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EntityManager entityManager;

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @AfterAll
    void tearDownAll() {
        if (POSTGRES != null && POSTGRES.isRunning()) {
            POSTGRES.stop();
        }
    }

    @Test
    @Transactional
    void whenSaveUserWithRole_thenRoleIsPersistedAndLinked() {
        Role role = new Role();
        role.setName("ROLE_USER");
        role = roleRepository.save(role);

        User user = new User();
        user.setUsername("intuser");
        user.setEmail("int@example.com");
        user.setPassword("pass");
        user.getRoles().add(role);

        User saved = userRepository.save(user);
        entityManager.flush();
        entityManager.clear();

        Optional<User> loaded = userRepository.findById(saved.getId());
        assertTrue(loaded.isPresent());
        assertEquals(1, loaded.get().getRoles().size());
        assertEquals("ROLE_USER", loaded.get().getRoles().iterator().next().getName());
    }

    @Test
    @Transactional
    void whenSaveDuplicateEmail_thenConstraintViolation() {
        User user1 = new User();
        user1.setUsername("u1");
        user1.setEmail("dupe@example.com");
        user1.setPassword("p1");
        userRepository.save(user1);
        entityManager.flush();

        User user2 = new User();
        user2.setUsername("u2");
        user2.setEmail("dupe@example.com"); // duplicate
        user2.setPassword("p2");

        assertThrows(PersistenceException.class, () -> {
            userRepository.save(user2);
            entityManager.flush();
        });
    }
}
