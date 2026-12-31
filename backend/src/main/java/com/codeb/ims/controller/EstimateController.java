package com.codeb.ims.controller;

import com.codeb.ims.dto.EstimateRequest;
import com.codeb.ims.dto.GroupStatusRequest;
import com.codeb.ims.model.*;
import com.codeb.ims.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/estimates")
public class EstimateController {
    private final EstimateRepository estimateRepository;
    private final ClientGroupRepository groupRepository;
    private final ChainRepository chainRepository;
    private final BrandRepository brandRepository;
    private final SubzoneRepository subzoneRepository;

    public EstimateController(
            EstimateRepository estimateRepository,
            ClientGroupRepository groupRepository,
            ChainRepository chainRepository,
            BrandRepository brandRepository,
            SubzoneRepository subzoneRepository) {
        this.estimateRepository = estimateRepository;
        this.groupRepository = groupRepository;
        this.chainRepository = chainRepository;
        this.brandRepository = brandRepository;
        this.subzoneRepository = subzoneRepository;
    }

    @GetMapping
    public List<Estimate> all() {
        return estimateRepository.findAllByOrderByEstimateIdDesc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Estimate create(@Valid @RequestBody EstimateRequest request) {
        Estimate estimate = new Estimate();
        applyRequest(estimate, request);
        estimate.setEstimateNumber("EST-" + UUID.randomUUID().toString().toUpperCase());
        estimate.setEstimateDate(LocalDate.now());
        estimate.setStatus("PENDING");
        return estimateRepository.save(estimate);
    }

    @PutMapping("/{id}")
    public Estimate update(@PathVariable Long id, @Valid @RequestBody EstimateRequest request) {
        Estimate estimate = findEstimate(id);
        applyRequest(estimate, request);
        return estimateRepository.save(estimate);
    }

    @PutMapping("/{id}/status")
    public Estimate updateStatus(
            @PathVariable Long id, @Valid @RequestBody GroupStatusRequest request) {
        Estimate estimate = findEstimate(id);
        estimate.setActive(request.active());
        return estimateRepository.save(estimate);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        Estimate estimate = findEstimate(id);
        estimate.setActive(false);
        estimateRepository.save(estimate);
    }

    private void applyRequest(Estimate estimate, EstimateRequest request) {
        ClientGroup group = groupRepository.findById(request.groupId()).orElseThrow(
                () -> invalidHierarchy("Select an existing group."));
        if (!group.isActive()) {
            throw invalidHierarchy("Select an active group.");
        }

        Chain chain = chainRepository.findById(request.chainId()).orElseThrow(
                () -> invalidHierarchy("Select an existing company."));
        if (!chain.isActive() || !Objects.equals(chain.getGroupId(), group.getGroupId())) {
            throw invalidHierarchy("Select an active company in the chosen group.");
        }

        Brand brand = brandRepository.findById(request.brandId()).orElseThrow(
                () -> invalidHierarchy("Select an existing brand."));
        if (!brand.isActive() || !Objects.equals(brand.getChainId(), chain.getChainId())) {
            throw invalidHierarchy("Select an active brand in the chosen company.");
        }

        Subzone subzone = subzoneRepository.findById(request.subzoneId()).orElseThrow(
                () -> invalidHierarchy("Select an existing zone."));
        if (!subzone.isActive() || !request.brandId().equals(subzone.getBrandId())) {
            throw invalidHierarchy("Select an active zone in the chosen brand.");
        }

        BigDecimal totalCost = request.costPerUnit()
                .multiply(BigDecimal.valueOf(request.qty()))
                .setScale(2, RoundingMode.HALF_UP);
        if (totalCost.precision() - totalCost.scale() > 10) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Total estimate amount cannot exceed ₹9,999,999,999.99.");
        }

        estimate.setGroupId(group.getGroupId());
        estimate.setGroupName(group.getGroupName());
        estimate.setChainId(chain.getChainId());
        estimate.setBrandId(brand.getBrandId());
        estimate.setBrandName(brand.getBrandName());
        estimate.setSubzoneId(subzone.getSubzoneId());
        estimate.setZoneName(subzone.getSubzoneName());
        estimate.setService(request.service().trim());
        estimate.setQty(request.qty());
        estimate.setCostPerUnit(request.costPerUnit().setScale(2, RoundingMode.HALF_UP));
        estimate.setTotalCost(totalCost);
        estimate.setDeliveryDate(request.deliveryDate());
        estimate.setDeliveryDetails(request.deliveryDetails() == null ? null : request.deliveryDetails().trim());
        estimate.setValidUntil(request.deliveryDate());
        estimate.setDescription(request.service().trim());
        estimate.setSubtotal(totalCost);
        estimate.setTaxAmount(BigDecimal.ZERO.setScale(2));
        estimate.setTotalAmount(totalCost);
    }

    private Estimate findEstimate(Long id) {
        return estimateRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estimate not found."));
    }

    private ResponseStatusException invalidHierarchy(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
