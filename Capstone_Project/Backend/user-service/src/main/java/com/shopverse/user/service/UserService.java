package com.shopverse.user.service;

import com.shopverse.user.dto.*;
import com.shopverse.user.entity.Address;
import com.shopverse.user.entity.UserProfile;
import com.shopverse.user.repository.AddressRepository;
import com.shopverse.user.repository.UserProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;

    public UserService(
            UserProfileRepository profileRepository,
            AddressRepository addressRepository) {

        this.profileRepository = profileRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional
    public ProfileResponse createProfile(
            AuthUser user,
            ProfileRequest request) {

        if (profileRepository.existsById(user.id())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Profile already exists");
        }

        UserProfile profile = new UserProfile();

        profile.setUserId(user.id());
        profile.setName(request.name());
        profile.setEmail(user.email());
        profile.setPhone(request.phone());

        return toProfileResponse(
                profileRepository.saveAndFlush(profile));
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(AuthUser user) {

        return toProfileResponse(findProfile(user.id()));
    }

    @Transactional
    public ProfileResponse updateProfile(
            AuthUser user,
            ProfileRequest request) {

        UserProfile profile = lockProfile(user.id());

        profile.setName(request.name());
        profile.setPhone(request.phone());

        return toProfileResponse(
                profileRepository.saveAndFlush(profile));
    }

    @Transactional
    public AddressResponse addAddress(
            AuthUser user,
            AddressRequest request) {

        lockProfile(user.id());

        boolean firstAddress = !addressRepository.existsByUserId(user.id());

        boolean makeDefault = firstAddress || request.defaultAddress();

        if (makeDefault) {
            clearDefaultAddresses(user.id());
        }

        Address address = new Address();

        address.setUserId(user.id());

        applyAddress(address, request);

        address.setDefaultAddress(makeDefault);

        return toAddressResponse(
                addressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(AuthUser user) {

        findProfile(user.id());

        return addressRepository
                .findAllByUserIdOrderByIdAsc(user.id())
                .stream()
                .map(this::toAddressResponse)
                .toList();
    }

    @Transactional
    public AddressResponse updateAddress(
            AuthUser user,
            Long addressId,
            AddressRequest request) {

        lockProfile(user.id());

        Address address = findAddress(addressId, user.id());

        boolean makeDefault = address.isDefaultAddress()
                || request.defaultAddress();

        if (makeDefault) {
            clearDefaultAddresses(user.id());
        }

        applyAddress(address, request);

        address.setDefaultAddress(makeDefault);

        return toAddressResponse(
                addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(
            AuthUser user,
            Long addressId) {

        lockProfile(user.id());

        Address address = findAddress(addressId, user.id());

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);
        addressRepository.flush();

        if (wasDefault) {

            List<Address> remaining = addressRepository
                    .findAllByUserIdOrderByIdAsc(user.id());

            if (!remaining.isEmpty()) {

                Address replacement = remaining.get(0);

                replacement.setDefaultAddress(true);

                addressRepository.save(replacement);
            }
        }
    }

    @Transactional
    public AddressResponse setDefaultAddress(
            AuthUser user,
            Long addressId) {

        lockProfile(user.id());

        Address address = findAddress(addressId, user.id());

        clearDefaultAddresses(user.id());

        address.setDefaultAddress(true);

        return toAddressResponse(
                addressRepository.save(address));
    }

    private UserProfile findProfile(Long userId) {

        return profileRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User profile not found"));
    }

    private UserProfile lockProfile(Long userId) {

        return profileRepository.findForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Create your user profile first"));
    }

    private Address findAddress(
            Long addressId,
            Long userId) {

        return addressRepository
                .findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"));
    }

    private void clearDefaultAddresses(Long userId) {

        List<Address> addresses = addressRepository
                .findAllByUserIdOrderByIdAsc(userId);

        for (Address address : addresses) {
            address.setDefaultAddress(false);
        }

        addressRepository.saveAll(addresses);
    }

    private void applyAddress(
            Address address,
            AddressRequest request) {

        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setAddressLine(request.addressLine());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());
        address.setAddressType(request.addressType());
    }

    private ProfileResponse toProfileResponse(
            UserProfile profile) {

        return new ProfileResponse(
                profile.getUserId(),
                profile.getName(),
                profile.getEmail(),
                profile.getPhone(),
                profile.getCreatedAt(),
                profile.getUpdatedAt());
    }

    private AddressResponse toAddressResponse(
            Address address) {

        return new AddressResponse(
                address.getId(),
                address.getUserId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType(),
                address.isDefaultAddress());
    }
}