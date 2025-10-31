package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.Address;
import com.example.LumiereSecrete.repository.AddressRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    public AddressServiceImpl(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Override
    public List<Address> findAll() {
        return addressRepository.findAll();
    }

    @Override
    public Address findById(Long id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Адрес с ID " + id + " не найден"));
    }

    @Override
    public void save(Address address) {
        addressRepository.save(address);
    }

    @Override
    public void delete(Long id) {
        if (addressRepository.isAddressReferenced(id)) {
            throw new IllegalStateException("Ошибка: адрес с ID " + id + " используется в магазинах и не может быть удалён.");
        }
        addressRepository.deleteById(id);
    }


    @Override
    public Address getNewForm() {
        Address address = new Address();
        address.setCity("");
        address.setStreet("");
        return address;
    }

    @Override
    public String getRedirectUrl() {
        return "redirect:/addresses";
    }
}
