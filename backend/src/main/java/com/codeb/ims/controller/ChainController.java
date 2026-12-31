package com.codeb.ims.controller;

import com.codeb.ims.dto.ChainRequest;
import com.codeb.ims.dto.GroupStatusRequest;
import com.codeb.ims.model.Chain;
import com.codeb.ims.model.ClientGroup;
import com.codeb.ims.repository.ChainRepository;
import com.codeb.ims.repository.ClientGroupRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/chains")
public class ChainController {
    private final ChainRepository chainRepository;
    private final ClientGroupRepository groupRepository;

    public ChainController(ChainRepository chainRepository, ClientGroupRepository groupRepository) {
        this.chainRepository = chainRepository;
        this.groupRepository = groupRepository;
    }

    @GetMapping
    public List<Chain> all() {
        return chainRepository.findAllByOrderByChainIdAsc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Chain create(@Valid @RequestBody ChainRequest request) {
        String gstn = normalizeGstn(request.gstnNo());
        ensureGstnIsAvailable(gstn, null);
        ensureActiveGroup(request.groupId());

        Chain chain = new Chain();
        applyRequest(chain, request, gstn);
        return save(chain);
    }

    @PutMapping("/{id}")
    public Chain update(@PathVariable Long id, @Valid @RequestBody ChainRequest request) {
        Chain chain = findChain(id);
        String gstn = normalizeGstn(request.gstnNo());
        ensureGstnIsAvailable(gstn, id);
        ensureActiveGroup(request.groupId());

        applyRequest(chain, request, gstn);
        return save(chain);
    }

    @PutMapping("/{id}/status")
    public Chain updateStatus(
            @PathVariable Long id, @Valid @RequestBody GroupStatusRequest request) {
        Chain chain = findChain(id);
        if (!request.active() && chainRepository.countBrandsByChainId(id) > 0) {
            throw brandLinkedConflict();
        }
        chain.setActive(request.active());
        return chainRepository.save(chain);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        Chain chain = findChain(id);
        if (chainRepository.countBrandsByChainId(id) > 0) {
            throw brandLinkedConflict();
        }
        chain.setActive(false);
        chainRepository.save(chain);
    }

    private void applyRequest(Chain chain, ChainRequest request, String gstn) {
        chain.setCompanyName(request.companyName().trim());
        chain.setGstnNo(gstn);
        chain.setGroupId(request.groupId());
    }

    private Chain findChain(Long id) {
        return chainRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chain not found."));
    }

    private void ensureActiveGroup(Long groupId) {
        ClientGroup group = groupRepository.findById(groupId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an existing group."));
        if (!group.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an active group.");
        }
    }

    private void ensureGstnIsAvailable(String gstn, Long chainId) {
        boolean exists = chainId == null
                ? chainRepository.existsByGstnNoIgnoreCase(gstn)
                : chainRepository.existsByGstnNoIgnoreCaseAndChainIdNot(gstn, chainId);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "GSTN already exists!");
        }
    }

    private String normalizeGstn(String gstn) {
        return gstn.trim().toUpperCase(Locale.ROOT);
    }

    private ResponseStatusException brandLinkedConflict() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT, "This chain cannot be deactivated because it is linked to a brand.");
    }

    private Chain save(Chain chain) {
        try {
            return chainRepository.save(chain);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "GSTN already exists!", exception);
        }
    }
}
