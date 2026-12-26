package com.ecommerce.shopee.product.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.auth.role.type.RoleType;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.product.category.Category;
import com.ecommerce.shopee.product.category.CategoryRepository;
import com.ecommerce.shopee.product.dto.CreateProductRequest;
import com.ecommerce.shopee.product.dto.ProductResponse;
import com.ecommerce.shopee.product.dto.UpdateProductRequest;
import com.ecommerce.shopee.product.mapper.ProductMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserAccountRepository userAccountRepository;
    private final UserRoleRepository userRoleRepository;

    public ProductServiceImpl(
            ProductMapper productMapper,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            UserAccountRepository userAccountRepository,
            UserRoleRepository userRoleRepository) {
        this.productMapper = productMapper;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userAccountRepository = userAccountRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public ProductResponse createProduct(CreateProductRequest request, Long sellerId) {

        UserAccount seller = userAccountRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + sellerId));

        if (!seller.hasRole(RoleType.SELLER)) {
            throw new org.springframework.security.access.AccessDeniedException("User is not a seller");
        }

        Product product = productMapper.toEntity(request);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with id: " + request.getCategoryId()
                        ));

        product.setCategory(category);
        product.setSeller(seller);

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findWithDetailsById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + id
                        ));

        return productMapper.toResponse(product);
    }

    @Override
    public ProductResponse updateProduct(
            Long id,
            UpdateProductRequest request,
            Long currentUserId
    ) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + id
                        ));

        UserAccount user = userAccountRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + currentUserId));

        if (product.getSeller() != null && !product.getSeller().getId().equals(currentUserId) && !user.hasRole(RoleType.ADMIN)) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to modify this product");
        }

        productMapper.updateEntity(request, product);

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id, Long currentUserId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + id
                        ));

        UserAccount user = userAccountRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + currentUserId));

        if (product.getSeller() != null && !product.getSeller().getId().equals(currentUserId) && !user.hasRole(RoleType.ADMIN)) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to delete this product");
        }

        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategory_CategoryId(categoryId, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsBySeller(Long sellerId, Pageable pageable) {
        return productRepository.findBySellerId(sellerId, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByStatus(String status, Pageable pageable) {
        return productRepository.findByStatus(status, pageable)
                .map(productMapper::toResponse);
    }
}
