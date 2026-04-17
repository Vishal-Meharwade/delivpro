// service/AddressService.java
package com.delivpro.service;

import com.delivpro.dto.request.AddressRequest;
import com.delivpro.dto.response.AddressResponse;
import java.util.List;

public interface AddressService {
    AddressResponse addAddress(Long customerId, AddressRequest request);
    AddressResponse updateAddress(Long customerId, Long addressId, AddressRequest request);
    void deleteAddress(Long customerId, Long addressId);
    List<AddressResponse> getAddresses(Long customerId);
}