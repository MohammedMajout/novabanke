package com.novabank.novabank.parametre.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.novabank.novabank.parametre.dto.CreateParameterRequest;
import com.novabank.novabank.parametre.dto.ParameterResponse;
import com.novabank.novabank.parametre.dto.UpdateParameterRequest;
import com.novabank.novabank.parametre.service.ParameterService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/parameters")
public class ParameterController {
    private final ParameterService service;

    public ParameterController(ParameterService service) {
        this.service = service;
    }
    @GetMapping
    public List<ParameterResponse> list() {
        return service.findALL();
    }

    @GetMapping("/{key}")
    public ParameterResponse get(@PathVariable String key) {
        return service.findByKey(key);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParameterResponse> create(@Valid @RequestBody CreateParameterRequest request) {
        ParameterResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/parameters/" + created.key())).body(created);
    }

    @PutMapping("/{key}")
    @PreAuthorize("hasRole('ADMIN')")
    public ParameterResponse update(@PathVariable String key,
                                    @Valid @RequestBody UpdateParameterRequest request) {
        return service.update(key, request);
    }
}



