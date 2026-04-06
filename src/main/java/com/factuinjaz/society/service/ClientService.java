package com.factuinjaz.society.service;

import com.factuinjaz.society.dto.ClientRequest;
import com.factuinjaz.society.dto.ClientResponse;
import com.factuinjaz.society.entity.Client;
import com.factuinjaz.society.exception.ResourceNotFoundException;
import com.factuinjaz.society.mapper.ClientMapper;
import com.factuinjaz.society.repository.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Transactional(readOnly = true)
    public Page<ClientResponse> getAllClients(String search, Pageable pageable) {
        Page<Client> clients;
        if (search != null && !search.isBlank()) {
            clients = clientRepository.findByNameContainingIgnoreCaseAndActiveTrue(search, pageable);
        } else {
            clients = clientRepository.findByActiveTrue(pageable);
        }
        return clients.map(clientMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ClientResponse getClientById(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        return clientMapper.toResponse(client);
    }

    @Transactional
    public ClientResponse createClient(ClientRequest request) {
        Client client = clientMapper.toEntity(request);
        Client saved = clientRepository.save(client);
        return clientMapper.toResponse(saved);
    }

    @Transactional
    public ClientResponse updateClient(UUID id, ClientRequest request) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        clientMapper.updateEntityFromRequest(request, client);
        Client saved = clientRepository.save(client);
        return clientMapper.toResponse(saved);
    }

    @Transactional
    public void deleteClient(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        client.setActive(false);
        clientRepository.save(client);
    }
}
