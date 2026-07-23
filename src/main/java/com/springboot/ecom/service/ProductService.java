package com.springboot.ecom.service;

import com.springboot.ecom.dto.request.ProductReqDto;
import com.springboot.ecom.dto.response.OrderDto;
import com.springboot.ecom.dto.response.ProductResDto;
import com.springboot.ecom.dto.response.ProductResStatDto;
import com.springboot.ecom.exception.ResourceNotFoundException;
import com.springboot.ecom.mapper.OrderMapper;
import com.springboot.ecom.mapper.ProductMapper;
import com.springboot.ecom.model.Category;
import com.springboot.ecom.model.Product;
import com.springboot.ecom.model.Seller;
import com.springboot.ecom.repository.CategoryRepository;
import com.springboot.ecom.repository.ProductRepository;
import com.springboot.ecom.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;
    private final CategoryRepository categoryRepository;

    public void insert(long sellerId, long categoryId, ProductReqDto productReqDto) {

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller id not found"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category id not found"));

        Product product = ProductMapper.convertDtoToEntity(productReqDto);

        product.setSeller(seller);
        product.setCategory(category);

        productRepository.save(product);
    }

    public List<ProductResDto> getByCategoryId(long categoryId, int page, int size) {
        List<Product> list = productRepository.getByCategoryId(categoryId,page,size);
        return list.stream()
                .map(ProductMapper::convertEntityToDto).toList();
    }

    public List<ProductResStatDto> getProductForEachSeller() {
        return productRepository.getProductForEachSeller();
    }

    public List<OrderDto> getProductsPurchasedByCustomerUsername(String customerUsername, int page, int size) {
        Pageable pageable = PageRequest.of(page,size);

        List<OrderDto> list = productRepository.getProductsPurchasedByCustomerUsername(customerUsername,pageable);
        return list
                .stream()
                .map(OrderMapper::processOrder)
                .toList();
    }
}
