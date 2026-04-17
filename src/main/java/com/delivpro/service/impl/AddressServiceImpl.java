// service/impl/AddressServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.AddressRequest;
import com.delivpro.dto.response.AddressResponse;
import com.delivpro.exception.BusinessException;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.model.CustomerAddress;
import com.delivpro.model.User;
import com.delivpro.repository.CustomerAddressRepository;
import com.delivpro.repository.UserRepository;
import com.delivpro.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final CustomerAddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AddressResponse addAddress(Long customerId, AddressRequest request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getIsDefault()) {
            addressRepository.clearDefaultAddress(customerId);
        }

        CustomerAddress address = CustomerAddress.builder()
                .customer(customer)
                .label(request.getLabel())
                .addressLine(request.getAddressLine())
                .landmark(request.getLandmark())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(request.getIsDefault())
                .isActive(true)
                .build();

        return toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long customerId, Long addressId, AddressRequest request) {
        CustomerAddress address = addressRepository.findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (request.getIsDefault()) {
            addressRepository.clearDefaultAddress(customerId);
        }

        address.setLabel(request.getLabel());
        address.setAddressLine(request.getAddressLine());
        address.setLandmark(request.getLandmark());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
        address.setIsDefault(request.getIsDefault());

        return toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Long customerId, Long addressId) {
        CustomerAddress address = addressRepository.findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        address.setIsActive(false);
        addressRepository.save(address);
    }

    @Override
    public List<AddressResponse> getAddresses(Long customerId) {
        return addressRepository
                .findByCustomerIdAndIsActiveTrueOrderByIsDefaultDesc(customerId)
                .stream().map(this::toResponse).toList();
    }

    private AddressResponse toResponse(CustomerAddress address) {
        return AddressResponse.builder()
                .id(address.getId())
                .label(address.getLabel())
                .addressLine(address.getAddressLine())
                .landmark(address.getLandmark())
                .latitude(address.getLatitude())
                .longitude(address.getLongitude())
                .isDefault(address.getIsDefault())
                .build();
    }
}