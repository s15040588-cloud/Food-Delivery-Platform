package com.food.delivery.user.service;

import com.food.delivery.user.dto.AddressDto;
import com.food.delivery.user.model.Address;
import com.food.delivery.user.model.Role;
import com.food.delivery.user.model.User;
import com.food.delivery.user.repository.AddressRepository;
import com.food.delivery.user.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AddressServiceImplTest {

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AddressServiceImpl addressService;

    private User owner;
    private User admin;
    private Address address;

    @BeforeEach
    void setUp() {
        // owner
        owner = new User();
        owner.setId(1L);
        owner.setEmail("owner@example.com");
        owner.setRoles(Set.of(new Role(1L, "ROLE_USER")));

        // admin
        admin = new User();
        admin.setId(2L);
        admin.setEmail("admin@example.com");
        admin.setRoles(Set.of(new Role(2L, "ROLE_ADMIN")));

        address = new Address();
        address.setId(10L);
        address.setCity("Moscow");
        address.setStreet("Lenina");
        address.setBuilding("1A");
        address.setPostalCode("12345");
        address.setUser(owner);

        // ensure clean security context before each test
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void ensureOwnerOrAdmin_throws_when_not_authenticated() {
        // no authentication in SecurityContext
        SecurityContextHolder.clearContext();

        // Do not mock userRepository.findByEmail(...) — code should throw before repository lookup
        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> addressService.createAddress(1L, new AddressDto()));
        assertEquals("Not authenticated", ex.getMessage());
        verifyNoInteractions(addressRepository);
    }

    @Test
    void ensureOwnerOrAdmin_allows_owner() {
        // set authentication principal as owner's email
        Authentication auth = new UsernamePasswordAuthenticationToken(owner.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(addressRepository.save(any(Address.class))).thenAnswer(inv -> {
            Address a = inv.getArgument(0);
            a.setId(100L);
            return a;
        });

        AddressDto dto = new AddressDto(null, "Moscow", "Lenina", "1A", "12345");
        AddressDto saved = addressService.createAddress(1L, dto);

        assertNotNull(saved);
        assertEquals(100L, saved.getId());
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    void ensureOwnerOrAdmin_allows_admin() {
        Authentication auth = new UsernamePasswordAuthenticationToken(admin.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(addressRepository.save(any(Address.class))).thenReturn(address);

        AddressDto dto = new AddressDto(null, "Moscow", "Lenina", "1A", "12345");
        AddressDto saved = addressService.createAddress(1L, dto);

        assertNotNull(saved);
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    void createAddress_throws_when_user_not_found() {
        Authentication auth = new UsernamePasswordAuthenticationToken(admin.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        AddressDto dto = new AddressDto(null, "City", "Street", "B", "000");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> addressService.createAddress(99L, dto));
        assertEquals("User not found", ex.getMessage());
        verify(addressRepository, never()).save(any());
    }

    @Test
    void getAddresses_returns_list_for_owner() {
        Authentication auth = new UsernamePasswordAuthenticationToken(owner.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(addressRepository.findByUserId(1L)).thenReturn(List.of(address));

        List<AddressDto> list = addressService.getAddresses(1L);
        assertEquals(1, list.size());
        assertEquals("Moscow", list.get(0).getCity());
    }

    @Test
    void getAddress_not_found_throws() {
        Authentication auth = new UsernamePasswordAuthenticationToken(owner.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(addressRepository.findByIdAndUserId(999L, 1L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> addressService.getAddress(1L, 999L));
        assertEquals("Address not found", ex.getMessage());
    }

    @Test
    void updateAddress_success() {
        Authentication auth = new UsernamePasswordAuthenticationToken(owner.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(addressRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(address));
        when(addressRepository.save(any(Address.class))).thenAnswer(i -> i.getArgument(0));

        AddressDto dto = new AddressDto(10L, "SPb", "Nevsky", "2", "19000");
        AddressDto updated = addressService.updateAddress(1L, 10L, dto);

        assertEquals("SPb", updated.getCity());
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    void deleteAddress_success() {
        Authentication auth = new UsernamePasswordAuthenticationToken(owner.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(addressRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(address));

        addressService.deleteAddress(1L, 10L);
        verify(addressRepository).delete(address);
    }

    @Test
    void ensureOwnerOrAdmin_denies_non_owner_non_admin() {
        User other = new User();
        other.setId(3L);
        other.setEmail("other@example.com");
        other.setRoles(Set.of(new Role(3L, "ROLE_USER")));

        Authentication auth = new UsernamePasswordAuthenticationToken(other.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(userRepository.findByEmail(other.getEmail())).thenReturn(Optional.of(other));

        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> addressService.getAddresses(1L));
        assertEquals("Access denied: not owner or admin", ex.getMessage());
    }
}
