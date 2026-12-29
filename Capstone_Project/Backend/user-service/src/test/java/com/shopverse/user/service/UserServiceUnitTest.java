package com.shopverse.user.service;

import com.shopverse.user.dto.*;
import com.shopverse.user.entity.Address;
import com.shopverse.user.entity.UserProfile;
import com.shopverse.user.repository.AddressRepository;
import com.shopverse.user.repository.UserProfileRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

    @Mock
    private UserProfileRepository profileRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private AuthUser user;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {

        when(user.id()).thenReturn(1L);
    }

    private UserProfile createProfile() {

        UserProfile profile = new UserProfile();

        profile.setUserId(1L);
        profile.setName("Test Customer");
        profile.setEmail("customer@example.com");
        profile.setPhone("9876543210");

        return profile;
    }

    private Address createAddress(boolean defaultAddress) {

        Address address = new Address();

        address.setUserId(1L);
        address.setFullName("Test Customer");
        address.setPhone("9876543210");
        address.setAddressLine("Test Address");
        address.setCity("Vijayawada");
        address.setState("Andhra Pradesh");
        address.setPostalCode("520001");
        address.setCountry("India");
        address.setDefaultAddress(defaultAddress);

        return address;
    }

    @Test
    void createProfileSuccessfully() {

        ProfileRequest request = mock(ProfileRequest.class);

        when(user.email())
                .thenReturn("customer@example.com");

        when(request.name())
                .thenReturn("Test Customer");

        when(request.phone())
                .thenReturn("9876543210");

        when(profileRepository.existsById(1L))
                .thenReturn(false);

        when(profileRepository.saveAndFlush(any(UserProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertNotNull(
                userService.createProfile(user, request));

        ArgumentCaptor<UserProfile> captor = ArgumentCaptor.forClass(UserProfile.class);

        verify(profileRepository).saveAndFlush(captor.capture());

        UserProfile savedProfile = captor.getValue();

        assertEquals(1L, savedProfile.getUserId());
        assertEquals("Test Customer", savedProfile.getName());
        assertEquals(
                "customer@example.com",
                savedProfile.getEmail());
    }

    @Test
    void rejectDuplicateProfile() {

        when(profileRepository.existsById(1L))
                .thenReturn(true);

        ProfileRequest request = mock(ProfileRequest.class);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.createProfile(user, request));

        assertEquals(409, exception.getStatusCode().value());

        verify(profileRepository, never())
                .saveAndFlush(any(UserProfile.class));
    }

    @Test
    void retrieveExistingProfile() {

        UserProfile profile = createProfile();

        when(profileRepository.findById(1L))
                .thenReturn(Optional.of(profile));

        assertNotNull(userService.getProfile(user));

        verify(profileRepository).findById(1L);
    }

    @Test
    void rejectMissingProfile() {

        when(profileRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getProfile(user));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void updateProfileSuccessfully() {

        UserProfile profile = createProfile();

        ProfileRequest request = mock(ProfileRequest.class);

        when(profileRepository.findForUpdate(1L))
                .thenReturn(Optional.of(profile));

        when(request.name())
                .thenReturn("Updated Customer");

        when(request.phone())
                .thenReturn("9123456780");

        when(profileRepository.saveAndFlush(profile))
                .thenReturn(profile);

        assertNotNull(
                userService.updateProfile(user, request));

        assertEquals("Updated Customer", profile.getName());
        assertEquals("9123456780", profile.getPhone());

        verify(profileRepository).saveAndFlush(profile);
    }

    @Test
    void firstAddressBecomesDefaultAutomatically() {

        AddressRequest request = mock(AddressRequest.class);

        when(profileRepository.findForUpdate(1L))
                .thenReturn(Optional.of(createProfile()));

        when(addressRepository.existsByUserId(1L))
                .thenReturn(false);

        when(addressRepository.findAllByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        when(addressRepository.save(any(Address.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertNotNull(userService.addAddress(user, request));

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);

        verify(addressRepository).save(captor.capture());

        assertTrue(captor.getValue().isDefaultAddress());
    }

    @Test
    void secondAddressCanBeNonDefault() {

        AddressRequest request = mock(AddressRequest.class);

        when(profileRepository.findForUpdate(1L))
                .thenReturn(Optional.of(createProfile()));

        when(addressRepository.existsByUserId(1L))
                .thenReturn(true);

        when(request.defaultAddress())
                .thenReturn(false);

        when(addressRepository.save(any(Address.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertNotNull(userService.addAddress(user, request));

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);

        verify(addressRepository).save(captor.capture());

        assertFalse(captor.getValue().isDefaultAddress());
    }

    @Test
    void rejectAccessToAnotherCustomersAddress() {

        AddressRequest request = mock(AddressRequest.class);

        when(profileRepository.findForUpdate(1L))
                .thenReturn(Optional.of(createProfile()));

        when(addressRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateAddress(
                        user, 99L, request));

        assertEquals(404, exception.getStatusCode().value());

        verify(addressRepository, never())
                .save(any(Address.class));
    }

    @Test
    void assignReplacementAfterDeletingDefaultAddress() {

        Address oldAddress = createAddress(true);
        Address replacement = createAddress(false);

        when(profileRepository.findForUpdate(1L))
                .thenReturn(Optional.of(createProfile()));

        when(addressRepository.findByIdAndUserId(2L, 1L))
                .thenReturn(Optional.of(oldAddress));

        when(addressRepository.findAllByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(replacement));

        userService.deleteAddress(user, 2L);

        verify(addressRepository).delete(oldAddress);
        verify(addressRepository).flush();
        verify(addressRepository).save(replacement);

        assertTrue(replacement.isDefaultAddress());
    }

    @Test
    void changeDefaultAddressSuccessfully() {

        Address oldAddress = createAddress(true);
        Address newAddress = createAddress(false);

        when(profileRepository.findForUpdate(1L))
                .thenReturn(Optional.of(createProfile()));

        when(addressRepository.findByIdAndUserId(3L, 1L))
                .thenReturn(Optional.of(newAddress));

        when(addressRepository.findAllByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(oldAddress, newAddress));

        when(addressRepository.save(newAddress))
                .thenReturn(newAddress);

        assertNotNull(
                userService.setDefaultAddress(user, 3L));

        assertFalse(oldAddress.isDefaultAddress());
        assertTrue(newAddress.isDefaultAddress());

        verify(addressRepository).save(newAddress);
    }
}