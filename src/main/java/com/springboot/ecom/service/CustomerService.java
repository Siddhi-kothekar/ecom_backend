package com.springboot.ecom.service;

import com.springboot.ecom.dto.request.CustomerDto;
import com.springboot.ecom.dto.response.CustomerRespDto;
import com.springboot.ecom.enums.Role;
import com.springboot.ecom.exception.ResourceNotFoundException;
import com.springboot.ecom.mapper.CustomerMappper;
import com.springboot.ecom.mapper.UserMapper;
import com.springboot.ecom.model.Customer;
import com.springboot.ecom.model.User;
import com.springboot.ecom.repository.CustomerRepository;
import com.springboot.ecom.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerMappper customerMappper;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    public Customer add(CustomerDto dto) {
        User user = UserMapper.convertDtoToEntity(dto.username(),dto.password(), Role.CUSTOMER);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = userRepository.save(user);
        Customer customer = CustomerMappper.convertDtoToEntity(dto);
        customer.setUser(user);
        return customerRepository.save(customer);

    }

    public List<CustomerRespDto> getAll(Integer page, Integer size) {
        if(size == 0){
            throw new RuntimeException("Size has to be more than 0");
        }
        Pageable pageable = PageRequest.of(page,size);
        List<Customer> list= customerRepository.fetchAll(pageable).getContent();
        //convert list<Customer> to list<CustomerRespDto>
        return list.stream()
                .map(CustomerMappper::mapEntityToDto)
                .toList();
    }

    public CustomerRespDto getById(long id) {
        // if id is found we return dto
        Customer customer = customerRepository.fetchById(id)
        .orElseThrow(()-> new ResourceNotFoundException("Customer id Invalid"));

        return CustomerMappper.mapEntityToDto(customer);
    }

    public void delete(long id) {
        Customer customer = customerRepository.fetchById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Customer id Invalid"));

        customer.setActive(false);

        customerRepository.save(customer);



    }
    public  void deleteHard(long id){
        Customer customer = customerRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Customer id invalid"));

        customerRepository.deleteById(id);
    }

    public void update(long id, @Valid CustomerDto customerDto) {
        Customer customerDB = customerRepository.fetchById(id)
                .orElseThrow(()->new ResourceNotFoundException("Customer id Invalid"));

        customerDB.setName(customerDto.name());
        customerDB.setCity(customerDto.city());

        customerRepository.save(customerDB);
    }
}
