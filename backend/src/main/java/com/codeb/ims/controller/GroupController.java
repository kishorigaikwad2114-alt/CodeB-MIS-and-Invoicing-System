package com.codeb.ims.controller;

import com.codeb.ims.dto.GroupRequest;
import com.codeb.ims.dto.GroupStatusRequest;
import com.codeb.ims.model.ClientGroup;
import com.codeb.ims.repository.ClientGroupRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final ClientGroupRepository repository;

    public GroupController(ClientGroupRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ClientGroup> all() {
        return repository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientGroup create(@Valid @RequestBody GroupRequest request) {
        String name = request.groupName().trim();
        ensureNameIsAvailable(name, null);

        ClientGroup group = new ClientGroup();
        group.setGroupName(name);
        return save(group);
    }

    @PutMapping("/{id}")
    public ClientGroup update(@PathVariable Long id, @Valid @RequestBody GroupRequest request) {
        ClientGroup group = findGroup(id);
        String name = request.groupName().trim();
        ensureNameIsAvailable(name, id);
        group.setGroupName(name);
        return save(group);
    }

    @PutMapping("/{id}/status")
    public ClientGroup updateStatus(
            @PathVariable Long id, @Valid @RequestBody GroupStatusRequest request) {
        ClientGroup group = findGroup(id);
        if (!request.active() && repository.countChainsByGroupId(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This group cannot be deactivated because it is linked to a chain.");
        }
        group.setActive(request.active());
        return repository.save(group);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        ClientGroup group = findGroup(id);
        if (repository.countChainsByGroupId(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This group cannot be deactivated because it is linked to a chain.");
        }
        group.setActive(false);
        repository.save(group);
    }

    private ClientGroup findGroup(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found."));
    }

    private void ensureNameIsAvailable(String name, Long groupId) {
        boolean exists = groupId == null
                ? repository.existsByGroupNameIgnoreCase(name)
                : repository.existsByGroupNameIgnoreCaseAndGroupIdNot(name, groupId);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group already exists!");
        }
    }

    private ClientGroup save(ClientGroup group) {
        try {
            return repository.save(group);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group already exists!", exception);
        }
    }
}
