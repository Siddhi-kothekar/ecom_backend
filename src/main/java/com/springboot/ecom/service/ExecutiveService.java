package com.springboot.ecom.service;

import com.springboot.ecom.dto.request.ExecutiveReqDto;
import com.springboot.ecom.dto.response.ExecutiveResDto;
import com.springboot.ecom.enums.JobTitle;
import com.springboot.ecom.enums.Role;
import com.springboot.ecom.mapper.ExecutiveMapper;
import com.springboot.ecom.mapper.UserMapper;
import com.springboot.ecom.model.Executive;
import com.springboot.ecom.model.User;
import com.springboot.ecom.repository.ExecutiveRepository;
import com.springboot.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExecutiveService {
    private final UserRepository userRepository;
    private final ExecutiveRepository executiveRepository;
    private final PasswordEncoder passwordEncoder;
    public void insert(ExecutiveReqDto executiveReqDto) {
        //fetch user details from dto
        User user = UserMapper.convertDtoToEntity(executiveReqDto.username(),executiveReqDto.password(),Role.EXECUTIVE);


        // save user in db
        user.setPassword(passwordEncoder.encode(user.getPassword()));


        // after save, we get the user back with id

        user = userRepository.save(user);

        // fetch executive details from dto

        Executive executive = ExecutiveMapper.convertDtoToEntity(executiveReqDto);

        //attach user to executive

        executive.setUser(user);

        // save executive in db

        executiveRepository.save(executive);

    }

    public List<ExecutiveResDto> findByJobTitle(JobTitle jobTitle,Executive executive) {
        List<Executive> list = executiveRepository.findByJobTitle(jobTitle);
        return list.stream().
                map(ExecutiveMapper::convertEntityToDto).toList();
    }
}
