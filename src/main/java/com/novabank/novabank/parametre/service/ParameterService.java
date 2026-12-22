package com.novabank.novabank.parametre.service;

import com.novabank.novabank.parametre.dto.CreateParameterRequest;
import com.novabank.novabank.parametre.dto.ParameterResponse;
import com.novabank.novabank.parametre.dto.UpdateParameterRequest;
import com.novabank.novabank.parametre.entity.AppParameter;
import com.novabank.novabank.parametre.repository.AppParameterRepository;
import com.novabank.novabank.shared.audit.Audited;
import com.novabank.novabank.shared.exception.ConflictException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@Transactional(readOnly = true)
public class ParameterService {
    static final String CACHE = "parameters";
    private final AppParameterRepository repository;

    public ParameterService(AppParameterRepository repository){
        this.repository = repository;
    }

    public List<ParameterResponse> findALL(){
        return repository.findAll().stream().map(ParameterResponse::from).toList();
    }
    @Cacheable(cacheNames = CACHE, key = "#key")
    public ParameterResponse findByKey(String key) {
        return repository.findById(key)
                .map(ParameterResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Paramètre", key));
    }

    @Transactional
    @Audited(action = "PARAMETER_CREATE", target = "#p0.key()")

    public ParameterResponse create(CreateParameterRequest request) {
        if (repository.existsById(request.key())) {
            throw new ConflictException("PARAMETER_ALREADY_EXISTS",
                    "Le paramètre existe déjà : " + request.key());
        }
        AppParameter saved = repository.save(
                new AppParameter(request.key(), request.value(), request.description()));
        return ParameterResponse.from(saved);
    }

    // Pas de save() : l'entité est gérée dans la transaction, Hibernate détecte le changement
    @Transactional
    @CacheEvict(cacheNames = CACHE, key = "#key")
    @Audited(action = "PARAMETER_UPDATE", target = "#p0", details = "'value=' + #p1.value()")
    public ParameterResponse update(String key, UpdateParameterRequest request) {
        AppParameter parameter = repository.findById(key)
                .orElseThrow(() -> new ResourceNotFoundException("Paramètre", key));
        parameter.update(request.value(), request.description());
        repository.flush();
        return ParameterResponse.from(parameter);
    }
}
