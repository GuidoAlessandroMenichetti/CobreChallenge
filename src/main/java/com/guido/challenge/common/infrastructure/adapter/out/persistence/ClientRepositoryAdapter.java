package com.guido.challenge.common.infrastructure.adapter.out.persistence;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.Client;
import com.guido.challenge.common.domain.port.out.repository.ClientRepositoryPort;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.ClientEntity;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ClientRepositoryAdapter implements ClientRepositoryPort {

	private static final String CACHE_NAME = "clients";

	private final ClientJpaRepository jpaRepository;

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public Client create(Client client) {
		ClientEntity entity = new ClientEntity(client.getId(), client.getName());
		return toDomain(jpaRepository.save(entity));
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "'all'")
	public List<Client> findAll() {
		return jpaRepository.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "#id")
	public Optional<Client> findById(UUID id) {
		return jpaRepository.findById(id).map(this::toDomain);
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public Client patch(UUID id, Client changes) {
		ClientEntity entity = jpaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Client not found: " + id));

		String name = changes.getName() != null ? changes.getName() : entity.getName();

		ClientEntity updated = new ClientEntity(entity.getId(), name);
		return toDomain(jpaRepository.save(updated));
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public void deleteById(UUID id) {
		if (!jpaRepository.existsById(id)) {
			throw new ResourceNotFoundException("Client not found: " + id);
		}
		jpaRepository.deleteById(id);
	}

	private Client toDomain(ClientEntity entity) {
		return new Client(entity.getId(), entity.getName());
	}

}
