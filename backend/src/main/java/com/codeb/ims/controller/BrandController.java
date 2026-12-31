package com.codeb.ims.controller;

import com.codeb.ims.dto.BrandRequest;
import com.codeb.ims.dto.GroupStatusRequest;
import com.codeb.ims.model.Brand;
import com.codeb.ims.model.Chain;
import com.codeb.ims.repository.BrandRepository;
import com.codeb.ims.repository.ChainRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
public class BrandController {
    private final BrandRepository brandRepository;
    private final ChainRepository chainRepository;

    public BrandController(BrandRepository brandRepository, ChainRepository chainRepository) {
        this.brandRepository = brandRepository;
        this.chainRepository = chainRepository;
    }

    @GetMapping
    public List<Brand> all() {
        return brandRepository.findAllByOrderByBrandIdAsc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Brand create(@Valid @RequestBody BrandRequest request) {
        ensureActiveChain(request.chainId());
        Brand brand = new Brand();
        applyRequest(brand, request);
        return brandRepository.save(brand);
    }

    @PutMapping("/{id}")
    public Brand update(@PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        Brand brand = findBrand(id);
        ensureActiveChain(request.chainId());
        applyRequest(brand, request);
        return brandRepository.save(brand);
    }

    @PutMapping("/{id}/status")
    public Brand updateStatus(
            @PathVariable Long id, @Valid @RequestBody GroupStatusRequest request) {
        Brand brand = findBrand(id);
        if (!request.active() && brandRepository.countSubzonesByBrandId(id) > 0) {
            throw subzoneLinkedConflict();
        }
        brand.setActive(request.active());
        return brandRepository.save(brand);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        Brand brand = findBrand(id);
        if (brandRepository.countSubzonesByBrandId(id) > 0) {
            throw subzoneLinkedConflict();
        }
        brand.setActive(false);
        brandRepository.save(brand);
    }

    private void applyRequest(Brand brand, BrandRequest request) {
        brand.setBrandName(request.brandName().trim());
        brand.setChainId(request.chainId());
    }

    private Brand findBrand(Long id) {
        return brandRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found."));
    }

    private void ensureActiveChain(Long chainId) {
        Chain chain = chainRepository.findById(chainId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an existing company."));
        if (!chain.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an active company.");
        }
    }

    private ResponseStatusException subzoneLinkedConflict() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT, "This brand cannot be deactivated because it is linked to a subzone.");
    }
}
