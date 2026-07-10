package com.owasp.lab.service;

import com.owasp.lab.model.User;
import com.owasp.lab.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private UserService userService;

    private User alice;

    @BeforeEach
    void setUp() {
        alice = new User("alice", "$2a$10$hashedvalue", "alice@example.com", "USER", 100.0);
        alice.setId(1L);
    }

    @Test
    void findByUsernameUnsafe_returnsMatchingUsers_viaParameterizedQuery() {
        when(entityManager.createNativeQuery(anyString(), eq(User.class))).thenReturn(query);
        when(query.setParameter("username", "alice")).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(alice));

        List<User> result = userService.findByUsernameUnsafe("alice");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("alice");
        // Confirms the query is bound via a named parameter, not string concatenation
        verify(query).setParameter("username", "alice");
    }

    @Test
    void findByUsernameUnsafe_returnsEmptyList_whenQueryThrows() {
        when(entityManager.createNativeQuery(anyString(), eq(User.class)))
                .thenThrow(new RuntimeException("simulated DB error"));

        List<User> result = userService.findByUsernameUnsafe("bob");

        assertThat(result).isEmpty();
    }

    @Test
    void findByUsernameUnsafe_handlesNullInputWithoutThrowing() {
        when(entityManager.createNativeQuery(anyString(), eq(User.class))).thenReturn(query);
        when(query.setParameter("username", (String) null)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        List<User> result = userService.findByUsernameUnsafe(null);

        assertThat(result).isEmpty();
    }

    @Test
    void loginUnsafe_returnsUser_whenPasswordMatchesHash() {
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(entityManager.createNativeQuery(anyString(), eq(User.class))).thenReturn(query);
        when(query.setParameter("username", "alice")).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(alice));
        when(encoder.matches("correct-password", alice.getPassword())).thenReturn(true);

        User result = userService.loginUnsafe("alice", "correct-password", encoder);

        assertThat(result).isEqualTo(alice);
    }

    @Test
    void loginUnsafe_returnsNull_whenPasswordDoesNotMatch() {
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(entityManager.createNativeQuery(anyString(), eq(User.class))).thenReturn(query);
        when(query.setParameter("username", "alice")).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(alice));
        when(encoder.matches("wrong-password", alice.getPassword())).thenReturn(false);

        User result = userService.loginUnsafe("alice", "wrong-password", encoder);

        assertThat(result).isNull();
    }

    @Test
    void loginUnsafe_returnsNull_whenNoUserFound() {
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(entityManager.createNativeQuery(anyString(), eq(User.class))).thenReturn(query);
        when(query.setParameter("username", "ghost")).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        User result = userService.loginUnsafe("ghost", "anything", encoder);

        assertThat(result).isNull();
        verifyNoInteractions(encoder);
    }

    @Test
    void save_delegatesToRepository() {
        when(userRepository.save(alice)).thenReturn(alice);

        User result = userService.save(alice);

        assertThat(result).isEqualTo(alice);
        verify(userRepository, times(1)).save(alice);
    }

    @Test
    void findByIdUnsafe_returnsUser_whenPresent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(alice));

        User result = userService.findByIdUnsafe(1L);

        assertThat(result).isEqualTo(alice);
    }

    @Test
    void findByIdUnsafe_returnsNull_whenAbsent() {
        // NOTE: this method intentionally has no ownership/authorization check
        // (tracked as an IDOR finding in SECURITY_ASSESSMENT_REPORT.md).
        // This test only verifies the not-found branch; it does not assert
        // access-control behavior.
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        User result = userService.findByIdUnsafe(999L);

        assertThat(result).isNull();
    }

    @Test
    void findAll_returnsAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(alice));

        List<User> result = userService.findAll();

        assertThat(result).hasSize(1).containsExactly(alice);
    }
}
