package com.springboot.ecom.service;

import com.springboot.ecom.dto.request.SellerReqDto;
import com.springboot.ecom.enums.Role;
import com.springboot.ecom.exception.ResourceNotFoundException;
import com.springboot.ecom.mapper.SellerMapper;
import com.springboot.ecom.mapper.UserMapper;
import com.springboot.ecom.model.Executive;
import com.springboot.ecom.model.Product;
import com.springboot.ecom.model.Seller;
import com.springboot.ecom.model.User;
import com.springboot.ecom.repository.ExecutiveRepository;
import com.springboot.ecom.repository.ProductRepository;
import com.springboot.ecom.repository.SellerRepository;
import com.springboot.ecom.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SellerService {
    private  final SellerRepository sellerRepository;
    private final ExecutiveRepository executiveRepository;
    private  final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    public void insert(String executiveUsername, @Valid SellerReqDto sellerReqDto) {
        //step 1: fetch executive using given executive username
       Executive executive = executiveRepository.findByUserUsername(executiveUsername);
        //step 2: fetch user details from dto and save it in db
        User user = UserMapper.convertDtoToEntity(sellerReqDto.username(),sellerReqDto.password(), Role.SELLER);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActivated(false);
        user = userRepository.save(user);

        //step 3: Fetch seller from dto

        Seller seller = SellerMapper.convertDtoToEntity(sellerReqDto);

        //step 4: attach user and executive to this seller

        seller.setUser(user);
        seller.setExecutive(executive);

        //step 5: save seller in db
        sellerRepository.save(seller);
    }

    @Transactional
    public void deactivateSeller(String sellerUsername) {
        // 1. Fetch Seller from repo using sellerUsername

        Seller seller = sellerRepository.getSellerByUsername(sellerUsername)
                .orElseThrow(()-> new  ResourceNotFoundException("Seller username not found"));

        //2. Update the isActive and save it back in DB

        seller.getUser().setActivated(false);
        sellerRepository.save(seller);

        //3. fetch products that belong to their seller
        List<Product> list = productRepository.getProductBySellerId(seller.getId());

        //4. update the stockCount to 0 and re-save it in Db

        list = list
                .stream()
                .peek(p->p.setStockCount(0))
                .toList();

        productRepository.saveAll(list);

    }
}
