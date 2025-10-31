package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.Address;

import java.util.List;

public interface AddressService {

    List<Address> findAll();

    Address findById(Long id);

    void save(Address address);

    void delete(Long id);

    Address getNewForm();

    String getRedirectUrl();
}
