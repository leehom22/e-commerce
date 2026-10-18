package com.ecommerce.shopee.sales.coupon.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.sales.coupon.dto.CouponRequest;
import com.ecommerce.shopee.sales.coupon.dto.CouponResponse;
import com.ecommerce.shopee.sales.coupon.entity.Coupon;
import com.ecommerce.shopee.sales.coupon.mapper.CouponMapper;
import com.ecommerce.shopee.sales.coupon.repository.CouponRepository;


@Service 
@Transactional 
public class CouponServiceImpl implements CouponService {
    private final CouponRepository repository;
    private final CouponMapper mapper;

    public CouponServiceImpl(
            CouponRepository repository,
            CouponMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public CouponResponse create(CouponRequest request) {
        // Implementation for creating a coupon
        repository.findByCodeIgnoreCase(request.getCode()).ifPresent(
            c -> {
                throw new IllegalArgumentException("Coupon code already exists: " + request);
            }
        );
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional (readOnly = true)
    public CouponResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id).
            orElseThrow(() -> new ResourceNotFoundException("Coupon not found: " + id)));
    }

    @Transactional(readOnly = true)
    public CouponResponse getByCode(String code) {
        return mapper.toResponse(repository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found: " + code)));
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public CouponResponse update(Long id, CouponRequest request) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found: " + id));
        mapper.updateEntity(request, coupon);
        return mapper.toResponse(repository.save(coupon));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Coupon not found: " + id);
        repository.deleteById(id);
    }
}
