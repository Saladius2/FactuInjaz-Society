package com.factuinjaz.society.service;

import com.factuinjaz.society.dto.SocietyRequest;
import com.factuinjaz.society.dto.SocietyResponse;
import com.factuinjaz.society.entity.Society;
import com.factuinjaz.society.exception.ResourceNotFoundException;
import com.factuinjaz.society.mapper.SocietyMapper;
import com.factuinjaz.society.repository.SocietyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SocietyService {

    private final SocietyRepository societyRepository;
    private final SocietyMapper societyMapper;

    public SocietyService(SocietyRepository societyRepository, SocietyMapper societyMapper) {
        this.societyRepository = societyRepository;
        this.societyMapper = societyMapper;
    }

    @Transactional(readOnly = true)
    public SocietyResponse getSociety() {
        Society society = societyRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Society configuration not found"));
        return societyMapper.toResponse(society);
    }

    @Transactional
    public SocietyResponse createOrUpdateSociety(SocietyRequest request) {
        Society society = societyRepository.findAll()
                .stream()
                .findFirst()
                .orElse(null);

        if (society == null) {
            society = societyMapper.toEntity(request);
        } else {
            societyMapper.updateEntityFromRequest(request, society);
        }

        Society saved = societyRepository.save(society);
        return societyMapper.toResponse(saved);
    }
}
