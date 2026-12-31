package com.codeb.ims.controller;

import com.codeb.ims.dto.GroupStatusRequest;
import com.codeb.ims.dto.SubzoneRequest;
import com.codeb.ims.model.Brand;
import com.codeb.ims.model.Subzone;
import com.codeb.ims.repository.BrandRepository;
import com.codeb.ims.repository.SubzoneRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/subzones")
public class SubzoneController {
    private final SubzoneRepository subzoneRepository;
    private final BrandRepository brandRepository;

    public SubzoneController(SubzoneRepository subzoneRepository, BrandRepository brandRepository) {
        this.subzoneRepository = subzoneRepository;
        this.brandRepository = brandRepository;
    }

    @GetMapping
    public List<Subzone> all() {
        return subzoneRepository.findAllByOrderBySubzoneIdAsc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Subzone create(@Valid @RequestBody SubzoneRequest request) {
        Brand brand = findActiveBrand(request.brandId());
        Subzone subzone = new Subzone();
        applyRequest(subzone, request, brand);
        return subzoneRepository.save(subzone);
    }

    @PutMapping("/{id}")
    public Subzone update(@PathVariable Long id, @Valid @RequestBody SubzoneRequest request) {
        Subzone subzone = findSubzone(id);
        Brand brand = findActiveBrand(request.brandId());
        applyRequest(subzone, request, brand);
        return subzoneRepository.save(subzone);
    }

    @PutMapping("/{id}/status")
    public Subzone updateStatus(
            @PathVariable Long id, @Valid @RequestBody GroupStatusRequest request) {
        Subzone subzone = findSubzone(id);
        subzone.setActive(request.active());
        return subzoneRepository.save(subzone);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        Subzone subzone = findSubzone(id);
        subzone.setActive(false);
        subzoneRepository.save(subzone);
    }

    private void applyRequest(Subzone subzone, SubzoneRequest request, Brand brand) {
        subzone.setSubzoneName(request.subzoneName().trim());
        subzone.setBrand(brand);
    }

    private Subzone findSubzone(Long id) {
        return subzoneRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Zone not found."));
    }

    private Brand findActiveBrand(Long brandId) {
        Brand brand = brandRepository.findById(brandId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an existing brand."));
        if (!brand.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an active brand.");
        }
        return brand;
    }
}
